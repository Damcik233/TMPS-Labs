package pizzeria.patterns.proxy;

import pizzeria.domain.models.Customer;
import pizzeria.domain.models.OrderRequest;
import pizzeria.domain.models.Tier;

import java.util.Optional;

public class MinimumTierPolicy implements OrderPolicy {
    private final Tier minimum;

    public MinimumTierPolicy(Tier minimum) { this.minimum = minimum; }

    @Override
    public Optional<String> check(Customer customer, OrderRequest request) {
        return customer.tier().atLeast(minimum)
                ? Optional.empty()
                : Optional.of(customer.name() + " needs at least " + minimum + " tier to order online");
    }
}
