# TMPS Lab 3 — Behavioral Design Patterns (Pizzeria)

Extends **Lab 2** (which extends Lab 1). Java 17, console application.

| Lab | Patterns |
|---|---|
| Lab 1 (creational) | Singleton `OrderLogger`, Builder `PizzaBuilder`, Factory Method `Pizzeria` |
| Lab 2 (structural) | Adapter `WriterReceiptPrinterAdapter`, Decorator (extras), Proxy `OrderServiceProxy` |
| **Lab 3 (behavioral)** | **State, Observer, Command, Memento** |

## Requirements
- JDK 17+
- Maven 3.8+

## Run the tests (one command)
```
mvn test
```

## Run the demo
```
mvn -q compile exec:java                       # scripted demo
mvn -q compile exec:java -Dexec.args="-i"      # interactive console
```

Interactive commands: `order <italian|american> <margherita|pepperoni> <customer> [cheese dip box]`,
`advance <id>`, `cancel <id>`, `extra <id> <cheese|dip|box>`, `undo`, `observe <customer|kitchen|stats|receipt>`,
`unobserve <name>`, `list`, `history`, `help`, `quit`.

## New in Lab 3
```
src/main/java/pizzeria/
  patterns/
    state/      Order (context + memento originator), OrderState, Received/Preparing/Baking/Ready/Delivered/Cancelled
    observer/   OrderSubject, OrderObserver, OrderEvent, OrderEventPublisher,
                CustomerNotifier, KitchenDisplay, SalesStatistics, ReceiptObserver
    command/    OrderCommand, AdvanceOrderCommand, CancelOrderCommand, AddExtraCommand, CommandHistory
  domain/factory/OrderDesk.java   creates Orders using Lab 1 + Lab 2 patterns
  client/       Main (wiring + demo script), OrderShell (runtime console), Lab2Demo (old demo)
src/test/java/pizzeria/   StateTest, ObserverTest, MementoTest, CommandTest, Lab3IntegrationTest (+ Lab 1/2 tests)
REPORT.md
```
