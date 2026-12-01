package pizzeria.domain.factory;

import pizzeria.domain.models.Pizza;

/** Director of the Builder pattern (Lab 1): knows the recipes (the order of the steps). */
public class PizzaDirector {
    private final PizzaBuilder builder;

    public PizzaDirector(PizzaBuilder builder) { this.builder = builder; }

    public Pizza margherita(String size) {
        return builder.named("Margherita").size(size).addTopping("basil").build();
    }

    public Pizza pepperoni(String size) {
        return builder.named("Pepperoni").size(size).addTopping("pepperoni").addTopping("oregano").build();
    }
}
