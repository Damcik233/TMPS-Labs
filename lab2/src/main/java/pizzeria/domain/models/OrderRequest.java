package pizzeria.domain.models;

import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;

/**
 * What a customer asks for: a pizza kind plus extras. Each extra is a function that wraps an
 * OrderItem (normally a Decorator), so new extras need no change here.
 */
public record OrderRequest(String kind, List<UnaryOperator<OrderItem>> extras) {

    public OrderRequest {
        extras = List.copyOf(extras);
    }

    public static OrderRequest of(String kind) {
        return new OrderRequest(kind, List.of());
    }

    /** Extras are applied in the order added: the first one is closest to the pizza. */
    public OrderRequest with(UnaryOperator<OrderItem> extra) {
        List<UnaryOperator<OrderItem>> copy = new ArrayList<>(extras);
        copy.add(extra);
        return new OrderRequest(kind, copy);
    }
}
