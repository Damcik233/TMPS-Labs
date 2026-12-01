package pizzeria.patterns.command;

import pizzeria.patterns.state.Order;

public class CancelOrderCommand implements OrderCommand {
    private final Order receiver;
    private Order.Memento before;

    public CancelOrderCommand(Order receiver) { this.receiver = receiver; }

    @Override
    public void execute() {
        Order.Memento snapshot = receiver.save();
        receiver.cancel();
        before = snapshot;
    }

    @Override
    public void undo() {
        if (before == null) throw new IllegalStateException("command was not executed");
        receiver.restore(before);
        before = null;
    }

    @Override public String description() { return "cancel order #" + receiver.id(); }
}
