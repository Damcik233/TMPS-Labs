from dataclasses import dataclass, field

SIZE_PRICES = {"small": 6.0, "medium": 8.0, "large": 10.0}
CRUST_EXTRA = {"classic": 0.0, "thin": 0.5, "stuffed": 1.5}
TOPPING_PRICE = 1.0


@dataclass
class Pizza:
    """The complex product assembled by the PizzaBuilder."""
    name: str
    size: str
    crust: str
    sauce: str
    cheese: str
    toppings: list = field(default_factory=list)
    price: float = 0.0

    def __str__(self) -> str:
        toppings = ", ".join(self.toppings) or "none"
        return (f"{self.name}: {self.size}, {self.crust} crust, {self.sauce} sauce, "
                f"{self.cheese}, toppings: {toppings} -> ${self.price:.2f}")
