package pizzeria.domain.factory;

import pizzeria.domain.models.Customer;
import pizzeria.domain.models.OrderItem;
import pizzeria.domain.models.Pizza;
import pizzeria.patterns.state.Order;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.UnaryOperator;

/**
 * Creates Orders: the pizza comes from a Pizzeria (Factory Method + Builder, Lab 1), the extras are
 * Decorators (Lab 2). Depends on the Pizzeria abstraction, so new pizzeria styles need no change here.
 */
public class OrderDesk {
    private final Map<String, Pizzeria> pizzerias;
    private final AtomicInteger ids = new AtomicInteger();

    public OrderDesk(Map<String, Pizzeria> pizzerias) { this.pizzerias = Map.copyOf(pizzerias); }

    public Order open(String style, String kind, Customer customer, List<UnaryOperator<OrderItem>> extras) {
        Pizzeria pizzeria = pizzerias.get(style);
        if (pizzeria == null) throw new IllegalArgumentException("Unknown pizzeria style: " + style);
        Pizza pizza = pizzeria.makePizza(kind);
        OrderItem item = pizza;
        for (UnaryOperator<OrderItem> extra : extras) item = extra.apply(item);
        return new Order(ids.incrementAndGet(), customer, item);
    }
}
