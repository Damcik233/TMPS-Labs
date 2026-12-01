package pizzeria.domain.models;

public record Receipt(boolean accepted, String customer, String description, double total, String message) {

    public static Receipt accepted(String customer, String description, double total) {
        return new Receipt(true, customer, description, total, "accepted");
    }

    public static Receipt rejected(String customer, String reason) {
        return new Receipt(false, customer, "", 0.0, reason);
    }
}
