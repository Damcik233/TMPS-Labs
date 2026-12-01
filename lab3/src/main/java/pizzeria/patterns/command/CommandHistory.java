package pizzeria.patterns.command;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Optional;

/** Invoker: runs commands, keeps the undo stack and a log of everything that was executed. */
public class CommandHistory {
    private final Deque<OrderCommand> undoStack = new ArrayDeque<>();
    private final List<String> log = new ArrayList<>();

    /** Executes the command. A command that throws is NOT recorded. */
    public void run(OrderCommand command) {
        command.execute();
        undoStack.push(command);
        log.add(command.description());
    }

    /** Undoes the most recent command; returns its description, or empty when there is nothing to undo. */
    public Optional<String> undo() {
        if (undoStack.isEmpty()) return Optional.empty();
        OrderCommand last = undoStack.pop();
        last.undo();
        log.add("undo: " + last.description());
        return Optional.of(last.description());
    }

    public int undoableCount() { return undoStack.size(); }

    public List<String> log() { return List.copyOf(log); }
}
