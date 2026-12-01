package pizzeria.domain;

import pizzeria.domain.factory.Pizzeria;
import pizzeria.domain.models.*;

import java.util.function.UnaryOperator;

/**
 * Real subject of the Proxy. Uses Lab 1 patterns to create the pizza (Factory Method + Builder +
 * Singleton), applies the requested extras (Decorators) and prints through a ReceiptPrinter (Adapter).
 * It depends only on the abstractions Pizzeria, OrderItem and ReceiptPrinter.
 */
public class PizzeriaOrderService implements OrderService {
    private final Pizzeria pizzeria;
    private final ReceiptPrinter printer;

    public PizzeriaOrderService(Pizzeria pizzeria, ReceiptPrinter printer) {
        this.pizzeria = pizzeria;
        this.printer = printer;
    }

    @Override
    public Receipt placeOrder(Customer customer, OrderRequest request) {
        Pizza pizza;
        try {
            pizza = pizzeria.orderPizza(request.kind());            // Factory Method (+ Builder)
        } catch (IllegalArgumentException e) {
            return Receipt.rejected(customer.name(), e.getMessage());
        }
        OrderItem item = pizza;
        for (UnaryOperator<OrderItem> extra : request.extras()) {
            item = extra.apply(item);                               // Decorators
        }
        Receipt receipt = Receipt.accepted(customer.name(), item.description(), item.price());
        printer.print(receipt);                                     // Adapter
        return receipt;
    }
}
