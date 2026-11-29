package electricity.billing.system.web;

import com.google.gson.Gson;
import electricity.billing.system.exception.EBSException;
import electricity.billing.system.model.PaymentAttempt;
import electricity.billing.system.service.PaymentService;
import electricity.billing.system.util.Validator;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Map;

@WebServlet("/api/payments/*")
public class PaymentServlet extends HttpServlet {

    private final PaymentService paymentService = new PaymentService();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        HttpSession session = req.getSession(false);
        String role = (String) session.getAttribute("role");
        String meterNo = (String) session.getAttribute("meterNo");
        try {
            resp.getWriter().write(gson.toJson(
                    "Admin".equals(role)
                            ? paymentService.getAllHistory()
                            : paymentService.getHistoryForMeter(meterNo)));
        } catch (EBSException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write(gson.toJson(Map.of("error", e.getMessage())));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        String path = req.getPathInfo() == null ? "" : req.getPathInfo();
        HttpSession session = req.getSession(false);
        String role = (String) session.getAttribute("role");
        String sessionMeter = (String) session.getAttribute("meterNo");

        try {
            if ("/initiate".equals(path)) {
                String meterNo = "Admin".equals(role)
                        ? Validator.requireText("Meter Number", req.getParameter("meterNo"))
                        : sessionMeter;
                String month = Validator.validateMonth(req.getParameter("month"));
                String method = req.getParameter("paymentMethod");

                PaymentAttempt attempt = paymentService.initiatePayment(meterNo, month, method);
                resp.setStatus(HttpServletResponse.SC_CREATED);
                resp.getWriter().write(gson.toJson(attempt));
            } else if ("/verify".equals(path)) {
                String txRef = Validator.requireText("Transaction Ref", req.getParameter("transactionRef"));
                String code = Validator.requireText("Verification Code", req.getParameter("verificationCode"));
                resp.getWriter().write(gson.toJson(paymentService.verifyPayment(txRef, code)));
            } else if ("/fail".equals(path)) {
                String txRef = Validator.requireText("Transaction Ref", req.getParameter("transactionRef"));
                String reason = req.getParameter("reason");
                resp.getWriter().write(gson.toJson(paymentService.failPayment(txRef, reason)));
            } else if ("/cancel".equals(path)) {
                String txRef = Validator.requireText("Transaction Ref", req.getParameter("transactionRef"));
                resp.getWriter().write(gson.toJson(paymentService.cancelPayment(txRef)));
            } else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (EBSException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write(gson.toJson(Map.of("error", e.getMessage())));
        }
    }
}