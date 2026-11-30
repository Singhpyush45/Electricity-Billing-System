package electricity.billing.system.web;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import electricity.billing.system.TestDatabaseHelper;
import electricity.billing.system.db.DBConnection;
import java.math.BigDecimal;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.apache.catalina.startup.Tomcat;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ServletApiIntegrationTest {

    private Tomcat tomcat;
    private String baseUrl;
    private HttpClient client;

    @BeforeEach
    void setUp() throws Exception {
        TestDatabaseHelper.initFreshSchema("ebs_servlet_api_test");
        ensureDefaultAdmin();
        tomcat = WebServerLauncher.startServer(0);
        baseUrl = "http://localhost:" + tomcat.getConnector().getLocalPort();
        client = HttpClient.newBuilder()
                .cookieHandler(new CookieManager(null, CookiePolicy.ACCEPT_ALL))
                .build();
    }

    @AfterEach
    void tearDown() throws Exception {
        if (tomcat != null) {
            tomcat.stop();
            tomcat.destroy();
        }
    }

    @Test
    void homePageServesInteractiveDashboardHtml() throws Exception {
        HttpResponse<String> resp = get("/");
        assertEquals(200, resp.statusCode());
        assertTrue(resp.body().contains("Electricity Billing System"));
        assertTrue(resp.body().contains("Monthly Revenue"));
    }

    @Test
    void unauthenticatedRequestsAndInvalidLoginAreRejectedWith401() throws Exception {
        assertEquals(401, get("/api/bills").statusCode());
        assertEquals(401, get("/api/customers").statusCode());
        assertEquals(401, get("/api/payments").statusCode());

        HttpResponse<String> badLogin = postForm("/api/auth/login", Map.of(
                "username", "admin",
                "password", "WrongPass@99",
                "role", "Admin"
        ));
        assertEquals(401, badLogin.statusCode());
    }

    @Test
    void adminLifecycleCreatesCustomerBillReceiptAndBlocksDuplicate() throws Exception {
        loginAsAdmin();

        HttpResponse<String> custResp = postForm("/api/customers", Map.of(
                "name", "Aarav Verma",
                "address", "Sector 62",
                "city", "Noida",
                "state", "UP",
                "email", "aarav@example.com",
                "phone", "9876543210",
                "billType", "Industrial",
                "meterType", "Smart Meter"
        ));
        assertEquals(201, custResp.statusCode());
        String meterNo = JsonParser.parseString(custResp.body()).getAsJsonObject().get("meterNo").getAsString();
        assertEquals(6, meterNo.length());

        HttpResponse<String> billResp = postForm("/api/bills", Map.of(
                "meterNo", meterNo,
                "month", "March",
                "units", "150"
        ));
        assertEquals(201, billResp.statusCode());
        JsonObject billJson = JsonParser.parseString(billResp.body()).getAsJsonObject();
        assertEquals("Industrial", billJson.get("billType").getAsString());
        BigDecimal total = billJson.get("total").getAsBigDecimal();
        assertTrue(total.compareTo(BigDecimal.ZERO) > 0);

        // Duplicate bill for same meter & month must return 409 Conflict
        HttpResponse<String> dupResp = postForm("/api/bills", Map.of(
                "meterNo", meterNo,
                "month", "March",
                "units", "150"
        ));
        assertEquals(409, dupResp.statusCode());

        // Receipt endpoint must return full breakdown + customer details
        HttpResponse<String> receiptResp = get("/api/bills/receipt?meterNo=" + meterNo + "&month=March");
        assertEquals(200, receiptResp.statusCode());
        JsonObject receipt = JsonParser.parseString(receiptResp.body()).getAsJsonObject();
        assertEquals("Aarav Verma", receipt.getAsJsonObject("customer").get("name").getAsString());
        assertEquals(0, total.compareTo(receipt.getAsJsonObject("bill").get("totalBill").getAsBigDecimal()));
        assertTrue(receipt.getAsJsonObject("breakdown").size() >= 2);
    }

    @Test
    void paymentVerificationRejectsWrongOtpAndMarksBillPaidOnValidOtp() throws Exception {
        loginAsAdmin();

        HttpResponse<String> custResp = postForm("/api/customers", Map.of(
                "name", "Priya Sharma",
                "address", "Knowledge Park",
                "city", "Greater Noida",
                "state", "UP",
                "email", "priya@example.com",
                "phone", "9123456780",
                "billType", "Normal"
        ));
        String meterNo = JsonParser.parseString(custResp.body()).getAsJsonObject().get("meterNo").getAsString();
        assertEquals(201, postForm("/api/bills", Map.of(
                "meterNo", meterNo, "month", "April", "units", "120"
        )).statusCode());

        // Attempt 1: Wrong OTP -> must fail and keep bill Not Paid
        HttpResponse<String> init1 = postForm("/api/payments/initiate", Map.of(
                "meterNo", meterNo, "month", "April", "paymentMethod", "UPI"
        ));
        assertEquals(201, init1.statusCode());
        String tx1 = JsonParser.parseString(init1.body()).getAsJsonObject().get("transactionRef").getAsString();

        HttpResponse<String> badVerify = postForm("/api/payments/verify", Map.of(
                "transactionRef", tx1, "verificationCode", "000000"
        ));
        assertEquals(400, badVerify.statusCode());
        assertEquals("Not Paid", findBillStatus(meterNo, "April"));

        // Attempt 2: Exact OTP -> must verify and mark bill Paid
        HttpResponse<String> init2 = postForm("/api/payments/initiate", Map.of(
                "meterNo", meterNo, "month", "April", "paymentMethod", "UPI"
        ));
        assertEquals(201, init2.statusCode());
        JsonObject attempt2 = JsonParser.parseString(init2.body()).getAsJsonObject();
        String tx2 = attempt2.get("transactionRef").getAsString();
        String otp2 = attempt2.get("verificationCode").getAsString();

        HttpResponse<String> goodVerify = postForm("/api/payments/verify", Map.of(
                "transactionRef", tx2, "verificationCode", otp2
        ));
        assertEquals(200, goodVerify.statusCode());
        assertEquals("VERIFIED", JsonParser.parseString(goodVerify.body()).getAsJsonObject().get("status").getAsString());
        assertEquals("Paid", findBillStatus(meterNo, "April"));

        // Payment audit log must record both FAILED and VERIFIED attempts
        JsonArray history = JsonParser.parseString(get("/api/payments").body()).getAsJsonArray();
        assertEquals(2, history.size());
    }

    @Test
    void logoutInvalidatesSessionAndBlocksFurtherApiAccess() throws Exception {
        loginAsAdmin();
        assertEquals(200, get("/api/bills").statusCode());

        HttpResponse<String> logoutResp = postForm("/api/auth/logout", Map.of());
        assertTrue(logoutResp.statusCode() >= 200 && logoutResp.statusCode() < 300);

        assertEquals(401, get("/api/bills").statusCode());
    }

    private void loginAsAdmin() throws Exception {
        HttpResponse<String> resp = postForm("/api/auth/login", Map.of(
                "username", "admin",
                "password", "Admin@123",
                "role", "Admin"
        ));
        assertEquals(200, resp.statusCode(), "Admin login failed: " + resp.body());
    }

    private String findBillStatus(String meterNo, String month) throws Exception {
        JsonArray bills = JsonParser.parseString(get("/api/bills?meterNo=" + meterNo).body()).getAsJsonArray();
        for (JsonElement el : bills) {
            JsonObject b = el.getAsJsonObject();
            if (month.equalsIgnoreCase(b.get("month").getAsString())) {
                return b.get("status").getAsString();
            }
        }
        fail("Bill not found for " + meterNo + " / " + month);
        return "";
    }

    private HttpResponse<String> get(String path) throws Exception {
        HttpRequest req = HttpRequest.newBuilder(URI.create(baseUrl + path)).GET().build();
        return client.send(req, HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> postForm(String path, Map<String, String> params) throws Exception {
        String encoded = params.entrySet().stream()
                .map(e -> URLEncoder.encode(e.getKey(), StandardCharsets.UTF_8)
                        + "=" + URLEncoder.encode(e.getValue(), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
        HttpRequest req = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(encoded))
                .build();
        return client.send(req, HttpResponse.BodyHandlers.ofString());
    }

    private void ensureDefaultAdmin() throws Exception {
        try (Connection c = DBConnection.getInstance().getConnection();
             PreparedStatement check = c.prepareStatement("SELECT COUNT(*) FROM login WHERE username = 'admin'");
             ResultSet rs = check.executeQuery()) {
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
        }
        String schema = Files.readString(Path.of("ebs_schema.sql"), StandardCharsets.UTF_8);
        Matcher m = Pattern.compile("(\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53})").matcher(schema);
        assertTrue(m.find(), "Expected seeded BCrypt admin hash in ebs_schema.sql");
        try (Connection c = DBConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO login (meter_no, username, name, password_hash, role) VALUES (NULL, 'admin', 'System Administrator', ?, 'Admin')")) {
            ps.setString(1, m.group(1));
            ps.executeUpdate();
        }
    }
}