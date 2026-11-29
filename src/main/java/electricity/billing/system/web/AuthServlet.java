package electricity.billing.system.web;

import com.google.gson.Gson;
import electricity.billing.system.dao.LoginDAO;
import electricity.billing.system.exception.EBSException;
import electricity.billing.system.model.Admin;
import electricity.billing.system.model.Person;
import electricity.billing.system.util.Validator;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Map;

@WebServlet("/api/auth/*")
public class AuthServlet extends HttpServlet {

    private final LoginDAO loginDAO = new LoginDAO();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("role") == null) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getWriter().write(gson.toJson(Map.of("authenticated", false)));
            return;
        }
        resp.getWriter().write(gson.toJson(Map.of(
                "authenticated", true,
                "name", session.getAttribute("name"),
                "role", session.getAttribute("role"),
                "meterNo", session.getAttribute("meterNo"))));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        String path = req.getPathInfo() == null ? "" : req.getPathInfo();

        try {
            if ("/login".equals(path)) {
                String username = Validator.requireText("Username", req.getParameter("username"));
                String password = Validator.requireText("Password", req.getParameter("password"));
                String role = Validator.requireText("Role", req.getParameter("role"));

                Person user = loginDAO.authenticate(username, password, role);
                HttpSession session = req.getSession(true);
                session.setAttribute("name", user.getName());
                session.setAttribute("role", user.getRole());
                session.setAttribute("meterNo", user.getMeterNo());

                resp.getWriter().write(gson.toJson(Map.of(
                        "message", user.getWelcomeMessage(),
                        "role", user.getRole(),
                        "meterNo", user.getMeterNo())));
            } else if ("/signup".equals(path)) {
                String role = Validator.requireText("Role", req.getParameter("role"));
                String username = Validator.requireText("Username", req.getParameter("username"));
                String password = Validator.validatePassword(req.getParameter("password"));
                if ("Admin".equalsIgnoreCase(role)) {
                    String name = Validator.requireText("Name", req.getParameter("name"));
                    loginDAO.createAdmin(new Admin(username, name), password);
                } else {
                    String meterNo = Validator.requireText("Meter Number", req.getParameter("meterNo"));
                    loginDAO.activateCustomer(meterNo, username, password);
                }
                resp.setStatus(HttpServletResponse.SC_CREATED);
                resp.getWriter().write(gson.toJson(Map.of("message", "Account created successfully.")));
            } else if ("/logout".equals(path)) {
                HttpSession session = req.getSession(false);
                if (session != null) session.invalidate();
                resp.getWriter().write(gson.toJson(Map.of("message", "Logged out.")));
            } else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (EBSException e) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getWriter().write(gson.toJson(Map.of("error", e.getMessage())));
        }
    }
}