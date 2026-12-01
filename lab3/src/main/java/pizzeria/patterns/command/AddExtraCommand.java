package pizzeria.patterns.command;

import pizzeria.domain.models.OrderItem;
import pizzeria.patterns.state.Order;

import java.util.function.UnaryOperator;

/** Adds a Decorator (Lab 2) to the order's item; undo removes it by restoring the snapshot. */
public class AddExtraCommand implements OrderCommand {
    private final Order receiver;
    private final String label;
    private final UnaryOperator<OrderItem> extra;
    private Order.Memento before;

    public AddExtraCommand(Order receiver, String label, UnaryOperator<OrderItem> extra) {
        this.receiver = receiver;
        this.label = label;
        this.extra = extra;
    }

    @Override
    public void execute() {
        Order.Memento snapshot = receiver.save();
        receiver.addExtra(extra);
        before = snapshot;
    }

    @Override
    public void undo() {
        if (before == null) throw new IllegalStateException("command was not executed");
        receiver.restore(before);
        before = null;
    }

    @Override public String description() { return "add " + label + " to order #" + receiver.id(); }
}
