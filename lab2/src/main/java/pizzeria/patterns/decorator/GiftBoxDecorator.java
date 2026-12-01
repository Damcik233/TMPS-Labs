package pizzeria.patterns.decorator;

import pizzeria.domain.models.OrderItem;

public class GiftBoxDecorator extends OrderItemDecorator {
    public GiftBoxDecorator(OrderItem wrapped) { super(wrapped); }

    @Override public String description() { return wrapped.description() + " + gift box"; }

    @Override public double price() { return wrapped.price() + 2.00; }
}
