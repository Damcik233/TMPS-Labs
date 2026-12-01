package pizzeria.domain.factory;

import pizzeria.domain.models.Pizza;

public class AmericanPizzeria extends Pizzeria {
    @Override public String name() { return "American Pizzeria"; }

    @Override
    protected Pizza createPizza(String kind) {
        PizzaDirector director = new PizzaDirector(new PizzaBuilder().crust("stuffed").cheese("cheddar"));
        return switch (kind) {
            case "margherita" -> director.margherita("large");
            case "pepperoni" -> director.pepperoni("large");
            default -> throw new IllegalArgumentException(name() + " doesn't make '" + kind + "'");
        };
    }
}
