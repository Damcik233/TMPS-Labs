package pizzeria;

import org.junit.jupiter.api.Test;
import pizzeria.client.Main;
import pizzeria.client.OrderShell;
import pizzeria.domain.OrderLogger;
import pizzeria.domain.factory.*;
import pizzeria.domain.models.*;
import pizzeria.patterns.adapter.WriterReceiptPrinterAdapter;
import pizzeria.patterns.command.*;
import pizzeria.patterns.decorator.ExtraCheeseDecorator;
import pizzeria.patterns.observer.*;
import pizzeria.patterns.state.Order;
import pizzeria.support.Fixtures.Recorder;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.io.StringWriter;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** Command -> State -> Observer -> Adapter, with objects made by Lab 1 + Lab 2 patterns. */
class Lab3IntegrationTest {

    private Order newOrder() {
        OrderLogger.getInstance().setOutput(new PrintStream(OutputStream.nullOutputStream()));
        OrderDesk desk = new OrderDesk(Map.of("italian", new ItalianPizzeria()));
        return desk.open("italian", "margherita", new Customer("Ana", Tier.MEMBER), List.of(ExtraCheeseDecorator::new));
    }

    @Test
    void commandChangesStateAndObserversAreToldAndReceiptIsPrinted() {
        Order order = newOrder();                                  // Factory Method + Builder + Decorator
        assertEquals(9.5 + 1.5, order.total(), 0.001);

        Recorder recorder = new Recorder();
        StringWriter paper = new StringWriter();
        order.events().subscribe(recorder);
        order.events().subscribe(new ReceiptObserver(new WriterReceiptPrinterAdapter(paper)));   // Adapter

        CommandHistory history = new CommandHistory();
        for (int i = 0; i < 4; i++) history.run(new AdvanceOrderCommand(order));                  // Command -> State

        assertEquals(OrderStatus.DELIVERED, order.status());
        assertEquals(4, recorder.events.size());                                                  // Observer
        assertEquals("RECEIPT | Ana | Margherita: medium, thin crust, tomato sauce, mozzarella, toppings: basil"
                + " + extra cheese | $11.00\n", paper.toString());
    }

    @Test
    void undoIsAlsoAnnouncedAndUnsubscribedObserversStaySilent() {
        Order order = newOrder();
        Recorder listening = new Recorder(), muted = new Recorder();
        order.events().subscribe(listening);
        order.events().subscribe(muted);
        CommandHistory history = new CommandHistory();

        history.run(new AdvanceOrderCommand(order));
        order.events().unsubscribe(muted);                         // behavior changes at runtime
        history.undo();

        assertEquals(2, listening.events.size());
        assertEquals(OrderStatus.RECEIVED, listening.events.get(1).to());
        assertEquals(1, muted.events.size());
    }

    @Test
    void shellDrivenSessionChangesBehaviorAtRuntime() {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes);
        OrderShell shell = Main.createShell(out);

        shell.execute("order italian margherita Ana");
        shell.execute("observe customer");
        shell.execute("advance 1");                                // customer is told
        shell.execute("unobserve customer");
        shell.execute("advance 1");                                // customer is NOT told
        shell.execute("cancel 1");                                 // forbidden: Baking
        shell.execute("undo");
        shell.execute("bogus");

        String text = bytes.toString();
        assertEquals(1, count(text, "[SMS -> Ana]"));
        assertTrue(text.contains("too late to cancel"));
        assertTrue(text.contains("undone: advance order #1"));
        assertTrue(text.contains("unknown command 'bogus'"));
    }

    @Test
    void shellKeepsRunningAfterBadInput() {
        PrintStream out = new PrintStream(new ByteArrayOutputStream());
        OrderShell shell = Main.createShell(out);
        assertTrue(shell.execute("advance 99"));
        assertTrue(shell.execute("order"));
        assertTrue(shell.execute("extra x y"));
        assertFalse(shell.execute("quit"));
    }

    private static int count(String text, String part) {
        int n = 0, i = 0;
        while ((i = text.indexOf(part, i)) >= 0) { n++; i += part.length(); }
        return n;
    }
}
