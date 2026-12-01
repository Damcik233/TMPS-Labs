package pizzeria.domain.factory;

import pizzeria.domain.OrderLogger;
import pizzeria.domain.models.Pizza;

/** FACTORY METHOD (Lab 1, creator): declares createPizza(); subclasses implement it. */
public abstract class Pizzeria {

    public abstract String name();

    /** The factory method. */
    protected abstract Pizza createPizza(String kind);

    /** Creates the pizza through the factory method and logs it (Lab 3: baking is now a separate step). */
    public Pizza makePizza(String kind) {
        Pizza pizza = createPizza(kind);
        OrderLogger.getInstance().log(String.format(java.util.Locale.ROOT,
                "%s: prepared %s ($%.2f)", name(), pizza.name(), pizza.price()));   // the Singleton, shared by every pizzeria
        return pizza;
    }

    /** Lab 1/2 workflow: make the pizza and box it immediately. */
    public Pizza orderPizza(String kind) {
        Pizza pizza = makePizza(kind);
        OrderLogger.getInstance().log(name() + ": baked and boxed " + pizza.name());
        return pizza;
    }
}
