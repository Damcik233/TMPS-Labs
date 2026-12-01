package pizzeria;

import org.junit.jupiter.api.Test;
import pizzeria.domain.OrderLogger;
import pizzeria.domain.factory.*;
import pizzeria.domain.models.Pizza;

import static org.junit.jupiter.api.Assertions.*;

/** Lab 1 patterns survive the port to Java. */
class CreationalPatternsTest {

    @Test
    void singletonReturnsTheSameInstance() {
        assertSame(OrderLogger.getInstance(), OrderLogger.getInstance());
    }

    @Test
    void builderComputesPriceAndResetsAfterBuild() {
        PizzaBuilder b = new PizzaBuilder();
        Pizza custom = b.named("My").size("small").crust("thin").addTopping("mushrooms").addTopping("olives").build();
        assertEquals(8.5, custom.price(), 0.001);
        Pizza fresh = b.build();                       // defaults again: medium, classic, no toppings
        assertEquals(8.0, fresh.price(), 0.001);
    }

    @Test
    void factoryMethodGivesDifferentPizzasForTheSameOrder() {
        OrderLogger.getInstance().setOutput(new java.io.PrintStream(java.io.OutputStream.nullOutputStream()));
        assertEquals(9.5, new ItalianPizzeria().orderPizza("margherita").price(), 0.001);
        assertEquals(12.5, new AmericanPizzeria().orderPizza("margherita").price(), 0.001);
        assertThrows(IllegalArgumentException.class, () -> new ItalianPizzeria().orderPizza("sushi"));
    }
}
