package pizzeria;

import org.junit.jupiter.api.Test;
import pizzeria.domain.models.OrderStatus;
import pizzeria.patterns.decorator.ExtraCheeseDecorator;
import pizzeria.patterns.decorator.GiftBoxDecorator;
import pizzeria.patterns.state.Order;

import static org.junit.jupiter.api.Assertions.*;
import static pizzeria.support.Fixtures.order;

class MementoTest {

    @Test
    void restoringGivesBackTheExactPreviousState() {
        Order o = order(1);
        o.addExtra(ExtraCheeseDecorator::new);
        Order.Memento snapshot = o.save();
        String descriptionBefore = o.description();

        o.advance(); o.advance();
        assertEquals(OrderStatus.BAKING, o.status());

        o.restore(snapshot);
        assertEquals(OrderStatus.RECEIVED, o.status());
        assertEquals(descriptionBefore, o.description());
        assertEquals(11.5, o.total(), 0.001);
    }

    @Test
    void laterChangesDoNotAffectTheSavedSnapshot() {
        Order o = order(1);
        Order.Memento snapshot = o.save();            // plain order, 10.00
        o.addExtra(ExtraCheeseDecorator::new);
        o.addExtra(GiftBoxDecorator::new);
        assertEquals(13.5, o.total(), 0.001);

        o.restore(snapshot);
        assertEquals(10.0, o.total(), 0.001);
        o.addExtra(GiftBoxDecorator::new);            // change again after restoring...
        o.restore(snapshot);                          // ...the same snapshot is still intact and reusable
        assertEquals(10.0, o.total(), 0.001);
        assertEquals("test pizza", o.description());
    }

    @Test
    void restoreAnnouncesTheRevertToObservers() {
        Order o = order(1);
        pizzeria.support.Fixtures.Recorder r = new pizzeria.support.Fixtures.Recorder();
        Order.Memento snapshot = o.save();
        o.advance();
        o.events().subscribe(r);
        o.restore(snapshot);
        assertEquals(1, r.events.size());
        assertEquals(OrderStatus.RECEIVED, r.events.get(0).to());
    }
}
