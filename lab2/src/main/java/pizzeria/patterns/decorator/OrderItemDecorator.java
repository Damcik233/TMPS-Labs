package pizzeria.patterns.decorator;

import pizzeria.domain.models.OrderItem;

/** Base decorator: wraps any OrderItem (not a concrete Pizza) and forwards to it. */
public abstract class OrderItemDecorator implements OrderItem {
    protected final OrderItem wrapped;

    protected OrderItemDecorator(OrderItem wrapped) { this.wrapped = wrapped; }

    @Override public String description() { return wrapped.description(); }

    @Override public double price() { return wrapped.price(); }
}
