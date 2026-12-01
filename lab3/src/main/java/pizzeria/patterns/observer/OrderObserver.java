package pizzeria.patterns.observer;

/** Observer interface: the only thing a subject knows about its observers. */
public interface OrderObserver {
    void onOrderEvent(OrderEvent event);
}
