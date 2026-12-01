package pizzeria.patterns.command;

/** Command interface: a request turned into an object that can be run, logged and undone. */
public interface OrderCommand {
    void execute();

    void undo();

    String description();
}
