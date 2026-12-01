package pizzeria.patterns.proxy;

import pizzeria.domain.OrderService;
import pizzeria.domain.models.Customer;
import pizzeria.domain.models.OrderRequest;
import pizzeria.domain.models.Receipt;

import java.util.List;
import java.util.Optional;

/**
 * PROXY (protection proxy). Same interface as the real service; checks every policy before
 * delegating, and passes allowed requests through untouched.
 */
public class OrderServiceProxy implements OrderService {
    private final OrderService real;
    private final List<OrderPolicy> policies;

    public OrderServiceProxy(OrderService real, OrderPolicy... policies) {
        this.real = real;
        this.policies = List.of(policies);
    }

    @Override
    public Receipt placeOrder(Customer customer, OrderRequest request) {
        for (OrderPolicy policy : policies) {
            Optional<String> denial = policy.check(customer, request);
            if (denial.isPresent()) {
                return Receipt.rejected(customer.name(), "access denied: " + denial.get());
            }
        }
        return real.placeOrder(customer, request);          // unchanged pass-through
    }
}
