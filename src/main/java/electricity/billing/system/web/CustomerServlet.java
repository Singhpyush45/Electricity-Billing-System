package electricity.billing.system.web;

import com.google.gson.Gson;
import electricity.billing.system.dao.CustomerDAO;
import electricity.billing.system.dao.MeterDAO;
import electricity.billing.system.exception.EBSException;
import electricity.billing.system.model.Customer;
import electricity.billing.system.model.Meter;
import electricity.billing.system.service.MeterNumberGenerator;
import electricity.billing.system.util.Validator;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/api/customers/*")
public class CustomerServlet extends HttpServlet {

    private final CustomerDAO customerDAO = new CustomerDAO();
    private final MeterDAO meterDAO = new MeterDAO();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        HttpSession session = req.getSession(false);
        String role = (String) session.getAttribute("role");
        String meterNo = (String) session.getAttribute("meterNo");
        try {
            if ("Admin".equals(role)) {
                resp.getWriter().write(gson.toJson(customerDAO.findAll()));
            } else {
                List<Customer> self = customerDAO.findById(meterNo).map(List::of).orElse(List.of());
                resp.getWriter().write(gson.toJson(self));
            }
        } catch (EBSException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write(gson.toJson(Map.of("error", e.getMessage())));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        HttpSession session = req.getSession(false);
        if (!"Admin".equals(session.getAttribute("role"))) {
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            resp.getWriter().write(gson.toJson(Map.of("error", "Admin privileges required.")));
            return;
        }
        try {
            String name = Validator.requireText("Customer Name", req.getParameter("name"));
            String address = Validator.requireText("Address", req.getParameter("address"));
            String city = Validator.requireText("City", req.getParameter("city"));
            String state = Validator.requireText("State", req.getParameter("state"));
            String email = Validator.validateEmail(req.getParameter("email"));
            String phone = Validator.validatePhone(req.getParameter("phone"));

            String location = orDefault(req.getParameter("meterLocation"), "Outside");
            String meterType = orDefault(req.getParameter("meterType"), "Smart Meter");
            String phaseCode = orDefault(req.getParameter("phaseCode"), "011");
            String billType = orDefault(req.getParameter("billType"), "Normal");

            String meterNo = MeterNumberGenerator.generate();
            Customer customer = new Customer(name, meterNo, address, city, state, email, phone);
            customerDAO.addWithLoginAccount(customer);

            Meter meter = new Meter(meterNo, location, meterType, phaseCode, billType, Meter.DEFAULT_DAYS);
            meterDAO.add(meter);

            Map<String, Object> out = new LinkedHashMap<>();
            out.put("message", "Customer and meter registered successfully.");
            out.put("meterNo", meterNo);
            out.put("customer", customer);
            out.put("meter", meter);

            resp.setStatus(HttpServletResponse.SC_CREATED);
            resp.getWriter().write(gson.toJson(out));
        } catch (EBSException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write(gson.toJson(Map.of("error", e.getMessage())));
        }
    }

    private static String orDefault(String val, String fallback) {
        return (val == null || val.trim().isEmpty()) ? fallback : val.trim();
    }
}