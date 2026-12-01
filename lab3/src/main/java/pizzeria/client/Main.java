package pizzeria.client;

import pizzeria.domain.OrderLogger;
import pizzeria.domain.ReceiptPrinter;
import pizzeria.domain.factory.AmericanPizzeria;
import pizzeria.domain.factory.ItalianPizzeria;
import pizzeria.domain.factory.OrderDesk;
import pizzeria.domain.models.OrderItem;
import pizzeria.patterns.adapter.WriterReceiptPrinterAdapter;
import pizzeria.patterns.command.AdvanceOrderCommand;
import pizzeria.patterns.command.CancelOrderCommand;
import pizzeria.patterns.command.OrderCommand;
import pizzeria.patterns.decorator.DippingSauceDecorator;
import pizzeria.patterns.decorator.ExtraCheeseDecorator;
import pizzeria.patterns.decorator.GiftBoxDecorator;
import pizzeria.patterns.observer.*;
import pizzeria.patterns.state.Order;

import java.io.OutputStreamWriter;
import java.io.PrintStream;
import java.util.*;
import java.util.function.Function;
import java.util.function.UnaryOperator;

/**
 * Lab 3 entry point.  No arguments: scripted demo.   "-i": interactive console.
 * Everything pluggable (commands, extras, observers, pizzerias) is registered here, in one place.
 */
public class Main {

    public static void main(String[] args) {
        PrintStream out = System.out;
        OrderShell shell = createShell(out);
        if (args.length > 0 && args[0].equals("-i")) {
            shell.run(new Scanner(System.in));
        } else {
            shell.runScript(DEMO_SCRIPT);
            out.println("\nDone. Run with -i for the interactive console.");
        }
    }

    /** Wires the whole application. Public so the tests can run the same configuration. */
    public static OrderShell createShell(PrintStream out) {
        OrderLogger.getInstance().setOutput(out);                      // Singleton (Lab 1)

        Map<String, pizzeria.domain.factory.Pizzeria> styles = new LinkedHashMap<>();
        styles.put("italian", new ItalianPizzeria());                  // Factory Method (Lab 1)
        styles.put("american", new AmericanPizzeria());

        Map<String, UnaryOperator<OrderItem>> extras = new LinkedHashMap<>();   // Decorators (Lab 2)
        extras.put("cheese", ExtraCheeseDecorator::new);
        extras.put("dip", item -> new DippingSauceDecorator(item, "garlic"));
        extras.put("box", GiftBoxDecorator::new);

        ReceiptPrinter printer = new WriterReceiptPrinterAdapter(new OutputStreamWriter(out));   // Adapter (Lab 2)
        Map<String, OrderObserver> observers = new LinkedHashMap<>();           // Observers
        observers.put("customer", new CustomerNotifier(out));
        observers.put("kitchen", new KitchenDisplay(out));
        observers.put("stats", new SalesStatistics());
        observers.put("receipt", new ReceiptObserver(printer));

        Map<String, Function<Order, OrderCommand>> commands = new LinkedHashMap<>();   // Commands
        commands.put("advance", AdvanceOrderCommand::new);
        commands.put("cancel", CancelOrderCommand::new);

        return new OrderShell(new OrderDesk(styles), observers, extras, commands, out);
    }

    private static final List<String> DEMO_SCRIPT = List.of(
            "help",
            "observe customer",
            "observe kitchen",
            "order italian margherita Ana cheese",
            "extra 1 dip",
            "advance 1",
            "unobserve customer",
            "advance 1",
            "cancel 1",
            "observe customer",
            "observe receipt",
            "advance 1",
            "undo",
            "advance 1",
            "advance 1",
            "advance 1",
            "order american pepperoni Mihai",
            "cancel 2",
            "undo",
            "list",
            "history"
    );
}
