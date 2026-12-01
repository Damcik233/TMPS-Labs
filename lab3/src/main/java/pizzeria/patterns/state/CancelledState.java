package pizzeria.patterns.state;

import pizzeria.domain.models.OrderStatus;

final class CancelledState implements OrderState {
    @Override public OrderStatus status() { return OrderStatus.CANCELLED; }

    @Override
    public void advance(Order order) { throw new IllegalTransitionException("order is cancelled"); }

    @Override
    public void cancel(Order order) { throw new IllegalTransitionException("order is already cancelled"); }

    @Override public boolean allowsExtras() { return false; }
}
