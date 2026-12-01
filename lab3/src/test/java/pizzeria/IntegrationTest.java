package pizzeria;

import org.junit.jupiter.api.Test;
import pizzeria.domain.OrderLogger;
import pizzeria.domain.OrderService;
import pizzeria.domain.PizzeriaOrderService;
import pizzeria.domain.factory.AmericanPizzeria;
import pizzeria.domain.factory.ItalianPizzeria;
import pizzeria.domain.models.*;
import pizzeria.patterns.adapter.WriterReceiptPrinterAdapter;
import pizzeria.patterns.decorator.*;
import pizzeria.patterns.proxy.*;

import java.io.OutputStream;
import java.io.PrintStream;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.*;

/** Whole chain: Proxy -> service -> Factory Method/Builder/Singleton -> Decorators -> Adapter. */
class IntegrationTest {
    private final StringWriter paper = new StringWriter();

    private OrderService italian() {
        OrderLogger.getInstance().setOutput(new PrintStream(OutputStream.nullOutputStream()));
        return new OrderServiceProxy(
                new PizzeriaOrderService(new ItalianPizzeria(), new WriterReceiptPrinterAdapter(paper)),
                new MinimumTierPolicy(Tier.GUEST), new GuestExtrasLimitPolicy(1));
    }

    @Test
    void allowedOrderTravelsThroughEveryPattern() {
        Receipt r = italian().placeOrder(new Customer("Ana", Tier.MEMBER), OrderRequest.of("margherita")
                .with(ExtraCheeseDecorator::new).with(p -> new DippingSauceDecorator(p, "garlic")));

        assertTrue(r.accepted());
        assertEquals(9.5 + 1.5 + 0.75, r.total(), 0.001);       // Builder price + Decorator prices
        assertEquals("RECEIPT | Ana | Margherita: medium, thin crust, tomato sauce, mozzarella, toppings: basil"
                + " + extra cheese + garlic dip | $11.75\n", paper.toString());   // reached the Adapter
    }

    @Test
    void deniedOrderStopsAtTheProxyAndLeavesNoTrace() {
        OrderService service = italian();
        int logsBefore = OrderLogger.getInstance().entries().size();

        Receipt r = service.placeOrder(new Customer("Guest", Tier.GUEST), OrderRequest.of("pepperoni")
                .with(ExtraCheeseDecorator::new).with(GiftBoxDecorator::new));

        assertFalse(r.accepted());
        assertEquals("", paper.toString());                                          // nothing printed
        assertEquals(logsBefore, OrderLogger.getInstance().entries().size());        // kitchen never reached
    }

    @Test
    void unknownPizzaIsRejectedByTheServiceInsteadOfCrashing() {
        Receipt r = italian().placeOrder(new Customer("Ana", Tier.MEMBER), OrderRequest.of("sushi"));
        assertFalse(r.accepted());
        assertEquals("", paper.toString());
    }

    @Test
    void sameClientCodeWorksWithAnotherPizzeria() {
        OrderLogger.getInstance().setOutput(new PrintStream(OutputStream.nullOutputStream()));
        OrderService american = new PizzeriaOrderService(new AmericanPizzeria(), new WriterReceiptPrinterAdapter(paper));
        assertEquals(12.5, american.placeOrder(new Customer("Ana", Tier.VIP), OrderRequest.of("margherita")).total(), 0.001);
    }
}
