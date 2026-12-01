# Creational Design Patterns


## Author: <Your Name>

----

## Objectives:

* Get familiar with the Creational DPs;
* Choose a specific domain (a pizzeria order system);
* Implement at least 3 CDPs for the specific domain;


## Used Design Patterns:

* Singleton
* Builder
* Factory Method


## Project structure

```
client/
  main.py                  # entry point, uses the domain
domain/
  order_logger.py          # Singleton
  models/
    pizza.py               # Pizza model (the product)
  factory/
    pizza_builder.py       # Builder
    pizza_director.py      # Director of the Builder
    pizzeria.py            # Factory Method (creator + concrete creators)
```

Run from the project root (Python 3.8+, standard library only): `python -m client.main`


## Implementation

The domain is a pizzeria. A `Pizza` has many parts (size, crust, sauce, cheese, toppings, price), so it is
created by a **Builder**. Each pizzeria style (Italian, American) decides which pizza it makes through a
**Factory Method**. All pizzerias write to a single shared log, which is a **Singleton**.

### Singleton: `OrderLogger`

`__new__` creates the instance only once and returns the same object on every later call. A lock with a
double check keeps creation safe when threads are used.

```python
class OrderLogger:
    _instance = None
    _lock = threading.Lock()

    def __new__(cls):
        if cls._instance is None:
            with cls._lock:
                if cls._instance is None:
                    instance = super().__new__(cls)
                    instance._entries = []
                    cls._instance = instance
        return cls._instance
```

### Builder: `PizzaBuilder` and `PizzaDirector`

The builder sets one part per method and returns `self`, so calls can be chained. `build()` computes the
price, returns the `Pizza` and resets the builder. The director stores the recipes (order of the steps).

```python
custom = (PizzaBuilder().named("My pizza").size("small").crust("thin")
          .add_topping("mushrooms").add_topping("olives").build())
```

### Factory Method: `Pizzeria.create_pizza()`

`Pizzeria` declares the abstract factory method and the shared `order_pizza()` workflow. The subclasses
`ItalianPizzeria` and `AmericanPizzeria` override `create_pizza()`, so the same order gives different pizzas.

```python
class Pizzeria(ABC):
    @abstractmethod
    def create_pizza(self, kind: str) -> Pizza: ...

    def order_pizza(self, kind: str) -> Pizza:
        pizza = self.create_pizza(kind)
        OrderLogger().log(f"{self.name}: prepared {pizza.name}")
        return pizza
```

The patterns cooperate: the factory method uses the builder, and every pizzeria uses the singleton logger.


## Conclusions / Screenshots / Results

Output of `python -m client.main`:

```
--- Singleton ---
Same logger object: True

--- Factory Method (+ Builder inside) ---
[11:50:22] Italian Pizzeria: prepared Margherita ($9.50)
[11:50:22] Italian Pizzeria: baked and boxed Margherita
Margherita: medium, thin crust, tomato sauce, mozzarella, toppings: basil -> $9.50
[11:50:22] American Pizzeria: prepared Margherita ($12.50)
[11:50:22] American Pizzeria: baked and boxed Margherita
Margherita: large, stuffed crust, tomato sauce, cheddar, toppings: basil -> $12.50

--- Builder used directly (custom pizza) ---
My pizza: small, thin crust, tomato sauce, mozzarella, toppings: mushrooms, olives -> $8.50

Total log entries: 4
```

* **Singleton** guarantees one shared logger, so all objects write to the same place.
* **Builder** avoids a constructor with many arguments and lets the same steps produce different pizzas.
* **Factory Method** moves the choice of the concrete product into subclasses, so new pizzerias can be added
  without changing `order_pizza()`.
* The three patterns reduce coupling between the client and the concrete classes, which makes the code easier
  to extend.
