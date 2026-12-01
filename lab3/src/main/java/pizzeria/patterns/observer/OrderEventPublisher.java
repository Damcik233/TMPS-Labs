package pizzeria.patterns.observer;

import java.util.concurrent.CopyOnWriteArrayList;

/** Concrete subject: keeps the subscriber list and runs the notify loop. */
public class OrderEventPublisher implements OrderSubject {
    private final CopyOnWriteArrayList<OrderObserver> observers = new CopyOnWriteArrayList<>();

    @Override
    public void subscribe(OrderObserver observer) {
        observers.addIfAbsent(observer);                  // subscribing twice does not notify twice
    }

    @Override
    public void unsubscribe(OrderObserver observer) {
        observers.remove(observer);
    }

    public int observerCount() { return observers.size(); }

    public void publish(OrderEvent event) {
        for (OrderObserver observer : observers) {        // iterates a snapshot: safe if someone unsubscribes meanwhile
            try {
                observer.onOrderEvent(event);
            } catch (RuntimeException e) {                // one broken observer must not block the others
                System.err.println("observer failed: " + e);
            }
        }
    }
}
