package pizzeria.client;

import pizzeria.domain.OrderLogger;
import pizzeria.domain.OrderService;
import pizzeria.domain.PizzeriaOrderService;
import pizzeria.domain.ReceiptPrinter;
import pizzeria.domain.factory.AmericanPizzeria;
import pizzeria.domain.factory.ItalianPizzeria;
import pizzeria.domain.factory.PizzaBuilder;
import pizzeria.domain.models.*;
import pizzeria.patterns.adapter.WriterReceiptPrinterAdapter;
import pizzeria.patterns.decorator.*;
import pizzeria.patterns.proxy.*;

import java.io.OutputStreamWriter;
import java.util.Optional;

/** Client: works only with OrderService / OrderRequest / Receipt, never with the concrete patterns. */
public class Lab2Demo {

    public static void main(String[] args) {
        // JDK adaptee: a Writer. Here it writes to the console.
        ReceiptPrinter printer = new WriterReceiptPrinterAdapter(new OutputStreamWriter(System.out));

        OrderService italian = new OrderServiceProxy(
                new PizzeriaOrderService(new ItalianPizzeria(), printer),
                new MinimumTierPolicy(Tier.GUEST), new GuestExtrasLimitPolicy(1));
        OrderService american = new OrderServiceProxy(
                new PizzeriaOrderService(new AmericanPizzeria(), printer),
                new MinimumTierPolicy(Tier.MEMBER));

        Customer ana = new Customer("Ana", Tier.MEMBER);
        Customer guest = new Customer("Guest", Tier.GUEST);

        header("Lab 1 recap: Singleton and Builder");
        System.out.println("Same logger object: " + (OrderLogger.getInstance() == OrderLogger.getInstance()));
        System.out.println(new PizzaBuilder().named("My pizza").size("small").crust("thin")
                .addTopping("mushrooms").addTopping("olives").build());

        header("1) Proxy -> service -> Factory Method/Builder -> Decorators -> Adapter(Writer)");
        show(italian.placeOrder(ana, OrderRequest.of("margherita")
                .with(ExtraCheeseDecorator::new)
                .with(p -> new DippingSauceDecorator(p, "garlic"))
                .with(GiftBoxDecorator::new)));

        header("2) Same extras in a different order: same total, different description");
        show(italian.placeOrder(ana, OrderRequest.of("margherita")
                .with(GiftBoxDecorator::new)
                .with(p -> new DippingSauceDecorator(p, "garlic"))
                .with(ExtraCheeseDecorator::new)));

        header("3) Guest asks for 2 extras -> the Proxy rejects it, the kitchen is never reached");
        show(italian.placeOrder(guest, OrderRequest.of("pepperoni")
                .with(ExtraCheeseDecorator::new).with(GiftBoxDecorator::new)));

        header("4) Guest orders from the American pizzeria (members only) -> rejected");
        show(american.placeOrder(guest, OrderRequest.of("pepperoni")));

        header("5) Open for extension: new decorator + new policy + new printer, no existing class edited");
        OrderItemDecoratorFactory drink = item -> new OrderItemDecorator(item) {   // new decorator
            @Override public String description() { return wrapped.description() + " + cola"; }
            @Override public double price() { return wrapped.price() + 1.20; }
        };
        OrderPolicy noPineapple = (c, r) -> r.kind().equals("pineapple")            // new policy
                ? Optional.of("we do not make that here") : Optional.empty();
        ReceiptPrinter shout = r -> System.out.println(">>> NEW PRINTER: " + r.description().toUpperCase());  // new printer
        OrderService extended = new OrderServiceProxy(
                new PizzeriaOrderService(new AmericanPizzeria(), shout), noPineapple);
        show(extended.placeOrder(ana, OrderRequest.of("pepperoni").with(drink::wrap)));
        show(extended.placeOrder(ana, OrderRequest.of("pineapple")));

        System.out.println("\nTotal log entries: " + OrderLogger.getInstance().entries().size());
    }

    /** Tiny helper so the demo's anonymous decorator can be used as a method reference. */
    @FunctionalInterface
    private interface OrderItemDecoratorFactory {
        OrderItem wrap(OrderItem item);
    }

    private static void header(String t) { System.out.println("\n=== " + t); }

    private static void show(Receipt r) {
        System.out.printf(java.util.Locale.ROOT, "    -> accepted=%s total=$%.2f message=%s%n",
                r.accepted(), r.total(), r.message());
    }
}
