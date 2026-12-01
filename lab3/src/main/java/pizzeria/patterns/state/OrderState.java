package pizzeria.patterns.state;

import pizzeria.domain.models.OrderStatus;

/** State interface. Each concrete state decides what is allowed and which state comes next. */
public interface OrderState {
    OrderStatus status();

    void advance(Order order);

    void cancel(Order order);

    boolean allowsExtras();
}
