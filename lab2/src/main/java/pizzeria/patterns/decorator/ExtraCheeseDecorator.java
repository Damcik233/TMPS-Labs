package pizzeria.patterns.decorator;

import pizzeria.domain.models.OrderItem;

public class ExtraCheeseDecorator extends OrderItemDecorator {
    public ExtraCheeseDecorator(OrderItem wrapped) { super(wrapped); }

    @Override public String description() { return wrapped.description() + " + extra cheese"; }

    @Override public double price() { return wrapped.price() + 1.50; }
}
