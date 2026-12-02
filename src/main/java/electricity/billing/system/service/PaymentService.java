// Two-Step OTP Payment Verification & Audit Trail - Implemented by Aman Ishwar (25SCSE1010411)
package electricity.billing.system.service;

import electricity.billing.system.dao.BillDAO;
import electricity.billing.system.dao.PaymentDAO;
import electricity.billing.system.exception.DatabaseException;
import electricity.billing.system.exception.PaymentException;
import electricity.billing.system.model.BillKey;
import electricity.billing.system.model.BillRecord;
import electricity.billing.system.model.PaymentAttempt;
import electricity.billing.system.model.PaymentStatus;
import java.security.SecureRandom;
import java.util.List;
import java.util.UUID;

public class PaymentService {

    private static final SecureRandom RANDOM = new SecureRandom();
    private final BillDAO billDAO = new BillDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();

    public PaymentAttempt initiatePayment(String meterNo, String month, String paymentMethod)
            throws DatabaseException, PaymentException {
        BillRecord bill = billDAO.findById(new BillKey(meterNo, month))
                .orElseThrow(() -> new PaymentException("No bill found for meter " + meterNo + " in " + month + "."));
        if (bill.isPaid()) {
            throw new PaymentException("Bill for " + month + " is already paid.");
        }
        String txRef = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String code = String.format("%06d", RANDOM.nextInt(1_000_000));
        String method = (paymentMethod == null || paymentMethod.isBlank()) ? "UPI / Paytm" : paymentMethod.trim();

        PaymentAttempt draft = new PaymentAttempt(
                null, txRef, meterNo, month, bill.getTotalBill(),
                method, PaymentStatus.PENDING, code, null, null, null);
        return paymentDAO.createPending(draft);
    }

    public PaymentAttempt verifyPayment(String transactionRef, String submittedCode)
            throws DatabaseException, PaymentException {
        PaymentAttempt attempt = paymentDAO.findByTransactionRef(transactionRef)
                .orElseThrow(() -> new PaymentException("Unknown transaction reference: " + transactionRef));
        if (attempt.getStatus() != PaymentStatus.PENDING) {
            throw new PaymentException("Transaction " + transactionRef + " is already " + attempt.getStatus() + ".");
        }
        if (submittedCode == null || !attempt.getVerificationCode().equals(submittedCode.trim())) {
            paymentDAO.updateTerminalStatus(transactionRef, PaymentStatus.FAILED, "Invalid verification code");
            throw new PaymentException("Payment verification failed: invalid code. Bill remains unpaid.");
        }
        return paymentDAO.verifyAndMarkBillPaid(transactionRef, attempt.getMeterNo(), attempt.getMonth());
    }

    public PaymentAttempt failPayment(String transactionRef, String reason)
            throws DatabaseException, PaymentException {
        String msg = (reason == null || reason.isBlank()) ? "Gateway declined transaction" : reason.trim();
        return paymentDAO.updateTerminalStatus(transactionRef, PaymentStatus.FAILED, msg);
    }

    public PaymentAttempt cancelPayment(String transactionRef)
            throws DatabaseException, PaymentException {
        return paymentDAO.updateTerminalStatus(transactionRef, PaymentStatus.CANCELLED, "Cancelled by user");
    }

    public List<PaymentAttempt> getHistoryForMeter(String meterNo) throws DatabaseException {
        return paymentDAO.findByMeter(meterNo);
    }

    public List<PaymentAttempt> getAllHistory() throws DatabaseException {
        return paymentDAO.findAll();
    }
}
