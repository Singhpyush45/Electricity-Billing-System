package electricity.billing.system.dao;

import electricity.billing.system.db.DBConnection;
import electricity.billing.system.exception.DatabaseException;
import electricity.billing.system.exception.DuplicateBillException;
import electricity.billing.system.model.BillKey;
import electricity.billing.system.model.BillRecord;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BillDAO implements GenericDAO<BillRecord, BillKey> {

    private static final String INSERT =
            "INSERT INTO bill (meter_no, month, units, totalbill, status) VALUES (?, ?, ?, ?, ?)";
    private static final String SELECT_ONE = "SELECT * FROM bill WHERE meter_no = ? AND month = ?";
    private static final String SELECT_ALL = "SELECT * FROM bill ORDER BY created_at DESC";
    private static final String SELECT_BY_METER = "SELECT * FROM bill WHERE meter_no = ? ORDER BY created_at DESC";
    private static final String COUNT_ONE = "SELECT COUNT(*) FROM bill WHERE meter_no = ? AND month = ?";
    private static final String UPDATE =
            "UPDATE bill SET units = ?, totalbill = ?, status = ? WHERE meter_no = ? AND month = ?";

    private final DBConnection db = DBConnection.getInstance();

    public void addStrict(BillRecord b) throws DatabaseException, DuplicateBillException {
        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement(INSERT)) {
            ps.setString(1, b.getMeterNo());
            ps.setString(2, b.getMonth());
            ps.setInt(3, b.getUnits());
            ps.setBigDecimal(4, b.getTotalBill());
            ps.setString(5, b.getStatus());
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DuplicateBillException(b.getMeterNo(), b.getMonth());
        } catch (SQLException e) {
            if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
                throw new DuplicateBillException(b.getMeterNo(), b.getMonth());
            }
            throw new DatabaseException("Could not save bill: " + e.getMessage(), e);
        }
    }

    @Override
    public void add(BillRecord b) throws DatabaseException {
        try {
            addStrict(b);
        } catch (DuplicateBillException e) {
            throw new DatabaseException(e.getMessage(), e);
        }
    }

    @Override
    public Optional<BillRecord> findById(BillKey key) throws DatabaseException {
        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_ONE)) {
            ps.setString(1, key.getMeterNo());
            ps.setString(2, key.getMonth());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not load bill: " + e.getMessage(), e);
        }
    }

    @Override
    public List<BillRecord> findAll() throws DatabaseException {
        return query(SELECT_ALL, null);
    }

    public List<BillRecord> findByMeter(String meterNo) throws DatabaseException {
        return query(SELECT_BY_METER, meterNo);
    }

    @Override
    public boolean update(BillRecord b) throws DatabaseException {
        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement(UPDATE)) {
            ps.setInt(1, b.getUnits());
            ps.setBigDecimal(2, b.getTotalBill());
            ps.setString(3, b.getStatus());
            ps.setString(4, b.getMeterNo());
            ps.setString(5, b.getMonth());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Could not update bill: " + e.getMessage(), e);
        }
    }

    public boolean exists(String meterNo, String month) throws DatabaseException {
        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement(COUNT_ONE)) {
            ps.setString(1, meterNo);
            ps.setString(2, month);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not check bill: " + e.getMessage(), e);
        }
    }

    private List<BillRecord> query(String sql, String param) throws DatabaseException {
        List<BillRecord> bills = new ArrayList<>();
        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (param != null) ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) bills.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not load bills: " + e.getMessage(), e);
        }
        return bills;
    }

    private BillRecord mapRow(ResultSet rs) throws SQLException {
        return new BillRecord(
                rs.getString("meter_no"),
                rs.getString("month"),
                rs.getInt("units"),
                rs.getBigDecimal("totalbill"),
                rs.getString("status"),
                rs.getTimestamp("created_at"));
    }
}