package pizzeria.patterns.state;

import pizzeria.domain.models.OrderStatus;

final class DeliveredState implements OrderState {
    @Override public OrderStatus status() { return OrderStatus.DELIVERED; }

    @Override
    public void advance(Order order) { throw new IllegalTransitionException("order is already delivered"); }

    @Override
    public void cancel(Order order) { throw new IllegalTransitionException("a delivered order cannot be cancelled"); }

    @Override public boolean allowsExtras() { return false; }
}
