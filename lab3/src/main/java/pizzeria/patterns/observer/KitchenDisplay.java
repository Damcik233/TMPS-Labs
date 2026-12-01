package pizzeria.patterns.observer;

import pizzeria.domain.models.OrderStatus;

import java.io.PrintStream;
import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

/** Concrete observer: a board with the orders the kitchen still has to work on. */
public class KitchenDisplay implements OrderObserver {
    private final Map<Integer, OrderStatus> board = new TreeMap<>();
    private final PrintStream out;

    public KitchenDisplay(PrintStream out) { this.out = out; }

    @Override
    public void onOrderEvent(OrderEvent e) {
        if (e.to().isFinal()) board.remove(e.orderId());
        else board.put(e.orderId(), e.to());
        out.println("    [KITCHEN] board: " + board);
    }

    public Map<Integer, OrderStatus> board() { return Collections.unmodifiableMap(board); }
}
