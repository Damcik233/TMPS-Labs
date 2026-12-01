package pizzeria;

import org.junit.jupiter.api.Test;
import pizzeria.domain.models.OrderStatus;
import pizzeria.patterns.observer.*;
import pizzeria.patterns.state.Order;
import pizzeria.support.Fixtures.Recorder;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;
import static pizzeria.support.Fixtures.order;

class ObserverTest {

    @Test
    void allSubscribedObserversAreNotifiedAndUnsubscribedOnesAreNot() {
        Order o = order(1);
        Recorder a = new Recorder(), b = new Recorder(), c = new Recorder();
        o.events().subscribe(a);
        o.events().subscribe(b);
        o.events().subscribe(c);
        o.events().unsubscribe(b);

        o.advance();

        assertEquals(1, a.events.size());
        assertEquals(0, b.events.size());
        assertEquals(1, c.events.size());
        assertEquals(OrderStatus.RECEIVED, a.events.get(0).from());
        assertEquals(OrderStatus.PREPARING, a.events.get(0).to());
    }

    @Test
    void observersCanSubscribeAndUnsubscribeAtRuntimeBetweenEvents() {
        Order o = order(1);
        Recorder r = new Recorder();
        o.advance();                      // nobody listening
        o.events().subscribe(r);
        o.advance();
        o.events().unsubscribe(r);
        o.advance();
        assertEquals(1, r.events.size());
        assertEquals(OrderStatus.BAKING, r.events.get(0).to());
    }

    @Test
    void subscribingTwiceDoesNotNotifyTwice() {
        Order o = order(1);
        Recorder r = new Recorder();
        o.events().subscribe(r);
        o.events().subscribe(r);
        o.advance();
        assertEquals(1, r.events.size());
    }

    @Test
    void aFailingObserverDoesNotStopTheOthersOrTheTransition() {
        Order o = order(1);
        Recorder r = new Recorder();
        o.events().subscribe(e -> { throw new RuntimeException("boom"); });
        o.events().subscribe(r);
        o.advance();
        assertEquals(1, r.events.size());
        assertEquals(OrderStatus.PREPARING, o.status());
    }

    @Test
    void salesStatisticsTracksDeliveryCancellationAndUndo() {
        SalesStatistics stats = new SalesStatistics();
        Order delivered = order(1), cancelled = order(2);
        delivered.events().subscribe(stats);
        cancelled.events().subscribe(stats);

        for (int i = 0; i < 4; i++) delivered.advance();
        cancelled.cancel();
        assertEquals(1, stats.deliveredCount());
        assertEquals(1, stats.cancelledCount());
        assertEquals(10.0, stats.revenue(), 0.001);

        Order.Memento m = delivered.save();       // a snapshot taken while delivered...
        delivered.restore(order(9).save());       // ...and a restore to another order's received state
        assertEquals(0, stats.deliveredCount());  // statistics follow the reverted state
        delivered.restore(m);
        assertEquals(1, stats.deliveredCount());
    }

    @Test
    void kitchenDisplayShowsOnlyOrdersStillInProgress() {
        KitchenDisplay kitchen = new KitchenDisplay(new PrintStream(new ByteArrayOutputStream()));
        Order o = order(7);
        o.events().subscribe(kitchen);
        o.advance();
        assertEquals(OrderStatus.PREPARING, kitchen.board().get(7));
        o.cancel();
        assertTrue(kitchen.board().isEmpty());
    }
}
