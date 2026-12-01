package pizzeria.patterns.state;

import pizzeria.domain.models.OrderStatus;

final class PreparingState implements OrderState {
    @Override public OrderStatus status() { return OrderStatus.PREPARING; }

    @Override public void advance(Order order) { order.setState(new BakingState(), "pizza is in the oven"); }

    @Override public void cancel(Order order) { order.setState(new CancelledState(), "cancelled, partial refund"); }

    @Override public boolean allowsExtras() { return false; }
}
