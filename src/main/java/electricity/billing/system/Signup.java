package electricity.billing.system;

import electricity.billing.system.dao.LoginDAO;
import electricity.billing.system.model.Admin;
import electricity.billing.system.ui.UiTheme;
import electricity.billing.system.util.BackgroundTask;
import electricity.billing.system.util.MessageUtil;
import electricity.billing.system.util.Validator;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class Signup extends JFrame {

    private final LoginDAO loginDAO = new LoginDAO();
    private final JComboBox<String> accountType;
    private final JLabel lblMeter;
    private final JTextField meter, username, name;
    private final JPasswordField password;
    private final JButton createBtn;

    public Signup() {
        super("Create Account — Electricity Billing System");
        UiTheme.install();
        setSize(520, 540);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UiTheme.BG);

        add(UiTheme.headerBar("Create Account", "Activate a customer meter login or register a new Admin"), BorderLayout.NORTH);

        JPanel body = new JPanel(new GridBagLayout());
        body.setBackground(UiTheme.BG);
        body.setBorder(new EmptyBorder(20, 24, 24, 24));

        JPanel card = UiTheme.cardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(440, 395));

        card.add(fieldLabel("Account Type"));
        accountType = new JComboBox<>(new String[] {"Admin", "Customer"});
        sizeField(accountType);
        card.add(accountType);
        card.add(Box.createVerticalStrut(10));

        lblMeter = fieldLabel("Meter Number (6-digit)");
        meter = new JTextField();
        UiTheme.placeholder(meter, "Enter registered 6-digit meter number");
        sizeField(meter);
        lblMeter.setVisible(false);
        meter.setVisible(false);
        card.add(lblMeter);
        card.add(meter);
        card.add(Box.createVerticalStrut(10));

        card.add(fieldLabel("Username"));
        username = new JTextField();
        UiTheme.placeholder(username, "Choose a unique username");
        sizeField(username);
        card.add(username);
        card.add(Box.createVerticalStrut(10));

        card.add(fieldLabel("Full Name"));
        name = new JTextField();
        UiTheme.placeholder(name, "Full name (auto-filled for Customers)");
        sizeField(name);
        card.add(name);
        card.add(Box.createVerticalStrut(10));

        card.add(fieldLabel("Password (min 6 characters)"));
        password = new JPasswordField();
        UiTheme.placeholder(password, "Strong password (hashed with BCrypt)");
        UiTheme.enablePasswordReveal(password);
        sizeField(password);
        card.add(password);
        card.add(Box.createVerticalStrut(18));

        JPanel actions = new JPanel(new GridLayout(1, 2, 10, 0));
        actions.setOpaque(false);
        actions.setAlignmentX(Component.LEFT_ALIGNMENT);
        actions.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        createBtn = UiTheme.primaryButton("Create Account");
        createBtn.addActionListener(e -> submitSignup());
        JButton backBtn = UiTheme.secondaryButton("Back to Sign In");
        backBtn.addActionListener(e -> {
            dispose();
            new Login();
        });
        actions.add(createBtn);
        actions.add(backBtn);
        card.add(actions);

        body.add(card);
        add(body, BorderLayout.CENTER);

        accountType.addActionListener(e -> {
            boolean isCustomer = "Customer".equals(accountType.getSelectedItem());
            lblMeter.setVisible(isCustomer);
            meter.setVisible(isCustomer);
            name.setEditable(!isCustomer);
            name.setText("");
            card.revalidate();
            card.repaint();
        });

        meter.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent fe) {
                String meterNo = meter.getText().trim();
                if (!meterNo.isEmpty() && "Customer".equals(accountType.getSelectedItem())) {
                    BackgroundTask.run(Signup.this,
                            () -> loginDAO.findNameByMeterNo(meterNo).orElse(""),
                            found -> name.setText(found));
                }
            }
        });

        getRootPane().setDefaultButton(createBtn);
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
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        c.setPreferredSize(new Dimension(390, 36));
    }

    private void submitSignup() {
        String atype = (String) accountType.getSelectedItem();
        String suser = username.getText().trim();
        String sname = name.getText().trim();
        String smeter = meter.getText().trim();
        String rawPass = new String(password.getPassword());

        createBtn.setEnabled(false);
        BackgroundTask.run(this, () -> {
            Validator.requireText("Username", suser);
            String validPass = Validator.validatePassword(rawPass);
            if ("Admin".equals(atype)) {
                Validator.requireText("Full Name", sname);
                loginDAO.createAdmin(new Admin(suser, sname), validPass);
            } else {
                Validator.requireText("Meter Number", smeter);
                loginDAO.activateCustomer(smeter, suser, validPass);
            }
            return null;
        }, ok -> {
            MessageUtil.showInfo(this, "Account created successfully! Please sign in.");
            dispose();
            new Login();
        }, () -> createBtn.setEnabled(true));
    }

    public static void main(String[] args) {
        UiTheme.install();
        SwingUtilities.invokeLater(Signup::new);
    }
}