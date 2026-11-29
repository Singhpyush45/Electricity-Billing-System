package electricity.billing.system.dao;

import electricity.billing.system.db.DBConnection;
import electricity.billing.system.exception.DatabaseException;
import electricity.billing.system.model.TaxRate;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class TaxDAO {

    private static final String SELECT =
            "SELECT cost_per_unit, meter_rent, service_charge, service_tax, swacch_bharat_cess, fixed_tax FROM tax LIMIT 1";

    private final DBConnection db = DBConnection.getInstance();

    public TaxRate getTaxRate() throws DatabaseException {
        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT);
             ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) {
                throw new DatabaseException("No tax rates found. Insert one row into the tax table.");
            }
            return new TaxRate(
                    rs.getBigDecimal("cost_per_unit"),
                    rs.getBigDecimal("meter_rent"),
                    rs.getBigDecimal("service_charge"),
                    rs.getBigDecimal("service_tax"),
                    rs.getBigDecimal("swacch_bharat_cess"),
                    rs.getBigDecimal("fixed_tax"));
        } catch (SQLException e) {
            throw new DatabaseException("Could not load tax rates: " + e.getMessage(), e);
        }
    }
}