from domain.models.pizza import Pizza, SIZE_PRICES, CRUST_EXTRA, TOPPING_PRICE


class PizzaBuilder:
    """BUILDER: creates a Pizza step by step. Each setter returns self (chaining)."""

    def __init__(self):
        self.reset()

    def reset(self):
        self._name = "Custom pizza"
        self._size = "medium"
        self._crust = "classic"
        self._sauce = "tomato"
        self._cheese = "mozzarella"
        self._toppings = []
        return self

    def named(self, name):
        self._name = name
        return self

    def size(self, size):
        if size not in SIZE_PRICES:
            raise ValueError(f"Unknown size: {size}")
        self._size = size
        return self

    def crust(self, crust):
        if crust not in CRUST_EXTRA:
            raise ValueError(f"Unknown crust: {crust}")
        self._crust = crust
        return self

    def sauce(self, sauce):
        self._sauce = sauce
        return self

    def cheese(self, cheese):
        self._cheese = cheese
        return self

    def add_topping(self, topping):
        self._toppings.append(topping)
        return self

    def build(self) -> Pizza:
        price = (SIZE_PRICES[self._size] + CRUST_EXTRA[self._crust]
                 + TOPPING_PRICE * len(self._toppings))
        pizza = Pizza(self._name, self._size, self._crust, self._sauce,
                      self._cheese, list(self._toppings), price)
        self.reset()  # the builder is ready for the next pizza
        return pizza
