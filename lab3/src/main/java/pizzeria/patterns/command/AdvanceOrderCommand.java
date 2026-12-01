package pizzeria.patterns.command;

import pizzeria.patterns.state.Order;

/** Concrete command. The receiver (Order + its states) holds the business rules; the command only calls it. */
public class AdvanceOrderCommand implements OrderCommand {
    private final Order receiver;
    private Order.Memento before;

    public AdvanceOrderCommand(Order receiver) { this.receiver = receiver; }

    @Override
    public void execute() {
        Order.Memento snapshot = receiver.save();
        receiver.advance();                       // may throw: then nothing is remembered
        before = snapshot;
    }

    @Override
    public void undo() {
        if (before == null) throw new IllegalStateException("command was not executed");
        receiver.restore(before);
        before = null;
    }

    @Override public String description() { return "advance order #" + receiver.id(); }
}
