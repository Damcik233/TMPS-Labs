package pizzeria;

import org.junit.jupiter.api.Test;
import pizzeria.domain.models.OrderStatus;
import pizzeria.patterns.decorator.ExtraCheeseDecorator;
import pizzeria.patterns.state.IllegalTransitionException;
import pizzeria.patterns.state.Order;

import static org.junit.jupiter.api.Assertions.*;
import static pizzeria.support.Fixtures.order;

class StateTest {

    @Test
    void validTransitionsFollowTheLifecycle() {
        Order o = order(1);
        assertEquals(OrderStatus.RECEIVED, o.status());
        o.advance(); assertEquals(OrderStatus.PREPARING, o.status());
        o.advance(); assertEquals(OrderStatus.BAKING, o.status());
        o.advance(); assertEquals(OrderStatus.READY, o.status());
        o.advance(); assertEquals(OrderStatus.DELIVERED, o.status());
    }

    @Test
    void forbiddenTransitionsAreRejectedAndKeepTheState() {
        Order o = order(1);
        o.advance(); o.advance();                                         // Baking
        assertThrows(IllegalTransitionException.class, o::cancel);        // too late to cancel
        assertEquals(OrderStatus.BAKING, o.status());

        o.advance(); o.advance();                                         // Delivered
        assertThrows(IllegalTransitionException.class, o::advance);
        assertThrows(IllegalTransitionException.class, o::cancel);
        assertEquals(OrderStatus.DELIVERED, o.status());
    }

    @Test
    void cancellingIsAllowedEarlyAndFinal() {
        Order o = order(1);
        o.advance();                                                      // Preparing
        o.cancel();
        assertEquals(OrderStatus.CANCELLED, o.status());
        assertThrows(IllegalTransitionException.class, o::advance);
        assertThrows(IllegalTransitionException.class, o::cancel);
    }

    @Test
    void extrasAreAcceptedOnlyInTheReceivedState() {
        Order o = order(1);
        o.addExtra(ExtraCheeseDecorator::new);
        assertEquals(11.5, o.total(), 0.001);
        o.advance();
        assertThrows(IllegalTransitionException.class, () -> o.addExtra(ExtraCheeseDecorator::new));
        assertEquals(11.5, o.total(), 0.001);
    }
}
