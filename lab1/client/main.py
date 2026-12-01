"""Client: uses the domain classes without knowing how objects are created."""
from domain.factory.pizza_builder import PizzaBuilder
from domain.factory.pizzeria import AmericanPizzeria, ItalianPizzeria
from domain.order_logger import OrderLogger


def main() -> None:
    print("--- Singleton ---")
    print("Same logger object:", OrderLogger() is OrderLogger())

    print("\n--- Factory Method (+ Builder inside) ---")
    for pizzeria in (ItalianPizzeria(), AmericanPizzeria()):
        print(pizzeria.order_pizza("margherita"))

    print("\n--- Builder used directly (custom pizza) ---")
    custom = (PizzaBuilder().named("My pizza").size("small").crust("thin")
              .add_topping("mushrooms").add_topping("olives").build())
    print(custom)

    print("\nTotal log entries:", len(OrderLogger().entries))


if __name__ == "__main__":
    main()
