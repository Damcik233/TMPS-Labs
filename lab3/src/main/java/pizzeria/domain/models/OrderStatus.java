package pizzeria.domain.models;

/** Plain label of where an order is. Behavior lives in the State classes, never in a switch on this enum. */
public enum OrderStatus {
    RECEIVED("Received"), PREPARING("Preparing"), BAKING("Baking"),
    READY("Ready"), DELIVERED("Delivered"), CANCELLED("Cancelled");

    private final String label;

    OrderStatus(String label) { this.label = label; }

    public boolean isFinal() { return this == DELIVERED || this == CANCELLED; }

    @Override public String toString() { return label; }
}
