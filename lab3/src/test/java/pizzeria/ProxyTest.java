package pizzeria;

import org.junit.jupiter.api.Test;
import pizzeria.domain.OrderService;
import pizzeria.domain.models.*;
import pizzeria.patterns.decorator.ExtraCheeseDecorator;
import pizzeria.patterns.proxy.*;
import pizzeria.support.RecordingOrderService;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ProxyTest {
    private final Customer guest = new Customer("g", Tier.GUEST);
    private final Customer member = new Customer("m", Tier.MEMBER);

    @Test
    void blocksUnauthorizedAndNeverTouchesRealService() {
        RecordingOrderService real = new RecordingOrderService();
        OrderService proxy = new OrderServiceProxy(real, new MinimumTierPolicy(Tier.MEMBER));
        Receipt r = proxy.placeOrder(guest, OrderRequest.of("margherita"));
        assertFalse(r.accepted());
        assertTrue(r.message().contains("MEMBER"));
        assertTrue(real.received.isEmpty());
    }

    @Test
    void passesAuthorizedRequestsThroughUnchanged() {
        RecordingOrderService real = new RecordingOrderService();
        OrderService proxy = new OrderServiceProxy(real, new MinimumTierPolicy(Tier.MEMBER));
        OrderRequest request = OrderRequest.of("margherita").with(ExtraCheeseDecorator::new);
        Receipt r = proxy.placeOrder(member, request);
        assertSame(request, real.received.get(0));    // same request instance, nothing altered
        assertSame(real.answer, r);                   // same receipt returned
    }

    @Test
    void everyPolicyMustAgreeAndTheFirstDenialIsReported() {
        RecordingOrderService real = new RecordingOrderService();
        OrderService proxy = new OrderServiceProxy(real, new MinimumTierPolicy(Tier.GUEST), new GuestExtrasLimitPolicy(0));
        Receipt r = proxy.placeOrder(guest, OrderRequest.of("pepperoni").with(ExtraCheeseDecorator::new));
        assertFalse(r.accepted());
        assertTrue(r.message().contains("at most 0"));
        assertTrue(real.received.isEmpty());
    }

    @Test
    void newPolicyCanBePluggedInWithoutChangingTheProxy() {
        RecordingOrderService real = new RecordingOrderService();
        OrderPolicy noPepperoni = (c, req) -> req.kind().equals("pepperoni") ? Optional.of("sold out") : Optional.empty();
        OrderService proxy = new OrderServiceProxy(real, noPepperoni);
        assertFalse(proxy.placeOrder(member, OrderRequest.of("pepperoni")).accepted());
        assertTrue(proxy.placeOrder(member, OrderRequest.of("margherita")).accepted());
        assertEquals(1, real.received.size());
    }
}
