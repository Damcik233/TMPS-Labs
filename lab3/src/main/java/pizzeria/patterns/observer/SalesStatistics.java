package pizzeria.patterns.observer;

import pizzeria.domain.models.OrderStatus;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Concrete observer: silent, answers questions. Follows undo too, because it tracks the latest state per order. */
public class SalesStatistics implements OrderObserver {
    private final Map<Integer, Double> delivered = new HashMap<>();
    private final Set<Integer> cancelled = new HashSet<>();

    @Override
    public void onOrderEvent(OrderEvent e) {
        if (e.to() == OrderStatus.DELIVERED) delivered.put(e.orderId(), e.total());
        else delivered.remove(e.orderId());
        if (e.to() == OrderStatus.CANCELLED) cancelled.add(e.orderId());
        else cancelled.remove(e.orderId());
    }

    public int deliveredCount() { return delivered.size(); }

    public int cancelledCount() { return cancelled.size(); }

    public double revenue() { return delivered.values().stream().mapToDouble(Double::doubleValue).sum(); }

    public String summary() {
        return String.format(Locale.ROOT, "delivered=%d, cancelled=%d, revenue=$%.2f",
                deliveredCount(), cancelledCount(), revenue());
    }
}
