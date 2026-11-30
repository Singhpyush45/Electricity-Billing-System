package electricity.billing.system;

import electricity.billing.system.dao.CustomerDAO;
import electricity.billing.system.model.Customer;
import electricity.billing.system.service.MeterNumberGenerator;
import electricity.billing.system.ui.UiTheme;
import electricity.billing.system.util.BackgroundTask;
import electricity.billing.system.util.MessageUtil;
import electricity.billing.system.util.Validator;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class NewCustomer extends JFrame {

    private final JTextField tfName, tfAddress, tfCity, tfState, tfEmail, tfPhone;
    private final JLabel mVal;
    private final JButton btnNext;
    private String meterNo = "";

    public NewCustomer() {
        super("Register New Customer");
        UiTheme.install();

        setSize(580, 590);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UiTheme.BG);

        add(UiTheme.headerBar("Register New Customer", "Step 1 of 2 — Customer profile & auto-assigned meter number"), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setBackground(UiTheme.BG);
        body.setBorder(new EmptyBorder(18, 22, 18, 22));

        // Meter Badge Banner
        JPanel meterBanner = new JPanel(new BorderLayout());
        meterBanner.setBackground(UiTheme.PRIMARY_SOFT);
        meterBanner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(147, 197, 253), 1, true),
                new EmptyBorder(10, 16, 10, 16)));
        JLabel mTitle = new JLabel("Auto-Assigned Meter Number");
        mTitle.setFont(UiTheme.FONT_BOLD);
        mTitle.setForeground(UiTheme.PRIMARY);
        mVal = new JLabel("Generating...");
        mVal.setFont(new Font("Consolas", Font.BOLD, 18));
        mVal.setForeground(UiTheme.INK);
        meterBanner.add(mTitle, BorderLayout.WEST);
        meterBanner.add(mVal, BorderLayout.EAST);
        body.add(meterBanner, BorderLayout.NORTH);

        // Form Card
        JPanel card = UiTheme.cardPanel();
        card.setLayout(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 6, 6, 6);
        gc.fill = GridBagConstraints.HORIZONTAL;

        tfName = field("e.g. Rahul Sharma");
        tfAddress = field("House / Street / Sector");
        tfCity = field("e.g. Greater Noida");
        tfState = field("e.g. Uttar Pradesh");
        tfEmail = field("name@example.com");
        tfPhone = field("10-digit mobile number");

        addRow(card, gc, 0, "Customer Name", tfName);
        addRow(card, gc, 1, "Address", tfAddress);
        addRow(card, gc, 2, "City", tfCity);
        addRow(card, gc, 3, "State", tfState);
        addRow(card, gc, 4, "Email Address", tfEmail);
        addRow(card, gc, 5, "Phone Number", tfPhone);
        body.add(card, BorderLayout.CENTER);

        // Actions
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);
        JButton btnCancel = UiTheme.secondaryButton("Cancel");
        btnCancel.addActionListener(e -> dispose());
        btnNext = UiTheme.primaryButton("Save & Configure Meter →");
        btnNext.setEnabled(false);
        btnNext.addActionListener(e -> saveCustomer());
        footer.add(btnCancel);
        footer.add(btnNext);
        body.add(footer, BorderLayout.SOUTH);

        add(body, BorderLayout.CENTER);
        getRootPane().setDefaultButton(btnNext);

        BackgroundTask.run(this, MeterNumberGenerator::generate, generated -> {
            this.meterNo = generated;
            mVal.setText(generated);
            btnNext.setEnabled(true);
        });

        setVisible(true);
    }

    private static JTextField field(String placeholder) {
        JTextField tf = new JTextField();
        tf.setPreferredSize(new Dimension(280, 34));
        UiTheme.placeholder(tf, placeholder);
        return tf;
    }

    private static void addRow(JPanel panel, GridBagConstraints gc, int row, String label, JComponent comp) {
        gc.gridy = row;
        gc.gridx = 0; gc.weightx = 0.34;
        JLabel l = new JLabel(label);
        l.setFont(UiTheme.FONT_BOLD);
        l.setForeground(UiTheme.MUTED);
        panel.add(l, gc);
        gc.gridx = 1; gc.weightx = 0.66;
        panel.add(comp, gc);
    }

    private void saveCustomer() {
        btnNext.setEnabled(false);
        BackgroundTask.run(this, () -> {
            String assignedMeter = Validator.requireText("Meter Number", meterNo);
            String name = Validator.requireText("Customer Name", tfName.getText());
            String address = Validator.requireText("Address", tfAddress.getText());
            String city = Validator.requireText("City", tfCity.getText());
            String state = Validator.requireText("State", tfState.getText());
            String email = Validator.validateEmail(tfEmail.getText());
            String phone = Validator.validatePhone(tfPhone.getText());

            Customer customer = new Customer(name, assignedMeter, address, city, state, email, phone);
            new CustomerDAO().addWithLoginAccount(customer);
            return customer;
        }, saved -> {
            MessageUtil.showInfo(this, "Customer registered! Assigned Meter No: " + saved.getMeterNo());
            dispose();
            new MeterInfo(saved.getMeterNo());
        }, () -> btnNext.setEnabled(true));
    }

    public static void main(String[] args) {
        UiTheme.install();
        SwingUtilities.invokeLater(NewCustomer::new);
    }
}