package pizzeria.domain.factory;

import pizzeria.domain.models.Pizza;

import java.util.ArrayList;
import java.util.List;

/** BUILDER (Lab 1): creates a Pizza step by step. Each setter returns this (chaining). */
public class PizzaBuilder {
    private String name;
    private String size;
    private String crust;
    private String sauce;
    private String cheese;
    private List<String> toppings;

    public PizzaBuilder() { reset(); }

    public PizzaBuilder reset() {
        name = "Custom pizza";
        size = "medium";
        crust = "classic";
        sauce = "tomato";
        cheese = "mozzarella";
        toppings = new ArrayList<>();
        return this;
    }

    public PizzaBuilder named(String name) { this.name = name; return this; }

    public PizzaBuilder size(String size) {
        if (!Pizza.SIZE_PRICES.containsKey(size)) throw new IllegalArgumentException("Unknown size: " + size);
        this.size = size;
        return this;
    }

    public PizzaBuilder crust(String crust) {
        if (!Pizza.CRUST_EXTRA.containsKey(crust)) throw new IllegalArgumentException("Unknown crust: " + crust);
        this.crust = crust;
        return this;
    }

    public PizzaBuilder sauce(String sauce) { this.sauce = sauce; return this; }

    public PizzaBuilder cheese(String cheese) { this.cheese = cheese; return this; }

    public PizzaBuilder addTopping(String topping) { toppings.add(topping); return this; }

    public Pizza build() {
        double price = Pizza.SIZE_PRICES.get(size) + Pizza.CRUST_EXTRA.get(crust)
                + Pizza.TOPPING_PRICE * toppings.size();
        Pizza pizza = new Pizza(name, size, crust, sauce, cheese, toppings, price);
        reset();                                   // the builder is ready for the next pizza
        return pizza;
    }
}
