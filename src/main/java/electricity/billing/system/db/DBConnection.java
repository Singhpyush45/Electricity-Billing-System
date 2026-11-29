package electricity.billing.system.db;

import electricity.billing.system.exception.DatabaseException;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DBConnection {

    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/ebs?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DEFAULT_DRIVER = "com.mysql.cj.jdbc.Driver";

    private static DBConnection instance;

    private final String url;
    private final String user;
    private final String password;
    private final boolean configured;

    private DBConnection() {
        Properties props = loadLocalProperties();
        this.url = firstNonBlank(System.getenv("EBS_DB_URL"), System.getProperty("ebs.db.url"),
                props.getProperty("db.url"), DEFAULT_URL);
        this.user = firstNonBlank(System.getenv("EBS_DB_USER"), System.getProperty("ebs.db.user"),
                props.getProperty("db.user"), null);
        this.password = firstNonNull(System.getenv("EBS_DB_PASSWORD"), System.getProperty("ebs.db.password"),
                props.getProperty("db.password"));
        String driver = firstNonBlank(System.getenv("EBS_DB_DRIVER"), System.getProperty("ebs.db.driver"),
                props.getProperty("db.driver"), DEFAULT_DRIVER);

        this.configured = (this.user != null && this.password != null);
        loadDriver(driver);
    }

    private DBConnection(String url, String user, String password, String driver) {
        this.url = url;
        this.user = user;
        this.password = password;
        this.configured = true;
        loadDriver(driver);
    }

    public static synchronized DBConnection getInstance() {
        if (instance == null) {
            instance = new DBConnection();
        }
        return instance;
    }

    public static synchronized void configureForTesting(String url, String user, String password, String driver) {
        instance = new DBConnection(url, user, password, driver);
    }

    public static synchronized void reset() {
        instance = null;
    }

    public Connection getConnection() throws DatabaseException {
        if (!configured) {
            throw new DatabaseException(
                    "Database credentials are not configured.\n"
                    + "Set EBS_DB_USER & EBS_DB_PASSWORD or copy src/main/resources/db.properties.example to ./db.properties.");
        }
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new DatabaseException("Could not connect to database at " + url + ": " + e.getMessage(), e);
        }
    }

    private static Properties loadLocalProperties() {
        Properties props = new Properties();
        Path localFile = Path.of("db.properties");
        if (Files.isRegularFile(localFile)) {
            try (InputStream in = new FileInputStream(localFile.toFile())) {
                props.load(in);
                return props;
            } catch (IOException e) {
                System.err.println("Could not read ./db.properties: " + e.getMessage());
            }
        }
        try (InputStream in = DBConnection.class.getResourceAsStream("/db.properties")) {
            if (in != null) props.load(in);
        } catch (IOException e) {
            System.err.println("Could not read classpath db.properties: " + e.getMessage());
        }
        return props;
    }

    private static void loadDriver(String driverClass) {
        if (driverClass == null || driverClass.isBlank()) return;
        try {
            Class.forName(driverClass);
        } catch (ClassNotFoundException e) {
            System.err.println("JDBC driver not found on classpath: " + driverClass);
        }
    }

    private static String firstNonBlank(String... vals) {
        for (String v : vals) if (v != null && !v.trim().isEmpty()) return v.trim();
        return null;
    }

    private static String firstNonNull(String... vals) {
        for (String v : vals) if (v != null) return v;
        return null;
    }
}