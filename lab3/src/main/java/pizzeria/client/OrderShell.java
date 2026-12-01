package pizzeria.client;

import pizzeria.domain.factory.OrderDesk;
import pizzeria.domain.models.Customer;
import pizzeria.domain.models.OrderItem;
import pizzeria.domain.models.Tier;
import pizzeria.patterns.command.AddExtraCommand;
import pizzeria.patterns.command.CommandHistory;
import pizzeria.patterns.command.OrderCommand;
import pizzeria.patterns.observer.OrderObserver;
import pizzeria.patterns.state.Order;

import java.io.PrintStream;
import java.util.*;
import java.util.function.Function;
import java.util.function.UnaryOperator;

/**
 * Text interface that changes the application's behavior at runtime (input-driven).
 * It knows only abstractions: OrderCommand, OrderObserver, OrderItem decorators as functions.
 * New order commands / extras / observers are plugged in through the three maps, not by editing this class.
 */
public class OrderShell {
    private final OrderDesk desk;
    private final Map<String, OrderObserver> observerCatalog;
    private final Map<String, UnaryOperator<OrderItem>> extras;
    private final Map<String, Function<Order, OrderCommand>> orderCommands;
    private final PrintStream out;

    private final Map<Integer, Order> orders = new LinkedHashMap<>();
    private final Set<String> activeObservers = new LinkedHashSet<>();
    private final CommandHistory history = new CommandHistory();

    public OrderShell(OrderDesk desk,
                      Map<String, OrderObserver> observerCatalog,
                      Map<String, UnaryOperator<OrderItem>> extras,
                      Map<String, Function<Order, OrderCommand>> orderCommands,
                      PrintStream out) {
        this.desk = desk;
        this.observerCatalog = observerCatalog;
        this.extras = extras;
        this.orderCommands = orderCommands;
        this.out = out;
    }

    /** Runs one line. Returns false when the user wants to quit. Errors are reported, never thrown. */
    public boolean execute(String line) {
        String[] t = line.trim().split("\\s+");
        if (t[0].isEmpty()) return true;
        try {
            switch (t[0]) {
                case "quit" -> { return false; }
                case "help" -> help();
                case "order" -> createOrder(t);
                case "extra" -> addExtra(t);
                case "undo" -> undo();
                case "observe" -> observe(arg(t, 1), true);
                case "unobserve" -> observe(arg(t, 1), false);
                case "list" -> list();
                case "history" -> history.log().forEach(h -> out.println("    " + h));
                default -> runOrderCommand(t);
            }
        } catch (RuntimeException e) {
            out.println("    error: " + e.getMessage());
        }
        return true;
    }

    public void run(Scanner in) {
        out.println("Type 'help' for commands.");
        while (true) {
            out.print("> ");
            out.flush();
            if (!in.hasNextLine() || !execute(in.nextLine())) return;
        }
    }

    public void runScript(List<String> lines) {
        for (String line : lines) {
            out.println("\n> " + line);
            if (!execute(line)) return;
        }
    }

    // ---- commands ----
    private void createOrder(String[] t) {
        if (t.length < 4) throw new IllegalArgumentException("usage: order <style> <kind> <customer> [extras...]");
        List<UnaryOperator<OrderItem>> chosen = new ArrayList<>();
        for (int i = 4; i < t.length; i++) chosen.add(extra(t[i]));
        Order order = desk.open(t[1], t[2], new Customer(t[3], Tier.MEMBER), chosen);
        orders.put(order.id(), order);
        for (String name : activeObservers) order.events().subscribe(observerCatalog.get(name));
        out.printf(Locale.ROOT, "    created #%d: %s -> $%.2f%n", order.id(), order.description(), order.total());
    }

    private void addExtra(String[] t) {
        Order order = order(arg(t, 1));
        String name = arg(t, 2);
        history.run(new AddExtraCommand(order, name, extra(name)));
    }

    private void runOrderCommand(String[] t) {
        Function<Order, OrderCommand> factory = orderCommands.get(t[0]);
        if (factory == null) throw new IllegalArgumentException("unknown command '" + t[0] + "' (try 'help')");
        history.run(factory.apply(order(arg(t, 1))));
    }

    private void undo() {
        Optional<String> undone = history.undo();
        out.println(undone.map(d -> "    undone: " + d).orElse("    nothing to undo"));
    }

    private void observe(String name, boolean on) {
        OrderObserver observer = observerCatalog.get(name);
        if (observer == null) throw new IllegalArgumentException("unknown observer '" + name + "' " + observerCatalog.keySet());
        if (on) {
            activeObservers.add(name);
            orders.values().forEach(o -> o.events().subscribe(observer));
        } else {
            activeObservers.remove(name);
            orders.values().forEach(o -> o.events().unsubscribe(observer));
        }
        out.println("    observer '" + name + "' " + (on ? "subscribed" : "unsubscribed") + " (active: " + activeObservers + ")");
    }

    private void list() {
        if (orders.isEmpty()) out.println("    no orders");
        orders.values().forEach(o -> out.printf(Locale.ROOT, "    #%d %s | %s | %s | $%.2f%n",
                o.id(), o.customer().name(), o.status(), o.description(), o.total()));
    }

    private void help() {
        out.println("    order <style> <kind> <customer> [extras...] | extra <id> <extra> | undo | list | history");
        out.println("    observe <name> | unobserve <name> | quit");
        out.println("    order commands: " + orderCommands.keySet() + "   extras: " + extras.keySet()
                + "   observers: " + observerCatalog.keySet());
    }

    // ---- helpers ----
    private static String arg(String[] t, int i) {
        if (i >= t.length) throw new IllegalArgumentException("missing argument");
        return t[i];
    }

    private Order order(String id) {
        Order o = orders.get(Integer.parseInt(id));
        if (o == null) throw new IllegalArgumentException("no such order: " + id);
        return o;
    }

    private UnaryOperator<OrderItem> extra(String name) {
        UnaryOperator<OrderItem> e = extras.get(name);
        if (e == null) throw new IllegalArgumentException("unknown extra '" + name + "' " + extras.keySet());
        return e;
    }
}
