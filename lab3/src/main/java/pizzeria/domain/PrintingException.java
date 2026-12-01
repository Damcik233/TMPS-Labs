package pizzeria.domain;

/** Domain-level error; the adapter translates the adaptee's IOException into it. */
public class PrintingException extends RuntimeException {
    public PrintingException(String message, Throwable cause) { super(message, cause); }
}
