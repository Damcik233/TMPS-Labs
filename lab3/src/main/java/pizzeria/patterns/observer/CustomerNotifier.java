package pizzeria.patterns.observer;

import java.io.PrintStream;

/** Concrete observer: tells the customer what happens to the order. */
public class CustomerNotifier implements OrderObserver {
    private final PrintStream out;

    public CustomerNotifier(PrintStream out) { this.out = out; }

    @Override
    public void onOrderEvent(OrderEvent e) {
        out.printf("    [SMS -> %s] order #%d: %s (now %s)%n", e.customer(), e.orderId(), e.message(), e.to());
    }
}
