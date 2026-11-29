package electricity.billing.system.dao;

import electricity.billing.system.db.DBConnection;
import electricity.billing.system.exception.DatabaseException;
import electricity.billing.system.exception.PaymentException;
import electricity.billing.system.model.BillRecord;
import electricity.billing.system.model.PaymentAttempt;
import electricity.billing.system.model.PaymentStatus;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PaymentDAO {

    private static final String INSERT =
            "INSERT INTO payment_attempt (transaction_ref, meter_no, month, amount, payment_method, status, verification_code) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String SELECT_BY_REF = "SELECT * FROM payment_attempt WHERE transaction_ref = ?";
    private static final String SELECT_BY_METER =
            "SELECT * FROM payment_attempt WHERE meter_no = ? ORDER BY attempted_at DESC";
    private static final String SELECT_ALL = "SELECT * FROM payment_attempt ORDER BY attempted_at DESC";
    private static final String MARK_ATTEMPT_VERIFIED =
            "UPDATE payment_attempt SET status = 'VERIFIED', failure_reason = NULL, verified_at = CURRENT_TIMESTAMP "
            + "WHERE transaction_ref = ? AND status = 'PENDING'";
    private static final String MARK_BILL_PAID =
            "UPDATE bill SET status = ? WHERE meter_no = ? AND month = ? AND status <> ?";
    private static final String MARK_ATTEMPT_TERMINAL =
            "UPDATE payment_attempt SET status = ?, failure_reason = ?, verified_at = CURRENT_TIMESTAMP "
            + "WHERE transaction_ref = ? AND status = 'PENDING'";

    private final DBConnection db = DBConnection.getInstance();

    public PaymentAttempt createPending(PaymentAttempt attempt) throws DatabaseException {
        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement(INSERT)) {
            ps.setString(1, attempt.getTransactionRef());
            ps.setString(2, attempt.getMeterNo());
            ps.setString(3, attempt.getMonth());
            ps.setBigDecimal(4, attempt.getAmount());
            ps.setString(5, attempt.getPaymentMethod());
            ps.setString(6, PaymentStatus.PENDING.name());
            ps.setString(7, attempt.getVerificationCode());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Could not record payment attempt: " + e.getMessage(), e);
        }
        return findByTransactionRef(attempt.getTransactionRef())
                .orElseThrow(() -> new DatabaseException("Created payment attempt could not be reloaded."));
    }

    public PaymentAttempt verifyAndMarkBillPaid(String transactionRef, String meterNo, String month)
            throws DatabaseException, PaymentException {
        Connection con = null;
        try {
            con = db.getConnection();
            con.setAutoCommit(false);

            try (PreparedStatement psAttempt = con.prepareStatement(MARK_ATTEMPT_VERIFIED);
                 PreparedStatement psBill = con.prepareStatement(MARK_BILL_PAID)) {

                psAttempt.setString(1, transactionRef);
                if (psAttempt.executeUpdate() == 0) {
                    con.rollback();
                    throw new PaymentException("Payment attempt is not PENDING: " + transactionRef);
                }

                psBill.setString(1, BillRecord.PAID);
                psBill.setString(2, meterNo);
                psBill.setString(3, month);
                psBill.setString(4, BillRecord.PAID);
                if (psBill.executeUpdate() == 0) {
                    con.rollback();
                    throw new PaymentException("Bill is already paid or missing; verification rolled back.");
                }
            }
            con.commit();
        } catch (SQLException e) {
            rollbackQuietly(con);
            throw new DatabaseException("Payment verification transaction failed: " + e.getMessage(), e);
        } finally {
            closeQuietly(con);
        }

        return findByTransactionRef(transactionRef)
                .orElseThrow(() -> new DatabaseException("Verified payment attempt not found."));
    }

    public PaymentAttempt updateTerminalStatus(String transactionRef, PaymentStatus status, String reason)
            throws DatabaseException, PaymentException {
        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement(MARK_ATTEMPT_TERMINAL)) {
            ps.setString(1, status.name());
            ps.setString(2, reason);
            ps.setString(3, transactionRef);
            if (ps.executeUpdate() == 0) {
                throw new PaymentException("Payment attempt is no longer PENDING: " + transactionRef);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not update payment status: " + e.getMessage(), e);
        }
        return findByTransactionRef(transactionRef)
                .orElseThrow(() -> new DatabaseException("Updated payment attempt not found."));
    }

    public Optional<PaymentAttempt> findByTransactionRef(String ref) throws DatabaseException {
        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BY_REF)) {
            ps.setString(1, ref);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not load payment attempt: " + e.getMessage(), e);
        }
    }

    public List<PaymentAttempt> findByMeter(String meterNo) throws DatabaseException {
        return query(SELECT_BY_METER, meterNo);
    }

    public List<PaymentAttempt> findAll() throws DatabaseException {
        return query(SELECT_ALL, null);
    }

    private List<PaymentAttempt> query(String sql, String param) throws DatabaseException {
        List<PaymentAttempt> list = new ArrayList<>();
        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (param != null) ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not load payment history: " + e.getMessage(), e);
        }
        return list;
    }

    private PaymentAttempt mapRow(ResultSet rs) throws SQLException {
        return new PaymentAttempt(
                rs.getLong("id"), rs.getString("transaction_ref"), rs.getString("meter_no"),
                rs.getString("month"), rs.getBigDecimal("amount"), rs.getString("payment_method"),
                PaymentStatus.fromString(rs.getString("status")), rs.getString("verification_code"),
                rs.getString("failure_reason"), rs.getTimestamp("attempted_at"), rs.getTimestamp("verified_at"));
    }

    private static void rollbackQuietly(Connection con) {
        if (con != null) try { con.rollback(); } catch (SQLException ignored) {}
    }

    private static void closeQuietly(Connection con) {
        if (con != null) try { con.close(); } catch (SQLException ignored) {}
    }
}