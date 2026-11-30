package electricity.billing.system;

import electricity.billing.system.dao.BillDAO;
import electricity.billing.system.dao.CustomerDAO;
import electricity.billing.system.model.BillKey;
import electricity.billing.system.model.BillRecord;
import electricity.billing.system.model.Customer;
import electricity.billing.system.model.PaymentAttempt;
import electricity.billing.system.service.PaymentService;
import electricity.billing.system.ui.UiTheme;
import electricity.billing.system.util.BackgroundTask;
import electricity.billing.system.util.MessageUtil;
import electricity.billing.system.util.MoneyUtil;
import electricity.billing.system.util.Months;
import java.awt.*;
import java.util.Optional;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class PayBill extends JFrame {

    private final BillDAO billDAO = new BillDAO();
    private final PaymentService paymentService = new PaymentService();
    private final String meter;

    private final JComboBox<String> cbMonth;
    private final JComboBox<String> cbMethod;
    private final JLabel lblName = new JLabel("Loading...");
    private final JLabel lblUnits = new JLabel("-");
    private final JLabel lblTotal = new JLabel("-");
    private final JLabel lblStatus = new JLabel("-");
    private final JButton btnPay;
    private BillRecord currentBill;

    public PayBill(String meter) {
        super("Pay Electricity Bill — Meter " + meter);
        UiTheme.install();
        this.meter = meter;

        setSize(560, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UiTheme.BG);

        add(UiTheme.headerBar("Pay Electricity Bill", "Select billing month & method to initiate OTP verification"), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setBackground(UiTheme.BG);
        body.setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel card = UiTheme.cardPanel();
        card.setLayout(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(7, 6, 7, 6);
        gc.fill = GridBagConstraints.HORIZONTAL;

        addRow(card, gc, 0, "Meter Number", boldLabel(meter, UiTheme.PRIMARY));
        addRow(card, gc, 1, "Customer Name", lblName);

        cbMonth = new JComboBox<>(Months.ALL.toArray(new String[0]));
        cbMonth.addActionListener(e -> loadBillForSelectedMonth());
        addRow(card, gc, 2, "Billing Month", cbMonth);

        cbMethod = new JComboBox<>(new String[] {"UPI", "Net Banking", "Debit / Credit Card", "Paytm"});
        addRow(card, gc, 3, "Payment Method", cbMethod);

        addRow(card, gc, 4, "Units Consumed", lblUnits);
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTotal.setForeground(UiTheme.INK);
        addRow(card, gc, 5, "Total Payable", lblTotal);

        lblStatus.setFont(UiTheme.FONT_BOLD);
        addRow(card, gc, 6, "Bill Status", lblStatus);

        body.add(card, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);
        btnPay = UiTheme.successButton("Proceed to Verify (OTP)");
        btnPay.addActionListener(e -> initiatePayment());
        JButton btnClose = UiTheme.secondaryButton("Close");
        btnClose.addActionListener(e -> dispose());
        footer.add(btnClose);
        footer.add(btnPay);
        body.add(footer, BorderLayout.SOUTH);

        add(body, BorderLayout.CENTER);

        BackgroundTask.run(this, () -> new CustomerDAO().findById(meter),
                (Optional<Customer> c) -> lblName.setText(c.map(Customer::getName).orElse("Unknown Customer")));

        loadBillForSelectedMonth();
        setVisible(true);
    }

    private static JLabel boldLabel(String text, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(UiTheme.FONT_BOLD);
        l.setForeground(color);
        return l;
    }

    private static void addRow(JPanel panel, GridBagConstraints gc, int row, String label, JComponent comp) {
        gc.gridy = row;
        gc.gridx = 0; gc.weightx = 0.38;
        JLabel l = new JLabel(label);
        l.setFont(UiTheme.FONT_BOLD);
        l.setForeground(UiTheme.MUTED);
        panel.add(l, gc);

        gc.gridx = 1; gc.weightx = 0.62;
        panel.add(comp, gc);
    }

    private void loadBillForSelectedMonth() {
        String month = (String) cbMonth.getSelectedItem();
        if (month == null) return;
        btnPay.setEnabled(false);
        BackgroundTask.run(this, () -> billDAO.findById(new BillKey(meter, month)).orElse(null), bill -> {
            currentBill = bill;
            if (currentBill == null) {
                lblUnits.setText("-");
                lblTotal.setText("-");
                lblStatus.setText("No bill generated");
                lblStatus.setForeground(UiTheme.MUTED);
                btnPay.setEnabled(false);
            } else {
                lblUnits.setText(currentBill.getUnits() + " kWh");
                lblTotal.setText(MoneyUtil.format(currentBill.getTotalBill()));
                lblStatus.setText(currentBill.getStatus());
                lblStatus.setForeground(currentBill.isPaid() ? UiTheme.OK : UiTheme.WARN);
                btnPay.setEnabled(!currentBill.isPaid());
            }
        });
    }

    private void initiatePayment() {
        if (currentBill == null || currentBill.isPaid()) {
            MessageUtil.showError(this, "No unpaid bill selected.");
            return;
        }
        String month = (String) cbMonth.getSelectedItem();
        String method = (String) cbMethod.getSelectedItem();
        btnPay.setEnabled(false);
        BackgroundTask.run(this,
                () -> paymentService.initiatePayment(meter, month, method),
                (PaymentAttempt attempt) -> {
                    dispose();
                    new Paytm(meter, attempt);
                },
                () -> btnPay.setEnabled(currentBill != null && !currentBill.isPaid()));
    }

    public static void main(String[] args) {
        UiTheme.install();
        SwingUtilities.invokeLater(() -> new PayBill(""));
    }
}