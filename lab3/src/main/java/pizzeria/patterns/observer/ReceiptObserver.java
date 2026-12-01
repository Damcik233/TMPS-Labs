package pizzeria.patterns.observer;

import pizzeria.domain.ReceiptPrinter;
import pizzeria.domain.models.OrderStatus;
import pizzeria.domain.models.Receipt;

/** Concrete observer that reuses the Lab 2 Adapter: prints a receipt when an order is delivered. */
public class ReceiptObserver implements OrderObserver {
    private final ReceiptPrinter printer;

    public ReceiptObserver(ReceiptPrinter printer) { this.printer = printer; }

    @Override
    public void onOrderEvent(OrderEvent e) {
        if (e.to() == OrderStatus.DELIVERED && e.from() != OrderStatus.DELIVERED) {
            printer.print(Receipt.accepted(e.customer(), e.description(), e.total()));
        }
    }
}
