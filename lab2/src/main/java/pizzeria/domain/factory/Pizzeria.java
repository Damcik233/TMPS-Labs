package pizzeria.domain.factory;

import pizzeria.domain.OrderLogger;
import pizzeria.domain.models.Pizza;

/** FACTORY METHOD (Lab 1, creator): declares createPizza(); subclasses implement it. */
public abstract class Pizzeria {

    public abstract String name();

    /** The factory method. */
    protected abstract Pizza createPizza(String kind);

    /** Shared workflow; it works with whichever pizza the factory method returns. */
    public Pizza orderPizza(String kind) {
        OrderLogger log = OrderLogger.getInstance();     // the Singleton, shared by every pizzeria
        Pizza pizza = createPizza(kind);
        log.log(String.format(java.util.Locale.ROOT, "%s: prepared %s ($%.2f)", name(), pizza.name(), pizza.price()));
        log.log(name() + ": baked and boxed " + pizza.name());
        return pizza;
    }
}
