package pizzeria.patterns.state;

import pizzeria.domain.models.OrderStatus;

final class ReceivedState implements OrderState {
    @Override public OrderStatus status() { return OrderStatus.RECEIVED; }

    @Override public void advance(Order order) { order.setState(new PreparingState(), "kitchen started preparing"); }

    @Override public void cancel(Order order) { order.setState(new CancelledState(), "cancelled, full refund"); }

    @Override public boolean allowsExtras() { return true; }
}
