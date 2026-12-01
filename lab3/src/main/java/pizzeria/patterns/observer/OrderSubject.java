package pizzeria.patterns.observer;

/** Subject interface: observers can subscribe and unsubscribe at runtime. */
public interface OrderSubject {
    void subscribe(OrderObserver observer);

    void unsubscribe(OrderObserver observer);
}
