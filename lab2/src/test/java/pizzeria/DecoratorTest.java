package pizzeria;

import org.junit.jupiter.api.Test;
import pizzeria.domain.models.OrderItem;
import pizzeria.patterns.decorator.*;

import static org.junit.jupiter.api.Assertions.*;

class DecoratorTest {
    /** A plain OrderItem that is not a Pizza: decorators must work with any OrderItem. */
    private final OrderItem base = new OrderItem() {
        @Override public String description() { return "base"; }
        @Override public double price() { return 10.0; }
    };

    @Test
    void stackedInOneOrderGivesExpectedDescriptionAndPrice() {
        OrderItem item = new GiftBoxDecorator(new DippingSauceDecorator(new ExtraCheeseDecorator(base), "garlic"));
        assertEquals("base + extra cheese + garlic dip + gift box", item.description());
        assertEquals(10.0 + 1.5 + 0.75 + 2.0, item.price(), 0.001);
    }

    @Test
    void stackedInReverseOrderKeepsTheSameTotalButReordersTheDescription() {
        OrderItem item = new ExtraCheeseDecorator(new DippingSauceDecorator(new GiftBoxDecorator(base), "garlic"));
        assertEquals("base + gift box + garlic dip + extra cheese", item.description());
        assertEquals(14.25, item.price(), 0.001);
    }

    @Test
    void decoratingDoesNotChangeTheWrappedObject() {
        new ExtraCheeseDecorator(base);
        assertEquals(10.0, base.price(), 0.001);
        assertEquals("base", base.description());
    }

    @Test
    void sameDecoratorCanBeAppliedTwice() {
        OrderItem item = new ExtraCheeseDecorator(new ExtraCheeseDecorator(base));
        assertEquals(13.0, item.price(), 0.001);
    }

    @Test
    void newDecoratorCanBeAddedWithoutEditingExistingClasses() {
        OrderItem cola = new OrderItemDecorator(new ExtraCheeseDecorator(base)) {
            @Override public String description() { return wrapped.description() + " + cola"; }
            @Override public double price() { return wrapped.price() + 1.2; }
        };
        assertEquals("base + extra cheese + cola", cola.description());
        assertEquals(12.7, cola.price(), 0.001);
    }
}
