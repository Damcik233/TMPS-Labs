package pizzeria.patterns.decorator;

import pizzeria.domain.models.OrderItem;

public class DippingSauceDecorator extends OrderItemDecorator {
    private final String sauce;

    public DippingSauceDecorator(OrderItem wrapped, String sauce) {
        super(wrapped);
        this.sauce = sauce;
    }

    @Override public String description() { return wrapped.description() + " + " + sauce + " dip"; }

    @Override public double price() { return wrapped.price() + 0.75; }
}
