package pizzeria.support;

import pizzeria.domain.OrderService;
import pizzeria.domain.models.*;

import java.util.ArrayList;
import java.util.List;

/** Test stub of the real service: records what reaches it. */
public class RecordingOrderService implements OrderService {
    public final List<OrderRequest> received = new ArrayList<>();
    public final Receipt answer = Receipt.accepted("stub", "stub pizza", 1.0);

    @Override
    public Receipt placeOrder(Customer customer, OrderRequest request) {
        received.add(request);
        return answer;
    }
}
