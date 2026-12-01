# Laboratory Work No. 2 — Structural Design Patterns

**Student:** Frunza Damian, FAF-243  **Course:** TMPS  **Language:** Java 17

## 1. Domain description

An **online pizzeria order system**, built on Lab 1. A customer sends an `OrderRequest` (pizza kind + extras)
to an `OrderService`. The real service asks a `Pizzeria` (Factory Method) to prepare the pizza — which uses the
`PizzaBuilder` and logs through the `OrderLogger` singleton — then applies the extras and prints a receipt.
Client code only knows `OrderService`, `OrderRequest` and `Receipt`.

**Lab 1 reuse.** Singleton, Builder and Factory Method were ported from Python to Java (Lab 2 forbids Python)
and create every `Pizza` that the structural patterns work with.

Main execution path (the patterns interact):

```
Main (client)
  -> OrderServiceProxy                    [Proxy]      checks customer tier / extras limit
  -> PizzeriaOrderService                              real subject
       -> Pizzeria.orderPizza()           [Factory Method + Builder + Singleton]  (Lab 1)
       -> ExtraCheese / DippingSauce / GiftBox        [Decorators] wrap the Pizza
       -> WriterReceiptPrinterAdapter -> java.io.Writer  [Adapter]
```

| Pattern | Real problem it solves in this project |
|---|---|
| Decorator | Customers combine extras (cheese, dip, gift box) freely. One subclass per combination would explode; wrapping lets extras stack at runtime in any order. |
| Proxy | Order rules (members only, guests limited to 1 extra) must run *before* the kitchen is touched, without changing `OrderService` or the real service. |
| Adapter | The domain wants `print(Receipt)`; the JDK offers `Writer.write(String)` + checked `IOException`. The adapter converts the data and the error type. |

---

## 2. Patterns

### 2.1 Decorator

```mermaid
classDiagram
    class OrderItem {
        <<interface>>
        +description() String
        +price() double
    }
    class Pizza {
        -String name
        -double price
    }
    class OrderItemDecorator {
        <<abstract>>
        #OrderItem wrapped
        +description() String
        +price() double
    }
    class ExtraCheeseDecorator
    class DippingSauceDecorator {
        -String sauce
    }
    class GiftBoxDecorator
    OrderItem <|.. Pizza
    OrderItem <|.. OrderItemDecorator
    OrderItemDecorator o--> OrderItem : wraps
    OrderItemDecorator <|-- ExtraCheeseDecorator
    OrderItemDecorator <|-- DippingSauceDecorator
    OrderItemDecorator <|-- GiftBoxDecorator
```

Source: [`ExtraCheeseDecorator.java`](src/main/java/pizzeria/patterns/decorator/ExtraCheeseDecorator.java),
[`OrderItemDecorator.java`](src/main/java/pizzeria/patterns/decorator/OrderItemDecorator.java)

```java
public abstract class OrderItemDecorator implements OrderItem {
    protected final OrderItem wrapped;

    protected OrderItemDecorator(OrderItem wrapped) { this.wrapped = wrapped; }

    @Override public String description() { return wrapped.description(); }
    @Override public double price() { return wrapped.price(); }
}

public class ExtraCheeseDecorator extends OrderItemDecorator {
    public ExtraCheeseDecorator(OrderItem wrapped) { super(wrapped); }

    @Override public String description() { return wrapped.description() + " + extra cheese"; }
    @Override public double price() { return wrapped.price() + 1.50; }
}
```
Each decorator *is an* `OrderItem` and *has an* `OrderItem`: it calls the wrapped object and adds its own
description and price. Because it wraps the interface (not `Pizza`), decorators stack in any order and can wrap
other decorators.

**Unit tests** — [`DecoratorTest`](src/test/java/pizzeria/DecoratorTest.java)

| Test | What it checks |
|---|---|
| `stackedInOneOrderGivesExpectedDescriptionAndPrice` | cheese → dip → box: description in that order, price 14.25 |
| `stackedInReverseOrderKeepsTheSameTotalButReordersTheDescription` | box → dip → cheese: same total 14.25, reversed description |
| `decoratingDoesNotChangeTheWrappedObject` | the wrapped item is untouched |
| `sameDecoratorCanBeAppliedTwice` | two extra cheeses cost 13.00 on a 10.00 base |
| `newDecoratorCanBeAddedWithoutEditingExistingClasses` | a brand-new decorator stacks with the existing ones |

### 2.2 Proxy

```mermaid
classDiagram
    class OrderService {
        <<interface>>
        +placeOrder(Customer, OrderRequest) Receipt
    }
    class PizzeriaOrderService {
        -Pizzeria pizzeria
        -ReceiptPrinter printer
        +placeOrder(Customer, OrderRequest) Receipt
    }
    class OrderServiceProxy {
        -OrderService real
        -List~OrderPolicy~ policies
        +placeOrder(Customer, OrderRequest) Receipt
    }
    class OrderPolicy {
        <<interface>>
        +check(Customer, OrderRequest) Optional~String~
    }
    class MinimumTierPolicy
    class GuestExtrasLimitPolicy
    OrderService <|.. PizzeriaOrderService
    OrderService <|.. OrderServiceProxy
    OrderServiceProxy o--> OrderService : real
    OrderServiceProxy o--> OrderPolicy
    OrderPolicy <|.. MinimumTierPolicy
    OrderPolicy <|.. GuestExtrasLimitPolicy
```

Source: [`OrderServiceProxy.java`](src/main/java/pizzeria/patterns/proxy/OrderServiceProxy.java)

```java
@Override
public Receipt placeOrder(Customer customer, OrderRequest request) {
    for (OrderPolicy policy : policies) {
        Optional<String> denial = policy.check(customer, request);
        if (denial.isPresent()) {
            return Receipt.rejected(customer.name(), "access denied: " + denial.get());
        }
    }
    return real.placeOrder(customer, request);          // unchanged pass-through
}
```
The proxy implements the same `OrderService` interface as the real service, runs every policy first, and
forwards the *same* request object when all allow it — so a rejected order never reaches the kitchen or the logger.

**Unit tests** — [`ProxyTest`](src/test/java/pizzeria/ProxyTest.java)

| Test | What it checks |
|---|---|
| `blocksUnauthorizedAndNeverTouchesRealService` | a guest is rejected; the stub received nothing |
| `passesAuthorizedRequestsThroughUnchanged` | same request instance reaches the stub; same receipt returned |
| `everyPolicyMustAgreeAndTheFirstDenialIsReported` | several policies combine; first denial message is returned |
| `newPolicyCanBePluggedInWithoutChangingTheProxy` | a lambda policy works without editing the proxy |

### 2.3 Adapter

```mermaid
classDiagram
    class ReceiptPrinter {
        <<interface>>
        +print(Receipt) void
    }
    class WriterReceiptPrinterAdapter {
        -Writer adaptee
        +print(Receipt) void
    }
    class Writer {
        <<java.io, JDK>>
        +write(String) void
        +flush() void
    }
    class PrintingException
    ReceiptPrinter <|.. WriterReceiptPrinterAdapter
    WriterReceiptPrinterAdapter o--> Writer : adaptee
    WriterReceiptPrinterAdapter ..> PrintingException : throws
```

Source: [`WriterReceiptPrinterAdapter.java`](src/main/java/pizzeria/patterns/adapter/WriterReceiptPrinterAdapter.java)

```java
@Override
public void print(Receipt receipt) {
    String line = String.format(Locale.ROOT, "RECEIPT | %s | %s | $%.2f\n",
            receipt.customer(), receipt.description(), receipt.total());
    try {
        adaptee.write(line);                     // translate the call
        adaptee.flush();
    } catch (IOException e) {
        throw new PrintingException("Cannot print receipt for " + receipt.customer(), e);   // translate the error
    }
}
```
The adapter converts our domain object into the text that `java.io.Writer` understands, and converts the
adaptee's checked `IOException` into the domain's `PrintingException`. `Writer` is JDK code that we cannot change.

**Unit tests** — [`AdapterTest`](src/test/java/pizzeria/AdapterTest.java)

| Test | What it checks |
|---|---|
| `translatesReceiptIntoTextWrittenToTheWriter` | exact text produced for a receipt |
| `translatesCheckedIoExceptionIntoDomainException` | `IOException` becomes `PrintingException` with the cause kept |
| `flushesTheWriterAfterEveryReceipt` | the adaptee's `flush()` is called once per receipt |

### 2.4 Interaction, Lab 1 reuse and extension

[`IntegrationTest`](src/test/java/pizzeria/IntegrationTest.java) drives the whole chain with the real classes:

- `allowedOrderTravelsThroughEveryPattern` — Italian margherita (Builder price 9.50) + extra cheese + garlic dip
  = 11.75, and the exact text arrives at the `Writer` through the Adapter.
- `deniedOrderStopsAtTheProxyAndLeavesNoTrace` — nothing is printed and the singleton log gets no new entry.
- `sameClientCodeWorksWithAnotherPizzeria` — the Factory Method gives another pizza, the client is unchanged.

**Open for extension.** Demo step 5 adds a *new decorator* (cola), a *new policy* (no pineapple) and a *new printer*
using new code only; no existing class is modified. A new pizzeria style is likewise just a new `Pizzeria` subclass.

### 2.5 Test results

```
CreationalPatternsTest  3 passed      DecoratorTest      5 passed      AdapterTest      3 passed
ProxyTest               4 passed      IntegrationTest    4 passed
Total: passed=19 failed=0
```
> TODO before submitting: replace this block with a screenshot of `mvn test`.

---

## 3. The other structural patterns (studied, not implemented)

- **Bridge** — separate an abstraction from its implementation so both vary independently. In this domain:
  `Order type` (dine-in, delivery) × `Payment method` (cash, card), each side with several variants.
- **Composite** — treat a single item and a group uniformly. In this domain: a `Combo` of several pizzas that
  implements `OrderItem` and sums the prices of its children, with no `instanceof` in the client.
- **Facade** — one simple interface over a complex subsystem. In this domain: `PizzeriaFacade.quickOrder(...)`
  hiding builder, factory, decorators and printing. It must delegate, not hold business logic.
- **Flyweight** — share common immutable state among many objects. In this domain: shared `Topping` objects
  (name, price) reused by thousands of pizzas; the per-pizza data stays outside the flyweight.

## 4. Conclusions

*(Write this in your own words before the defense. True points for this project:)*
- Hardest part: keeping the patterns cooperating — the decorators had to wrap the `OrderItem` interface, not `Pizza`,
  and the proxy had to share the real service's interface so the client never changes.
- Porting Lab 1 to Java kept the creational patterns intact; the Builder's `reset()` after `build()` matters.
- The Adapter needed a real adaptee, so a JDK class (`Writer`) was used; exception translation was half of the work.
- Would do differently: add a Facade as the single client entry point, and use a real third-party library as adaptee.
