package pizzeria.domain.models;

import java.util.List;
import java.util.Locale;
import java.util.Map;

/** The complex product assembled by PizzaBuilder (Lab 1). Immutable; also an OrderItem. */
public final class Pizza implements OrderItem {
    public static final Map<String, Double> SIZE_PRICES = Map.of("small", 6.0, "medium", 8.0, "large", 10.0);
    public static final Map<String, Double> CRUST_EXTRA = Map.of("classic", 0.0, "thin", 0.5, "stuffed", 1.5);
    public static final double TOPPING_PRICE = 1.0;

    private final String name;
    private final String size;
    private final String crust;
    private final String sauce;
    private final String cheese;
    private final List<String> toppings;
    private final double price;

    public Pizza(String name, String size, String crust, String sauce, String cheese,
                 List<String> toppings, double price) {
        this.name = name;
        this.size = size;
        this.crust = crust;
        this.sauce = sauce;
        this.cheese = cheese;
        this.toppings = List.copyOf(toppings);
        this.price = price;
    }

    public String name() { return name; }

    @Override
    public String description() {
        String t = toppings.isEmpty() ? "none" : String.join(", ", toppings);
        return String.format("%s: %s, %s crust, %s sauce, %s, toppings: %s", name, size, crust, sauce, cheese, t);
    }

    @Override public double price() { return price; }

    @Override
    public String toString() {
        return description() + String.format(Locale.ROOT, " -> $%.2f", price);
    }
}
