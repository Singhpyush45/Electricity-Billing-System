package electricity.billing.system.model;

import electricity.billing.system.util.MoneyUtil;
import java.math.BigDecimal;
import java.sql.Timestamp;

public class PaymentAttempt {

    private final Long id;
    private final String transactionRef;
    private final String meterNo;
    private final String month;
    private final BigDecimal amount;
    private final String paymentMethod;
    private final PaymentStatus status;
    private final String verificationCode;
    private final String failureReason;
    private final Timestamp attemptedAt;
    private final Timestamp verifiedAt;

    public PaymentAttempt(Long id, String transactionRef, String meterNo, String month,
                          BigDecimal amount, String paymentMethod, PaymentStatus status,
                          String verificationCode, String failureReason,
                          Timestamp attemptedAt, Timestamp verifiedAt) {
        this.id = id;
        this.transactionRef = transactionRef;
        this.meterNo = meterNo;
        this.month = month;
        this.amount = MoneyUtil.scale(amount);
        this.paymentMethod = paymentMethod;
        this.status = status;
        this.verificationCode = verificationCode;
        this.failureReason = failureReason;
        this.attemptedAt = attemptedAt;
        this.verifiedAt = verifiedAt;
    }

    public Long getId()                 { return id; }
    public String getTransactionRef()   { return transactionRef; }
    public String getMeterNo()          { return meterNo; }
    public String getMonth()            { return month; }
    public BigDecimal getAmount()       { return amount; }
    public String getPaymentMethod()    { return paymentMethod; }
    public PaymentStatus getStatus()    { return status; }
    public String getVerificationCode() { return verificationCode; }
    public String getFailureReason()    { return failureReason; }
    public Timestamp getAttemptedAt()   { return attemptedAt; }
    public Timestamp getVerifiedAt()    { return verifiedAt; }

    public boolean isVerified() {
        return status == PaymentStatus.VERIFIED;
    }
}