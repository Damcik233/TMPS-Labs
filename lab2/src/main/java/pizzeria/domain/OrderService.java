package pizzeria.domain;

import pizzeria.domain.models.Customer;
import pizzeria.domain.models.OrderRequest;
import pizzeria.domain.models.Receipt;

/** The abstraction client code depends on. Implemented by the real service and by the Proxy. */
public interface OrderService {
    Receipt placeOrder(Customer customer, OrderRequest request);
}
