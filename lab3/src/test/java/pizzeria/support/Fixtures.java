package pizzeria.support;

import pizzeria.domain.models.*;
import pizzeria.patterns.observer.OrderEvent;
import pizzeria.patterns.observer.OrderObserver;
import pizzeria.patterns.state.Order;

import java.util.ArrayList;
import java.util.List;

public final class Fixtures {
    private Fixtures() { }

    public static OrderItem pizza(double price) {
        return new OrderItem() {
            @Override public String description() { return "test pizza"; }
            @Override public double price() { return price; }
        };
    }

    public static Order order(int id) {
        return new Order(id, new Customer("Ana", Tier.MEMBER), pizza(10.0));
    }

    /** Observer that remembers every event it receives. */
    public static class Recorder implements OrderObserver {
        public final List<OrderEvent> events = new ArrayList<>();
        @Override public void onOrderEvent(OrderEvent e) { events.add(e); }
    }
}
