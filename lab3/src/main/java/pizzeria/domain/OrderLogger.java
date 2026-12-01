package pizzeria.domain;

import java.io.PrintStream;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** SINGLETON (Lab 1, ported to Java): exactly one logger instance in the whole application. */
public final class OrderLogger {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final Object LOCK = new Object();
    private static volatile OrderLogger instance;

    private final List<String> entries = new CopyOnWriteArrayList<>();
    private volatile PrintStream out = System.out;

    private OrderLogger() { }

    public static OrderLogger getInstance() {
        if (instance == null) {                    // first check (no lock, fast path)
            synchronized (LOCK) {
                if (instance == null) {            // second check (inside the lock)
                    instance = new OrderLogger();
                }
            }
        }
        return instance;
    }

    public void log(String message) {
        String entry = "[" + LocalTime.now().format(FMT) + "] " + message;
        entries.add(entry);
        out.println(entry);
    }

    public List<String> entries() { return List.copyOf(entries); }

    /** Lets tests silence or capture the console output. */
    public void setOutput(PrintStream out) { this.out = out; }
}
