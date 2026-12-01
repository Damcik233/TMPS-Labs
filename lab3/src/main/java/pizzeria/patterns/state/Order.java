package pizzeria.patterns.state;

import pizzeria.domain.models.Customer;
import pizzeria.domain.models.OrderItem;
import pizzeria.domain.models.OrderStatus;
import pizzeria.patterns.observer.OrderEvent;
import pizzeria.patterns.observer.OrderEventPublisher;
import pizzeria.patterns.observer.OrderSubject;

import java.util.function.UnaryOperator;

/**
 * One class, three roles, each kept small:
 *  - STATE context      : delegates advance()/cancel() to the current OrderState
 *  - MEMENTO originator : save() / restore() with the opaque nested Memento
 *  - OBSERVER subject   : exposes events(); the notify loop lives in OrderEventPublisher
 */
public final class Order {
    private final int id;
    private final Customer customer;
    private final OrderEventPublisher publisher = new OrderEventPublisher();
    private OrderItem item;
    private OrderState state = new ReceivedState();

    public Order(int id, Customer customer, OrderItem item) {
        this.id = id;
        this.customer = customer;
        this.item = item;
    }

    public int id() { return id; }
    public Customer customer() { return customer; }
    public OrderStatus status() { return state.status(); }
    public String description() { return item.description(); }
    public double total() { return item.price(); }
    public OrderSubject events() { return publisher; }

    // ---- State context: the order never decides, the state does ----
    public void advance() { state.advance(this); }

    public void cancel() { state.cancel(this); }

    /** Extras are wrapped around the item (Decorator, Lab 2), but only while the state allows it. */
    public void addExtra(UnaryOperator<OrderItem> extra) {
        if (!state.allowsExtras()) {
            throw new IllegalTransitionException("cannot add extras while the order is " + state.status());
        }
        item = extra.apply(item);
        announce(state.status(), state.status(), "extra added");
    }

    /** Called only by the states (package-private): transitions are never scattered in client code. */
    void setState(OrderState next, String message) {
        OrderStatus from = state.status();
        state = next;
        announce(from, next.status(), message);
    }

    // ---- Memento ----
    public Memento save() { return new Memento(state, item); }

    public void restore(Memento memento) {
        OrderStatus from = state.status();
        state = memento.state;
        item = memento.item;
        announce(from, state.status(), "reverted (undo)");
    }

    private void announce(OrderStatus from, OrderStatus to, String message) {
        publisher.publish(new OrderEvent(id, customer.name(), from, to, message, item.description(), item.price()));
    }

    /**
     * Opaque snapshot: no public getters, so the caretaker (a command) can hold it but not read or change it.
     * It stores only immutable objects (stateless states, immutable items), so later changes cannot corrupt it.
     */
    public static final class Memento {
        private final OrderState state;
        private final OrderItem item;

        private Memento(OrderState state, OrderItem item) {
            this.state = state;
            this.item = item;
        }
    }
}
