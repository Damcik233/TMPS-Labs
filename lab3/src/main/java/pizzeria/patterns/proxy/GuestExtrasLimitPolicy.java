package pizzeria.patterns.proxy;

import pizzeria.domain.models.Customer;
import pizzeria.domain.models.OrderRequest;
import pizzeria.domain.models.Tier;

import java.util.Optional;

/** Guests may add only a limited number of extras. */
public class GuestExtrasLimitPolicy implements OrderPolicy {
    private final int maxExtras;

    public GuestExtrasLimitPolicy(int maxExtras) { this.maxExtras = maxExtras; }

    @Override
    public Optional<String> check(Customer customer, OrderRequest request) {
        boolean tooMany = customer.tier() == Tier.GUEST && request.extras().size() > maxExtras;
        return tooMany
                ? Optional.of("guests can add at most " + maxExtras + " extra(s)")
                : Optional.empty();
    }
}
