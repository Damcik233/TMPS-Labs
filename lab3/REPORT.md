# Laboratory Work No. 3 — Behavioral Design Patterns

**Student:** Frunza Damian, FAF-243  **Course:** TMPS  **Language:** Java 17

## 1. Domain description

The pizzeria of Labs 1–2 now tracks the **life of an order**. A customer's order is created with a Pizzeria
(Factory Method + Builder, Lab 1) and decorated with extras (Decorator, Lab 2). The order moves through
*Received → Preparing → Baking → Ready → Delivered* (or *Cancelled*). Staff run actions as **commands** that can be
undone; every change is **announced** to whoever is listening (customer SMS, kitchen board, sales statistics,
receipt printer). A text console lets the user change the behavior at runtime: advance or cancel orders, add extras,
undo, and subscribe/unsubscribe observers while the program is running.

Main execution path (the patterns interact):

```
OrderShell (user input)
  -> CommandHistory.run(AdvanceOrderCommand)      [Command]    saves a Memento, then calls the receiver
       -> Order.advance() -> OrderState.advance() [State]      decides the next state or rejects the move
            -> Order.setState() -> OrderEventPublisher.publish() [Observer]
                 -> CustomerNotifier / KitchenDisplay / SalesStatistics / ReceiptObserver
                      -> ReceiptPrinter (WriterReceiptPrinterAdapter, Lab 2 Adapter)
  undo -> CommandHistory.undo() -> Order.restore(Memento) [Memento] -> observers are told again
```

| Pattern | Real problem it solves here |
|---|---|
| State | What is allowed depends on the order's stage (cancel only before baking, extras only when received). State classes own these rules and transitions — no `if/switch` chains in `Order`. |
| Observer | Several independent parties must react to every order change, and they must be added/removed while the app runs, without `Order` knowing any of them. |
| Command | Staff actions become objects: they can be logged (`history`) and undone, and new actions are added by writing a class. |
| Memento | Undo needs the order's previous state and item, but the order's fields are private; an opaque snapshot restores them without breaking encapsulation. |

**Reuse of Lab 1 / Lab 2:** `OrderDesk` creates orders with `Pizzeria` (Factory Method) and `PizzaBuilder` (Builder);
the extras are Decorators; `ReceiptObserver` prints through the Adapter; `OrderLogger` (Singleton) logs creation.

---

## 2. Patterns

### 2.1 State

```mermaid
classDiagram
    class Order {
        <<Context>>
        -OrderState state
        -OrderItem item
        +advance() void
        +cancel() void
        +addExtra(UnaryOperator) void
        ~setState(OrderState, String) void
    }
    class OrderState {
        <<interface>>
        +status() OrderStatus
        +advance(Order) void
        +cancel(Order) void
        +allowsExtras() boolean
    }
    class ReceivedState
    class PreparingState
    class BakingState
    class ReadyState
    class DeliveredState
    class CancelledState
    Order o--> OrderState : current state
    OrderState <|.. ReceivedState
    OrderState <|.. PreparingState
    OrderState <|.. BakingState
    OrderState <|.. ReadyState
    OrderState <|.. DeliveredState
    OrderState <|.. CancelledState
    ReceivedState ..> PreparingState : advance
    PreparingState ..> BakingState : advance
    BakingState ..> ReadyState : advance
    ReadyState ..> DeliveredState : advance
    ReceivedState ..> CancelledState : cancel
    PreparingState ..> CancelledState : cancel
```

Source: [`Order.java`](src/main/java/pizzeria/patterns/state/Order.java),
[`BakingState.java`](src/main/java/pizzeria/patterns/state/BakingState.java),
[`ReceivedState.java`](src/main/java/pizzeria/patterns/state/ReceivedState.java)

```java
// Order (context): delegates, never decides
public void advance() { state.advance(this); }
public void cancel() { state.cancel(this); }

void setState(OrderState next, String message) {      // package-private: only the states call it
    OrderStatus from = state.status();
    state = next;
    announce(from, next.status(), message);
}

// BakingState: the rules of this stage live here
final class BakingState implements OrderState {
    @Override public void advance(Order order) { order.setState(new ReadyState(), "baked and boxed"); }

    @Override
    public void cancel(Order order) {
        throw new IllegalTransitionException("too late to cancel: the pizza is already baking");
    }

    @Override public boolean allowsExtras() { return false; }
}
```
`Order` forwards every request to its current state object, and each state either performs the transition
(`setState`) or rejects it. Concrete states are package-private, so client code only sees the `OrderState` interface.

**Unit tests** — [`StateTest`](src/test/java/pizzeria/StateTest.java)

| Test | What it checks |
|---|---|
| `validTransitionsFollowTheLifecycle` | Received → Preparing → Baking → Ready → Delivered |
| `forbiddenTransitionsAreRejectedAndKeepTheState` | cancel while Baking and any move after Delivered throw; state unchanged |
| `cancellingIsAllowedEarlyAndFinal` | cancel in Preparing works; Cancelled accepts nothing afterwards |
| `extrasAreAcceptedOnlyInTheReceivedState` | extras allowed when Received, rejected afterwards, total unchanged |

### 2.2 Observer

```mermaid
classDiagram
    class OrderSubject {
        <<interface>>
        +subscribe(OrderObserver) void
        +unsubscribe(OrderObserver) void
    }
    class OrderEventPublisher {
        -CopyOnWriteArrayList~OrderObserver~ observers
        +publish(OrderEvent) void
    }
    class OrderObserver {
        <<interface>>
        +onOrderEvent(OrderEvent) void
    }
    class OrderEvent {
        <<record>>
    }
    class CustomerNotifier
    class KitchenDisplay
    class SalesStatistics
    class ReceiptObserver
    class Order
    OrderSubject <|.. OrderEventPublisher
    Order *--> OrderEventPublisher : events()
    OrderEventPublisher o--> OrderObserver
    OrderObserver <|.. CustomerNotifier
    OrderObserver <|.. KitchenDisplay
    OrderObserver <|.. SalesStatistics
    OrderObserver <|.. ReceiptObserver
    OrderEventPublisher ..> OrderEvent : sends
```

Source: [`OrderEventPublisher.java`](src/main/java/pizzeria/patterns/observer/OrderEventPublisher.java)

```java
@Override
public void subscribe(OrderObserver observer) {
    observers.addIfAbsent(observer);                  // subscribing twice does not notify twice
}

@Override
public void unsubscribe(OrderObserver observer) {
    observers.remove(observer);
}

public void publish(OrderEvent event) {
    for (OrderObserver observer : observers) {        // iterates a snapshot: safe if someone unsubscribes meanwhile
        try {
            observer.onOrderEvent(event);
        } catch (RuntimeException e) {                // one broken observer must not block the others
            System.err.println("observer failed: " + e);
        }
    }
}
```
The subject knows only the `OrderObserver` interface, so observers can be added and removed at runtime. Events are
immutable snapshots and observers never call back into the order, so there are no update loops.

**Unit tests** — [`ObserverTest`](src/test/java/pizzeria/ObserverTest.java)

| Test | What it checks |
|---|---|
| `allSubscribedObserversAreNotifiedAndUnsubscribedOnesAreNot` | 3 subscribed, 1 unsubscribed: exactly the right ones are called, with correct from/to |
| `observersCanSubscribeAndUnsubscribeAtRuntimeBetweenEvents` | only events during the subscription are received |
| `subscribingTwiceDoesNotNotifyTwice` | no duplicate notifications |
| `aFailingObserverDoesNotStopTheOthersOrTheTransition` | an exception in one observer is isolated |
| `salesStatisticsTracksDeliveryCancellationAndUndo` | statistics follow delivery, cancellation and reverted states |
| `kitchenDisplayShowsOnlyOrdersStillInProgress` | board adds active orders and removes finished ones |

### 2.3 Command

```mermaid
classDiagram
    class OrderCommand {
        <<interface>>
        +execute() void
        +undo() void
        +description() String
    }
    class AdvanceOrderCommand
    class CancelOrderCommand
    class AddExtraCommand
    class CommandHistory {
        <<Invoker>>
        -Deque~OrderCommand~ undoStack
        +run(OrderCommand) void
        +undo() Optional~String~
    }
    class Order {
        <<Receiver>>
    }
    OrderCommand <|.. AdvanceOrderCommand
    OrderCommand <|.. CancelOrderCommand
    OrderCommand <|.. AddExtraCommand
    CommandHistory o--> OrderCommand
    AdvanceOrderCommand --> Order : receiver
    CancelOrderCommand --> Order : receiver
    AddExtraCommand --> Order : receiver
```

Source: [`AdvanceOrderCommand.java`](src/main/java/pizzeria/patterns/command/AdvanceOrderCommand.java),
[`CommandHistory.java`](src/main/java/pizzeria/patterns/command/CommandHistory.java)

```java
public class AdvanceOrderCommand implements OrderCommand {
    private final Order receiver;
    private Order.Memento before;

    @Override
    public void execute() {
        Order.Memento snapshot = receiver.save();
        receiver.advance();                       // may throw: then nothing is remembered
        before = snapshot;
    }

    @Override
    public void undo() {
        if (before == null) throw new IllegalStateException("command was not executed");
        receiver.restore(before);
        before = null;
    }
}

// CommandHistory (invoker)
public void run(OrderCommand command) {
    command.execute();
    undoStack.push(command);                      // reached only if execute() did not throw
    log.add(command.description());
}
```
The command carries no business rules; they stay in the receiver (`Order` and its states). `execute`/`undo` form a pair,
and the history gives the commands a reason to exist: a log and an undo stack.

**Unit tests** — [`CommandTest`](src/test/java/pizzeria/CommandTest.java)

| Test | What it checks |
|---|---|
| `executingThenUndoingRestoresTheOriginalState` | execute then undo gives the original state |
| `historyUndoesInReverseOrderAcrossDifferentCommands` | extra + advance + cancel undone one by one back to the original, then safe on empty |
| `aFailingCommandIsNotRecordedAndLeavesTheOrderUntouched` | cancelling a baking order throws and is not on the undo stack |
| `undoingACommandThatNeverRanIsRejected` | undo before execute is rejected |
| `aBrandNewCommandWorksWithTheHistoryWithoutEditingExistingClasses` | open for extension: a new command class works with the existing invoker |

### 2.4 Memento

```mermaid
classDiagram
    class Order {
        <<Originator>>
        +save() Memento
        +restore(Memento) void
    }
    class Memento {
        <<Order.Memento, opaque>>
        -OrderState state
        -OrderItem item
    }
    class AdvanceOrderCommand {
        <<Caretaker>>
        -Memento before
    }
    Order ..> Memento : creates / reads
    AdvanceOrderCommand o--> Memento : holds, cannot read
```

Source: [`Order.java`](src/main/java/pizzeria/patterns/state/Order.java)

```java
public Memento save() { return new Memento(state, item); }

public void restore(Memento memento) {
    OrderStatus from = state.status();
    state = memento.state;
    item = memento.item;
    announce(from, state.status(), "reverted (undo)");
}

public static final class Memento {
    private final OrderState state;
    private final OrderItem item;

    private Memento(OrderState state, OrderItem item) { this.state = state; this.item = item; }
}
```
The memento has no getters and a private constructor: commands (caretakers) can store it but not read or modify it.
It holds only immutable objects (stateless states, immutable items/decorators), so changes made after the snapshot cannot corrupt it.

**Unit tests** — [`MementoTest`](src/test/java/pizzeria/MementoTest.java)

| Test | What it checks |
|---|---|
| `restoringGivesBackTheExactPreviousState` | state, description and price equal those at snapshot time |
| `laterChangesDoNotAffectTheSavedSnapshot` | extras added after the snapshot do not alter it; the same snapshot restores twice |
| `restoreAnnouncesTheRevertToObservers` | undo is visible to observers (State/Observer/Memento cooperate) |

### 2.5 Interaction and runtime behavior

[`Lab3IntegrationTest`](src/test/java/pizzeria/Lab3IntegrationTest.java) runs the chain *Command → State → Observer → Adapter*:
four `AdvanceOrderCommand`s deliver an order made by `OrderDesk` (Factory Method + Builder + Decorator), observers receive 4 events and
the receipt reaches the `Writer` through the Lab 2 Adapter. `OrderShell` changes behavior **at runtime from user input**: it
subscribes/unsubscribes observers, creates orders with chosen extras and runs/undoes commands (see the demo output in the shell test
`shellDrivenSessionChangesBehaviorAtRuntime`).

**Open for extension.** A new command = a class + one line in `Main.createShell` (`commands.put(...)`); a new observer = a class + one line;
a new extra = a decorator + one line; a new pizzeria style = a `Pizzeria` subclass. `OrderShell`, `Order`, `CommandHistory` and
`OrderEventPublisher` are not edited.

### 2.6 Test results

```
StateTest 4   ObserverTest 6   CommandTest 5   MementoTest 3   Lab3IntegrationTest 4      (Lab 3: 22)
Lab 1/2 regression tests: 19
Total: passed=41 failed=0
```
> TODO before submitting: replace this block with a screenshot of `mvn test`.

---

## 3. The other behavioral patterns (studied, not implemented)

- **Chain of Responsibility** — pass a request along handlers until one handles it. Here: order validation as a chain
  (stock check → address check → payment check), each handler can stop it or pass it on; an unhandled request ends with a defined result.
- **Interpreter** (good to know) — a grammar and an evaluator for a small language. Here: the console commands
  (`order italian margherita Ana cheese`) could be parsed into an expression tree; today `OrderShell` uses a simple dispatcher.
- **Iterator** — traverse a collection without exposing its structure. Here: an `OrderHistory` that iterates delivered orders
  by date or by customer without returning the internal list.
- **Mediator** — objects talk through a central object instead of each other. Here: a `KitchenCoordinator` between oven, cashier
  and delivery staff, so they never reference each other directly.
- **Strategy** — interchangeable algorithms chosen at runtime. Here: `DiscountStrategy` (none, student, loyalty) injected into the price calculation.
- **Template Method** — a fixed algorithm skeleton with overridable steps. Here: a `final prepare()` doing *dough → sauce → toppings → bake*,
  where each pizza type overrides only the topping step.
- **Visitor** — new operations over a structure without changing its classes. Here: a `PriceReportVisitor` / `CalorieVisitor`
  visiting pizzas and extras via `accept(visitor)` double dispatch.

## 4. Conclusions

*(Write this in your own words before the defense. True points for this project:)*
- Hardest part: undo. A command can only restore the old state cleanly through a Memento, so Command and Memento had to be designed together.
- `Order` plays three roles (context, originator, subject); keeping the notify loop in `OrderEventPublisher` and the rules in the states kept it from becoming a god class.
- State classes made transitions explicit, but the transition table is spread over six classes; a diagram helps.
- Would do differently: add a Strategy for discounts, and a redo stack in `CommandHistory`.
