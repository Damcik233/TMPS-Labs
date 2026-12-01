package pizzeria.domain.factory;

import pizzeria.domain.models.Pizza;

public class ItalianPizzeria extends Pizzeria {
    @Override public String name() { return "Italian Pizzeria"; }

    @Override
    protected Pizza createPizza(String kind) {
        PizzaDirector director = new PizzaDirector(new PizzaBuilder().crust("thin"));   // Italian style
        return switch (kind) {
            case "margherita" -> director.margherita("medium");
            case "pepperoni" -> director.pepperoni("medium");
            default -> throw new IllegalArgumentException(name() + " doesn't make '" + kind + "'");
        };
    }
}
