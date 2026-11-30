package electricity.billing.system;

import electricity.billing.system.billing.Bill;
import electricity.billing.system.dao.CustomerDAO;
import electricity.billing.system.dao.MeterDAO;
import electricity.billing.system.model.Customer;
import electricity.billing.system.model.Meter;
import electricity.billing.system.service.BillingService;
import electricity.billing.system.ui.UiTheme;
import electricity.billing.system.util.BackgroundTask;
import electricity.billing.system.util.MessageUtil;
import electricity.billing.system.util.MoneyUtil;
import electricity.billing.system.util.Months;
import electricity.billing.system.util.Validator;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class CalculateBill extends JFrame {

    private final JComboBox<String> cbMeter = new JComboBox<>();
    private final JComboBox<String> cbMonth = new JComboBox<>(Months.ALL.toArray(new String[0]));
    private final JTextField tfUnits = new JTextField();
    private final JLabel lblName = new JLabel("-");
    private final JLabel lblAddress = new JLabel("-");
    private final JLabel lblTariff = new JLabel("-");
    private final JButton btnGenerate;

    public CalculateBill() {
        super("Calculate Electricity Bill");
        UiTheme.install();

        setSize(560, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UiTheme.BG);

        add(UiTheme.headerBar("Calculate Monthly Bill", "Exact BigDecimal tariff calculation with duplicate-bill protection"), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setBackground(UiTheme.BG);
        body.setBorder(new EmptyBorder(18, 22, 18, 22));

        JPanel card = UiTheme.cardPanel();
        card.setLayout(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(7, 6, 7, 6);
        gc.fill = GridBagConstraints.HORIZONTAL;

        cbMeter.setPreferredSize(new Dimension(270, 34));
        addRow(card, gc, 0, "Meter Number", cbMeter);

        lblName.setFont(UiTheme.FONT_BOLD);
        addRow(card, gc, 1, "Customer Name", lblName);
        addRow(card, gc, 2, "Address", lblAddress);

        lblTariff.setFont(UiTheme.FONT_BOLD);
        lblTariff.setForeground(UiTheme.PRIMARY);
        addRow(card, gc, 3, "Applied Tariff", lblTariff);

        cbMonth.setPreferredSize(new Dimension(270, 34));
        addRow(card, gc, 4, "Billing Month", cbMonth);

        tfUnits.setPreferredSize(new Dimension(270, 34));
        UiTheme.placeholder(tfUnits, "Enter units consumed (kWh)");
        addRow(card, gc, 5, "Units Consumed", tfUnits);

        body.add(card, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);
        JButton btnCancel = UiTheme.secondaryButton("Close");
        btnCancel.addActionListener(e -> dispose());
        btnGenerate = UiTheme.primaryButton("Generate Bill");
        btnGenerate.addActionListener(e -> generateBill());
        footer.add(btnCancel);
        footer.add(btnGenerate);
        body.add(footer, BorderLayout.SOUTH);

        add(body, BorderLayout.CENTER);

        BackgroundTask.run(this, () -> new CustomerDAO().getAllMeterNumbers(), (List<String> meters) -> {
            for (String m : meters) cbMeter.addItem(m);
            if (!meters.isEmpty()) {
                cbMeter.addActionListener(e -> loadMeterPreview());
                loadMeterPreview();
            } else {
                lblName.setText("No registered customers");
            }
        });

        getRootPane().setDefaultButton(btnGenerate);
        setVisible(true);
    }

    private static void addRow(JPanel panel, GridBagConstraints gc, int row, String label, JComponent comp) {
        gc.gridy = row;
        gc.gridx = 0; gc.weightx = 0.36;
        JLabel l = new JLabel(label);
        l.setFont(UiTheme.FONT_BOLD);
        l.setForeground(UiTheme.MUTED);
        panel.add(l, gc);
        gc.gridx = 1; gc.weightx = 0.64;
        panel.add(comp, gc);
    }

    private void loadMeterPreview() {
        Object sel = cbMeter.getSelectedItem();
        if (sel == null) return;
        String meterNo = sel.toString();
        BackgroundTask.run(this, () -> {
            Optional<Customer> c = new CustomerDAO().findById(meterNo);
            Optional<Meter> m = new MeterDAO().findById(meterNo);
            return new Preview(c.orElse(null), m.orElse(null));
        }, p -> {
            lblName.setText(p.customer == null ? "-" : p.customer.getName());
            lblAddress.setText(p.customer == null ? "-" : p.customer.getAddress() + ", " + p.customer.getCity());
            lblTariff.setText(p.meter == null ? "Normal" : p.meter.getBillType() + " (" + p.meter.getType() + ")");
        });
    }

    private void generateBill() {
        Object sel = cbMeter.getSelectedItem();
        if (sel == null) {
            MessageUtil.showError(this, "No customer meter selected.");
            return;
        }
        String meterNo = sel.toString();
        String month = (String) cbMonth.getSelectedItem();
        String rawUnits = tfUnits.getText();

        btnGenerate.setEnabled(false);
        BackgroundTask.run(this, () -> {
            int units = Validator.parseUnits(rawUnits);
            return new BillingService().generateBill(meterNo, month, units);
        }, (Bill bill) -> {
            StringBuilder sb = new StringBuilder();
            sb.append("Bill Generated Successfully!\n\n");
            sb.append("Meter: ").append(bill.getMeterNo()).append("  |  Month: ").append(bill.getMonth()).append("\n");
            sb.append("Tariff: ").append(bill.getBillType()).append("  |  Units: ").append(bill.getUnits()).append(" kWh\n");
            sb.append("------------------------------------\n");
            for (Map.Entry<String, BigDecimal> entry : bill.getBreakdown().entrySet()) {
                sb.append(String.format("%-22s : %s%n", entry.getKey(), MoneyUtil.format(entry.getValue())));
            }
            sb.append("------------------------------------\n");
            sb.append("TOTAL PAYABLE: ").append(MoneyUtil.format(bill.calculateTotal()));
            MessageUtil.showInfo(this, sb.toString());
            tfUnits.setText("");
        }, () -> btnGenerate.setEnabled(true));
    }

    private record Preview(Customer customer, Meter meter) {}

    public static void main(String[] args) {
        UiTheme.install();
        SwingUtilities.invokeLater(CalculateBill::new);
    }
}