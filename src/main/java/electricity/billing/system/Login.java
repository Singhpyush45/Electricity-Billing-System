package electricity.billing.system;

import electricity.billing.system.dao.LoginDAO;
import electricity.billing.system.model.Person;
import electricity.billing.system.ui.UiTheme;
import electricity.billing.system.util.BackgroundTask;
import electricity.billing.system.util.MessageUtil;
import electricity.billing.system.util.Validator;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class Login extends JFrame {

    private final JTextField username;
    private final JPasswordField password;
    private final JComboBox<String> roleBox;
    private final JButton loginBtn;

    public Login() {
        super("Sign In — Electricity Billing System");
        UiTheme.install();
        setSize(820, 470);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setLayout(new GridLayout(1, 2));

        // Left Brand Panel
        JPanel left = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, new Color(15, 23, 42), getWidth(), getHeight(), new Color(30, 58, 138)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        left.setBorder(new EmptyBorder(42, 36, 36, 36));

        JPanel brandStack = new JPanel();
        brandStack.setOpaque(false);
        brandStack.setLayout(new BoxLayout(brandStack, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("  EBS Desktop", UiTheme.icon("bolt", 28, new Color(56, 189, 248)), SwingConstants.LEFT);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        logo.setForeground(Color.WHITE);
        brandStack.add(logo);
        brandStack.add(Box.createVerticalStrut(14));

        JLabel tagline = new JLabel("<html>Manage meters, generate exact BigDecimal bills, and verify customer payments in real time.</html>");
        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tagline.setForeground(new Color(203, 213, 225));
        brandStack.add(tagline);
        brandStack.add(Box.createVerticalStrut(28));

        for (String feat : new String[] {
                "BCrypt Hashed Authentication",
                "Normal & Industrial Tariff Engine",
                "OTP-Verified Payment Audit Trail",
                "Synced with Jakarta Servlet Web Portal"
        }) {
            JLabel row = new JLabel("  " + feat, UiTheme.icon("check", 15, new Color(56, 189, 248)), SwingConstants.LEFT);
            row.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            row.setForeground(new Color(226, 232, 240));
            row.setBorder(new EmptyBorder(0, 0, 10, 0));
            brandStack.add(row);
        }
        left.add(brandStack, BorderLayout.CENTER);

        JLabel footerNote = new JLabel("Default Admin: admin / Admin@123");
        footerNote.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footerNote.setForeground(new Color(148, 163, 184));
        left.add(footerNote, BorderLayout.SOUTH);
        add(left);

        // Right Sign-In Form Panel
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(UiTheme.SURFACE);
        right.setBorder(new EmptyBorder(36, 42, 36, 42));

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(310, 350));

        JLabel heading = new JLabel("Welcome back");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        heading.setForeground(UiTheme.INK);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(heading);

        JLabel sub = new JLabel("Sign in to continue to your dashboard");
        sub.setFont(UiTheme.FONT_SUBTITLE);
        sub.setForeground(UiTheme.MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(sub);
        form.add(Box.createVerticalStrut(22));

        form.add(fieldLabel("Username"));
        username = new JTextField();
        UiTheme.placeholder(username, "Enter your username");
        sizeField(username);
        form.add(username);
        form.add(Box.createVerticalStrut(12));

        form.add(fieldLabel("Password"));
        password = new JPasswordField();
        UiTheme.placeholder(password, "Enter your password");
        UiTheme.enablePasswordReveal(password);
        sizeField(password);
        form.add(password);
        form.add(Box.createVerticalStrut(12));

        form.add(fieldLabel("Sign in as"));
        roleBox = new JComboBox<>(new String[] {"Admin", "Customer"});
        sizeField(roleBox);
        form.add(roleBox);
        form.add(Box.createVerticalStrut(22));

        loginBtn = UiTheme.primaryButton("Sign In");
        loginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        loginBtn.addActionListener(e -> doLogin());
        form.add(loginBtn);
        form.add(Box.createVerticalStrut(10));

        JPanel links = new JPanel(new GridLayout(1, 2, 10, 0));
        links.setOpaque(false);
        links.setAlignmentX(Component.LEFT_ALIGNMENT);
        links.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        JButton signupBtn = UiTheme.secondaryButton("Create Account");
        signupBtn.addActionListener(e -> {
            dispose();
            new Signup();
        });
        JButton cancelBtn = UiTheme.secondaryButton("Exit");
        cancelBtn.addActionListener(e -> System.exit(0));
        links.add(signupBtn);
        links.add(cancelBtn);
        form.add(links);

        right.add(form);
        add(right);

        getRootPane().setDefaultButton(loginBtn);
        setVisible(true);
    }

    private static JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(new Color(51, 65, 85));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setBorder(new EmptyBorder(0, 0, 4, 0));
        return l;
    }

    private static void sizeField(JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        c.setPreferredSize(new Dimension(310, 38));
    }

    private void doLogin() {
        String suser = username.getText().trim();
        String spass = new String(password.getPassword());
        String role = (String) roleBox.getSelectedItem();
        try {
            Validator.requireText("Username", suser);
            Validator.requireText("Password", spass);
        } catch (Exception ex) {
            MessageUtil.showError(this, ex);
            return;
        }

        loginBtn.setEnabled(false);
        loginBtn.setText("Signing in...");
        BackgroundTask.run(
                this,
                () -> new LoginDAO().authenticate(suser, spass, role),
                (Person user) -> {
                    dispose();
                    new Project(user.getRole(), user.getMeterNo());
                },
                () -> {
                    loginBtn.setEnabled(true);
                    loginBtn.setText("Sign In");
                });
    }

    public static void main(String[] args) {
        UiTheme.install();
        SwingUtilities.invokeLater(Login::new);
    }
}