package electricity.billing.system.model;

public enum PaymentStatus {
    PENDING,
    VERIFIED,
    FAILED,
    CANCELLED;

    public static PaymentStatus fromString(String value) {
        return value == null ? PENDING : PaymentStatus.valueOf(value.trim().toUpperCase());
    }
}