from abc import ABC, abstractmethod

from domain.factory.pizza_builder import PizzaBuilder
from domain.factory.pizza_director import PizzaDirector
from domain.models.pizza import Pizza
from domain.order_logger import OrderLogger


class Pizzeria(ABC):
    """FACTORY METHOD (creator): declares create_pizza(); subclasses implement it."""

    name: str

    @abstractmethod
    def create_pizza(self, kind: str) -> Pizza:
        """The factory method."""

    def order_pizza(self, kind: str) -> Pizza:
        """Shared workflow; it works with whichever pizza the factory method returns."""
        log = OrderLogger()  # the Singleton, shared by every pizzeria
        pizza = self.create_pizza(kind)
        log.log(f"{self.name}: prepared {pizza.name} (${pizza.price:.2f})")
        log.log(f"{self.name}: baked and boxed {pizza.name}")
        return pizza


class ItalianPizzeria(Pizzeria):
    name = "Italian Pizzeria"

    def create_pizza(self, kind: str) -> Pizza:
        director = PizzaDirector(PizzaBuilder().crust("thin"))  # Italian style
        if kind == "margherita":
            return director.margherita("medium")
        if kind == "pepperoni":
            return director.pepperoni("medium")
        raise ValueError(f"{self.name} doesn't make '{kind}'")


class AmericanPizzeria(Pizzeria):
    name = "American Pizzeria"

    def create_pizza(self, kind: str) -> Pizza:
        director = PizzaDirector(PizzaBuilder().crust("stuffed").cheese("cheddar"))
        if kind == "margherita":
            return director.margherita("large")
        if kind == "pepperoni":
            return director.pepperoni("large")
        raise ValueError(f"{self.name} doesn't make '{kind}'")
