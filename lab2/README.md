# TMPS Lab 2 — Structural Design Patterns (Pizzeria)

Extends **Lab 1** (creational patterns, pizzeria order system). Lab 1 was written in Python; Lab 2 forbids Python,
so the Lab 1 code was **ported to Java 17** (same classes, same behaviour) and extended with structural patterns.
The original Python project is kept untouched in [`lab1-python/`](lab1-python).

| Kind | Patterns |
|---|---|
| Creational (Lab 1, reused) | Singleton, Builder, Factory Method |
| Structural (Lab 2) | **Adapter, Decorator, Proxy** |

## Requirements
- JDK 17+
- Maven 3.8+

## Run the tests (one command)
```
mvn test
```

## Run the demo
```
mvn -q compile exec:java
```

## Structure
```
src/main/java/pizzeria/
  domain/
    OrderLogger.java            Singleton (Lab 1)
    OrderService.java           abstraction used by the client (implemented by the real service AND the Proxy)
    ReceiptPrinter.java         Adapter target
    PizzeriaOrderService.java   real subject; uses Factory Method + Builder, Decorators, Adapter
    models/                     Pizza, OrderItem, Customer, Tier, OrderRequest, Receipt
    factory/                    PizzaBuilder, PizzaDirector, Pizzeria + Italian/American (Lab 1)
  patterns/
    adapter/    WriterReceiptPrinterAdapter   (adapts java.io.Writer)
    decorator/  OrderItemDecorator, ExtraCheeseDecorator, DippingSauceDecorator, GiftBoxDecorator
    proxy/      OrderServiceProxy, OrderPolicy, MinimumTierPolicy, GuestExtrasLimitPolicy
  client/       Main (demo)
src/test/java/pizzeria/   CreationalPatternsTest, AdapterTest, DecoratorTest, ProxyTest, IntegrationTest
lab1-python/              original Lab 1
REPORT.md
```
