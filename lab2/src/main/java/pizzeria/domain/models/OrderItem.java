package pizzeria.domain.models;

/** Common abstraction for anything that can be on a bill: a pizza or a pizza with extras. */
public interface OrderItem {
    String description();

    double price();
}
