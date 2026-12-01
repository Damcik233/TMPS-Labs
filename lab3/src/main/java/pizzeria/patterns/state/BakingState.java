package pizzeria.patterns.state;

import pizzeria.domain.models.OrderStatus;

final class BakingState implements OrderState {
    @Override public OrderStatus status() { return OrderStatus.BAKING; }

    @Override public void advance(Order order) { order.setState(new ReadyState(), "baked and boxed"); }

    @Override
    public void cancel(Order order) {
        throw new IllegalTransitionException("too late to cancel: the pizza is already baking");
    }

    @Override public boolean allowsExtras() { return false; }
}
