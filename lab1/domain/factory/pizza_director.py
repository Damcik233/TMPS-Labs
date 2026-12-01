from domain.factory.pizza_builder import PizzaBuilder
from domain.models.pizza import Pizza


class PizzaDirector:
    """Director of the Builder pattern: knows the recipes (the order of the steps)."""

    def __init__(self, builder: PizzaBuilder):
        self.builder = builder

    def margherita(self, size: str = "medium") -> Pizza:
        return (self.builder.named("Margherita").size(size)
                .add_topping("basil").build())

    def pepperoni(self, size: str = "medium") -> Pizza:
        return (self.builder.named("Pepperoni").size(size)
                .add_topping("pepperoni").add_topping("oregano").build())
