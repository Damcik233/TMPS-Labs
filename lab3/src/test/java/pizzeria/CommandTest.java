package pizzeria;

import org.junit.jupiter.api.Test;
import pizzeria.domain.models.OrderStatus;
import pizzeria.patterns.command.*;
import pizzeria.patterns.decorator.ExtraCheeseDecorator;
import pizzeria.patterns.state.IllegalTransitionException;
import pizzeria.patterns.state.Order;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static pizzeria.support.Fixtures.order;

class CommandTest {

    @Test
    void executingThenUndoingRestoresTheOriginalState() {
        Order o = order(1);
        OrderCommand advance = new AdvanceOrderCommand(o);
        advance.execute();
        assertEquals(OrderStatus.PREPARING, o.status());
        advance.undo();
        assertEquals(OrderStatus.RECEIVED, o.status());
    }

    @Test
    void historyUndoesInReverseOrderAcrossDifferentCommands() {
        Order o = order(1);
        CommandHistory history = new CommandHistory();
        history.run(new AddExtraCommand(o, "cheese", ExtraCheeseDecorator::new));
        history.run(new AdvanceOrderCommand(o));
        history.run(new CancelOrderCommand(o));
        assertEquals(OrderStatus.CANCELLED, o.status());

        assertEquals("cancel order #1", history.undo().get());
        assertEquals(OrderStatus.PREPARING, o.status());
        history.undo();
        assertEquals(OrderStatus.RECEIVED, o.status());
        assertEquals(11.5, o.total(), 0.001);
        history.undo();
        assertEquals(10.0, o.total(), 0.001);
        assertTrue(history.undo().isEmpty());              // nothing left: safe
    }

    @Test
    void aFailingCommandIsNotRecordedAndLeavesTheOrderUntouched() {
        Order o = order(1);
        o.advance(); o.advance();                          // Baking
        CommandHistory history = new CommandHistory();
        assertThrows(IllegalTransitionException.class, () -> history.run(new CancelOrderCommand(o)));
        assertEquals(0, history.undoableCount());
        assertEquals(OrderStatus.BAKING, o.status());
    }

    @Test
    void undoingACommandThatNeverRanIsRejected() {
        assertThrows(IllegalStateException.class, () -> new AdvanceOrderCommand(order(1)).undo());
    }

    @Test
    void aBrandNewCommandWorksWithTheHistoryWithoutEditingExistingClasses() {
        List<String> trace = new ArrayList<>();
        OrderCommand custom = new OrderCommand() {
            @Override public void execute() { trace.add("run"); }
            @Override public void undo() { trace.add("undo"); }
            @Override public String description() { return "custom"; }
        };
        CommandHistory history = new CommandHistory();
        history.run(custom);
        history.undo();
        assertEquals(List.of("run", "undo"), trace);
        assertEquals(List.of("custom", "undo: custom"), history.log());
    }
}
