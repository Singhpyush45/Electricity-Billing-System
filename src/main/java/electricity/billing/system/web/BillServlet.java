package electricity.billing.system.web;

import com.google.gson.Gson;
import electricity.billing.system.billing.Bill;
import electricity.billing.system.dao.BillDAO;
import electricity.billing.system.dao.CustomerDAO;
import electricity.billing.system.dao.MeterDAO;
import electricity.billing.system.dao.PaymentDAO;
import electricity.billing.system.exception.DuplicateBillException;
import electricity.billing.system.exception.EBSException;
import electricity.billing.system.model.BillKey;
import electricity.billing.system.model.BillRecord;
import electricity.billing.system.model.PaymentAttempt;
import electricity.billing.system.service.BillingService;
import electricity.billing.system.util.Validator;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@WebServlet("/api/bills/*")
public class BillServlet extends HttpServlet {

    private final BillDAO billDAO = new BillDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final MeterDAO meterDAO = new MeterDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final BillingService billingService = new BillingService();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        HttpSession session = req.getSession(false);
        String role = (String) session.getAttribute("role");
        String sessionMeter = (String) session.getAttribute("meterNo");
        String path = req.getPathInfo() == null ? "" : req.getPathInfo();

        try {
            if ("/receipt".equals(path)) {
                String targetMeter = "Admin".equals(role)
                        ? Validator.requireText("Meter Number", req.getParameter("meterNo"))
                        : sessionMeter;
                String month = Validator.validateMonth(req.getParameter("month"));

                Optional<BillRecord> recOpt = billDAO.findById(new BillKey(targetMeter, month));
                if (recOpt.isEmpty()) {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    resp.getWriter().write(gson.toJson(Map.of("error", "Bill not found for selected meter and month.")));
                    return;
                }
                BillRecord rec = recOpt.get();
                Bill details = billingService.rebuildBill(rec);
                PaymentAttempt verified = paymentDAO.findByMeter(targetMeter).stream()
                        .filter(p -> p.getMonth().equalsIgnoreCase(month) && p.isVerified())
                        .findFirst()
                        .orElse(null);

                Map<String, Object> receipt = new LinkedHashMap<>();
                receipt.put("bill", rec);
                receipt.put("billType", details.getBillType());
                receipt.put("breakdown", details.getBreakdown());
                receipt.put("customer", customerDAO.findById(targetMeter).orElse(null));
                receipt.put("meter", meterDAO.findById(targetMeter).orElse(null));
                receipt.put("verifiedPayment", verified);
                resp.getWriter().write(gson.toJson(receipt));
                return;
            }

            if ("Admin".equals(role)) {
                String filterMeter = req.getParameter("meterNo");
                resp.getWriter().write(gson.toJson(
                        filterMeter != null && !filterMeter.isBlank()
                                ? billDAO.findByMeter(filterMeter)
                                : billDAO.findAll()));
            } else {
                resp.getWriter().write(gson.toJson(billDAO.findByMeter(sessionMeter)));
            }
        } catch (EBSException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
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
            String meterNo = Validator.requireText("Meter Number", req.getParameter("meterNo"));
            String month = Validator.validateMonth(req.getParameter("month"));
            int units = Validator.parseUnits(req.getParameter("units"));

            Bill bill = billingService.generateBill(meterNo, month, units);
            Map<String, Object> out = new LinkedHashMap<>();
            out.put("meterNo", bill.getMeterNo());
            out.put("month", bill.getMonth());
            out.put("units", bill.getUnits());
            out.put("billType", bill.getBillType());
            out.put("breakdown", bill.getBreakdown());
            out.put("total", bill.calculateTotal());

            resp.setStatus(HttpServletResponse.SC_CREATED);
            resp.getWriter().write(gson.toJson(out));
        } catch (DuplicateBillException e) {
            resp.setStatus(HttpServletResponse.SC_CONFLICT);
            resp.getWriter().write(gson.toJson(Map.of("error", e.getMessage())));
        } catch (EBSException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write(gson.toJson(Map.of("error", e.getMessage())));
        }
    }
}