package electricity.billing.system;

import electricity.billing.system.db.DBConnection;
import java.sql.Connection;
import java.sql.Statement;

public final class TestDatabaseHelper {

    public static void initFreshSchema(String dbName) throws Exception {
        String url = "jdbc:h2:mem:" + dbName + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE;NON_KEYWORDS=MONTH;DB_CLOSE_DELAY=-1";
        DBConnection.configureForTesting(url, "sa", "", "org.h2.Driver");

        try (Connection con = DBConnection.getInstance().getConnection();
             Statement st = con.createStatement()) {
            st.execute("DROP ALL OBJECTS");
            st.execute("""
                CREATE TABLE customer (
                    meter_no VARCHAR(20) PRIMARY KEY,
                    name VARCHAR(100) NOT NULL,
                    address VARCHAR(200) NOT NULL,
                    city VARCHAR(60) NOT NULL,
                    state VARCHAR(60) NOT NULL,
                    email VARCHAR(100) NOT NULL,
                    phone VARCHAR(15) NOT NULL,
                    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
                )""");
            st.execute("""
                CREATE TABLE login (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    meter_no VARCHAR(20) NULL UNIQUE,
                    username VARCHAR(50) NULL UNIQUE,
                    name VARCHAR(100) NOT NULL,
                    password_hash VARCHAR(100) NULL,
                    role VARCHAR(20) NOT NULL DEFAULT 'Customer',
                    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (meter_no) REFERENCES customer(meter_no) ON DELETE CASCADE
                )""");
            st.execute("""
                CREATE TABLE meter_info (
                    meter_no VARCHAR(20) PRIMARY KEY,
                    meter_location VARCHAR(30) NOT NULL,
                    meter_type VARCHAR(30) NOT NULL,
                    phase_code VARCHAR(10) NOT NULL,
                    bill_type VARCHAR(20) NOT NULL,
                    days INT NOT NULL DEFAULT 30,
                    FOREIGN KEY (meter_no) REFERENCES customer(meter_no) ON DELETE CASCADE
                )""");
            st.execute("""
                CREATE TABLE bill (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    meter_no VARCHAR(20) NOT NULL,
                    month VARCHAR(20) NOT NULL,
                    units INT NOT NULL,
                    totalbill DECIMAL(12,2) NOT NULL,
                    status VARCHAR(20) NOT NULL DEFAULT 'Not Paid',
                    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    CONSTRAINT uq_bill_meter_month UNIQUE (meter_no, month),
                    FOREIGN KEY (meter_no) REFERENCES customer(meter_no) ON DELETE CASCADE
                )""");
            st.execute("""
                CREATE TABLE tax (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    cost_per_unit DECIMAL(10,2) NOT NULL,
                    meter_rent DECIMAL(10,2) NOT NULL,
                    service_charge DECIMAL(10,2) NOT NULL,
                    service_tax DECIMAL(10,2) NOT NULL,
                    swacch_bharat_cess DECIMAL(10,2) NOT NULL,
                    fixed_tax DECIMAL(10,2) NOT NULL
                )""");
            st.execute("""
                CREATE TABLE payment_attempt (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    transaction_ref VARCHAR(64) NOT NULL UNIQUE,
                    meter_no VARCHAR(20) NOT NULL,
                    month VARCHAR(20) NOT NULL,
                    amount DECIMAL(12,2) NOT NULL,
                    payment_method VARCHAR(30) NOT NULL,
                    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
                    verification_code VARCHAR(32) NOT NULL,
                    failure_reason VARCHAR(255) NULL,
                    attempted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    verified_at TIMESTAMP NULL DEFAULT NULL,
                    FOREIGN KEY (meter_no, month) REFERENCES bill(meter_no, month) ON DELETE CASCADE
                )""");
            st.execute("""
                INSERT INTO tax (cost_per_unit, meter_rent, service_charge, service_tax, swacch_bharat_cess, fixed_tax)
                VALUES (9.00, 47.00, 22.00, 57.00, 6.00, 18.00)""");
        }
    }
}