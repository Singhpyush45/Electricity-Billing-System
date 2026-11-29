package electricity.billing.system.dao;

import electricity.billing.system.TestDatabaseHelper;
import electricity.billing.system.db.DBConnection;
import electricity.billing.system.exception.DatabaseException;
import electricity.billing.system.exception.DuplicateBillException;
import electricity.billing.system.exception.PaymentException;
import electricity.billing.system.model.BillKey;
import electricity.billing.system.model.BillRecord;
import electricity.billing.system.model.Customer;
import electricity.billing.system.model.Meter;
import electricity.billing.system.model.PaymentAttempt;
import electricity.billing.system.model.PaymentStatus;
import electricity.billing.system.service.BillingService;
import electricity.billing.system.service.PaymentService;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Statement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DuplicatePreventionAndTransactionTest {

    @BeforeEach
    void setUp() throws Exception {
        TestDatabaseHelper.initFreshSchema("ebs_tx_test");
    }

    @Test
    void duplicateMeterMonthRejectedByServiceAndDatabaseConstraint() throws Exception {
        new CustomerDAO().addWithLoginAccount(
                new Customer("Asha", "200001", "Addr", "Noida", "UP", "a@b.com", "9876543210"));
        new MeterDAO().add(new Meter("200001", "Outside", "Smart Meter", "011", "Normal", 30));

        BillingService service = new BillingService();
        service.generateBill("200001", "March", 120);

        assertThrows(DuplicateBillException.class, () -> service.generateBill("200001", "March", 150));

        BillRecord dup = new BillRecord("200001", "March", 150, new BigDecimal("1500.00"), BillRecord.NOT_PAID);
        assertThrows(DuplicateBillException.class, () -> new BillDAO().addStrict(dup));
    }

    @Test
    void customerCreationRollsBackWhenLoginInsertFails() throws Exception {
        try (Connection con = DBConnection.getInstance().getConnection();
             Statement st = con.createStatement()) {
            st.execute("DROP TABLE login");
        }
        CustomerDAO customerDAO = new CustomerDAO();
        Customer c = new Customer("Rollback User", "300001", "123 St", "Delhi", "DL", "r@test.com", "9999999999");

        assertThrows(DatabaseException.class, () -> customerDAO.addWithLoginAccount(c));
        assertTrue(customerDAO.findById("300001").isEmpty());
    }

    @Test
    void paymentVerificationTracksAttemptsTimestampsAndOnlyMarksPaidWhenVerified() throws Exception {
        new CustomerDAO().addWithLoginAccount(
                new Customer("Ravi", "400001", "Addr", "Noida", "UP", "r@b.com", "9876543210"));
        new MeterDAO().add(new Meter("400001", "Inside", "Electric Meter", "022", "Industrial", 30));
        new BillingService().generateBill("400001", "April", 100);

        PaymentService paymentService = new PaymentService();
        BillDAO billDAO = new BillDAO();

        PaymentAttempt pending = paymentService.initiatePayment("400001", "April", "UPI");
        assertEquals(PaymentStatus.PENDING, pending.getStatus());
        assertNotNull(pending.getAttemptedAt());
        assertNull(pending.getVerifiedAt());
        assertEquals(BillRecord.NOT_PAID, billDAO.findById(new BillKey("400001", "April")).orElseThrow().getStatus());

        assertThrows(PaymentException.class, () -> paymentService.verifyPayment(pending.getTransactionRef(), "000000"));
        PaymentAttempt failed = new PaymentDAO().findByTransactionRef(pending.getTransactionRef()).orElseThrow();
        assertEquals(PaymentStatus.FAILED, failed.getStatus());
        assertNotNull(failed.getVerifiedAt());
        assertEquals(BillRecord.NOT_PAID, billDAO.findById(new BillKey("400001", "April")).orElseThrow().getStatus());

        PaymentAttempt retry = paymentService.initiatePayment("400001", "April", "Card");
        PaymentAttempt verified = paymentService.verifyPayment(retry.getTransactionRef(), retry.getVerificationCode());
        assertEquals(PaymentStatus.VERIFIED, verified.getStatus());
        assertNotNull(verified.getVerifiedAt());
        assertEquals(BillRecord.PAID, billDAO.findById(new BillKey("400001", "April")).orElseThrow().getStatus());
    }
}