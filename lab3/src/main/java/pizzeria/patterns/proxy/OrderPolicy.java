package pizzeria.patterns.proxy;

import pizzeria.domain.models.Customer;
import pizzeria.domain.models.OrderRequest;

import java.util.Optional;

/** One access rule. Returns the reason for denial, or empty when the order is allowed. */
@FunctionalInterface
public interface OrderPolicy {
    Optional<String> check(Customer customer, OrderRequest request);
}
