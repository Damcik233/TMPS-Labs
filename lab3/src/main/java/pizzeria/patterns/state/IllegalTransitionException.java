package pizzeria.patterns.state;

public class IllegalTransitionException extends IllegalStateException {
    public IllegalTransitionException(String message) { super(message); }
}
