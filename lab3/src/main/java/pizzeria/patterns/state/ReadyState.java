package pizzeria.patterns.state;

import pizzeria.domain.models.OrderStatus;

final class ReadyState implements OrderState {
    @Override public OrderStatus status() { return OrderStatus.READY; }

    @Override public void advance(Order order) { order.setState(new DeliveredState(), "delivered to the customer"); }

    @Override
    public void cancel(Order order) {
        throw new IllegalTransitionException("too late to cancel: the pizza is ready");
    }

    @Override public boolean allowsExtras() { return false; }
}
