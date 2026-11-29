package electricity.billing.system.exception;

public class PaymentException extends EBSException {

    public PaymentException(String message) {
        super(message);
    }

    public PaymentException(String message, Throwable cause) {
        super(message, cause);
    }
}