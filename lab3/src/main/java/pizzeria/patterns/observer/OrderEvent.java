package pizzeria.patterns.observer;

import pizzeria.domain.models.OrderStatus;

/** Immutable notification sent to observers (a snapshot, so observers never touch the order). */
public record OrderEvent(int orderId, String customer, OrderStatus from, OrderStatus to,
                         String message, String description, double total) { }
