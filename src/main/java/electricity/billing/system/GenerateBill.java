package electricity.billing.system;

import electricity.billing.system.billing.Bill;
import electricity.billing.system.dao.BillDAO;
import electricity.billing.system.dao.CustomerDAO;
import electricity.billing.system.dao.MeterDAO;
import electricity.billing.system.dao.PaymentDAO;
import electricity.billing.system.exception.DatabaseException;
import electricity.billing.system.model.BillKey;
import electricity.billing.system.model.BillRecord;
import electricity.billing.system.model.Customer;
import electricity.billing.system.model.Meter;
import electricity.billing.system.model.PaymentAttempt;
import electricity.billing.system.service.BillingService;
import electricity.billing.system.ui.UiTheme;
import electricity.billing.system.util.BackgroundTask;
import electricity.billing.system.util.MessageUtil;
import electricity.billing.system.util.MoneyUtil;
import electricity.billing.system.util.Months;
import java.awt.*;
import java.awt.print.PrinterException;
import java.math.BigDecimal;
import java.time.Year;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class GenerateBill extends JFrame {

    private final boolean adminMode;
    private final String fixedMeter;
    private JComboBox<String> cbMeter;
    private final JComboBox<String> cbMonth;
    private final JTextArea area;
    private final JButton btnLoad;

    public GenerateBill(String meter) {
        super("Electricity Bill Receipt");
        UiTheme.install();
        this.fixedMeter = meter == null ? "" : meter.trim();
        this.adminMode = this.fixedMeter.isEmpty();

        setSize(660, 760);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UiTheme.BG);

        // Top Bar
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(UiTheme.SIDEBAR);
        top.setBorder(new EmptyBorder(12, 18, 12, 18));

        JLabel title = new JLabel("Itemized Bill Receipt");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        top.add(title, BorderLayout.WEST);

        JPanel pickers = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pickers.setOpaque(false);

        JLabel lblMeter = new JLabel("Meter:");
        lblMeter.setForeground(new Color(203, 213, 225));
        pickers.add(lblMeter);

        if (adminMode) {
            cbMeter = new JComboBox<>();
            cbMeter.setPreferredSize(new Dimension(115, 30));
            pickers.add(cbMeter);
        } else {
            JLabel badge = new JLabel(fixedMeter);
            badge.setForeground(new Color(56, 189, 248));
            badge.setFont(new Font("Consolas", Font.BOLD, 14));
            pickers.add(badge);
        }

        JLabel lblMonth = new JLabel("Month:");
        lblMonth.setForeground(new Color(203, 213, 225));
        pickers.add(lblMonth);

        cbMonth = new JComboBox<>(Months.ALL.toArray(new String[0]));
        cbMonth.setPreferredSize(new Dimension(125, 30));
        pickers.add(cbMonth);

        btnLoad = UiTheme.primaryButton("Load");
        btnLoad.addActionListener(e -> loadSelectedBill());
        pickers.add(btnLoad);

        top.add(pickers, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        // Receipt Paper Area
        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setBackground(UiTheme.BG);
        body.setBorder(new EmptyBorder(16, 18, 16, 18));

        area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font("Consolas", Font.PLAIN, 13));
        area.setBackground(Color.WHITE);
        area.setForeground(UiTheme.INK);
        area.setMargin(new Insets(18, 22, 18, 22));
        area.setText("\n  Select a meter and month, then click 'Load' to view or print the itemized receipt.");

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createLineBorder(UiTheme.LINE));
        body.add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);
        JButton btnPrint = UiTheme.successButton("Print / Save PDF");
        btnPrint.setIcon(UiTheme.icon("print", 15, Color.WHITE));
        btnPrint.addActionListener(e -> printReceipt());
        JButton btnClose = UiTheme.secondaryButton("Close");
        btnClose.addActionListener(e -> dispose());
        footer.add(btnPrint);
        footer.add(btnClose);
        body.add(footer, BorderLayout.SOUTH);

        add(body, BorderLayout.CENTER);
        cbMonth.addActionListener(e -> loadSelectedBill());

        if (adminMode) {
            BackgroundTask.run(this, () -> new CustomerDAO().getAllMeterNumbers(), (List<String> meters) -> {
                for (String m : meters) cbMeter.addItem(m);
                if (!meters.isEmpty()) {
                    cbMeter.addActionListener(e -> loadSelectedBill());
                    loadSelectedBill();
                } else {
                    area.setText("\n  No customers found in the database yet.");
                }
            });
        } else {
            loadSelectedBill();
        }

        setVisible(true);
    }

    private String getSelectedMeter() {
        if (!adminMode) return fixedMeter;
        Object sel = cbMeter.getSelectedItem();
        return sel == null ? "" : sel.toString();
    }

    private void loadSelectedBill() {
        String meterNo = getSelectedMeter();
        String month = (String) cbMonth.getSelectedItem();
        if (meterNo.isEmpty() || month == null) return;

        area.setText("\n  Loading bill receipt for Meter " + meterNo + " (" + month + ")...");
        btnLoad.setEnabled(false);
        BackgroundTask.run(this, () -> buildBillText(meterNo, month), text -> {
            area.setText(text);
            area.setCaretPosition(0);
        }, () -> btnLoad.setEnabled(true));
    }

    private void printReceipt() {
        if (area.getText().trim().isEmpty()) {
            MessageUtil.showError(this, "No bill loaded to print.");
            return;
        }
        try {
            if (area.print()) {
                MessageUtil.showInfo(this, "Bill receipt sent to printer successfully.");
            }
        } catch (PrinterException e) {
            MessageUtil.showError(this, "Could not print receipt: " + e.getMessage());
        }
    }

    private String buildBillText(String meterNo, String month) throws DatabaseException {
        String line = "========================================================";
        String dash = "--------------------------------------------------------";
        StringBuilder sb = new StringBuilder();

        sb.append(line).append("\n");
        sb.append("              ELECTRICITY BILLING SYSTEM\n");
        sb.append("          OFFICIAL ITEMIZED ELECTRICITY BILL\n");
        sb.append(String.format("            Billing Period: %s, %s%n", month, Year.now()));
        sb.append(line).append("\n\n");

        Optional<BillRecord> recordOpt = new BillDAO().findById(new BillKey(meterNo, month));
        if (recordOpt.isEmpty()) {
            sb.append("  No bill has been generated for Meter ").append(meterNo)
              .append(" in ").append(month).append(" yet.\n\n");
            List<BillRecord> allForMeter = new BillDAO().findByMeter(meterNo);
            if (!allForMeter.isEmpty()) {
                sb.append("  Available billed months for this meter:\n");
                for (BillRecord r : allForMeter) {
                    sb.append(String.format("    - %-12s | %4d units | %-12s | %s%n",
                            r.getMonth(), r.getUnits(), MoneyUtil.format(r.getTotalBill()), r.getStatus()));
                }
            }
            return sb.toString();
        }

        Optional<Customer> customerOpt = new CustomerDAO().findById(meterNo);
        if (customerOpt.isPresent()) {
            Customer c = customerOpt.get();
            sb.append("CUSTOMER DETAILS\n").append(dash).append("\n");
            sb.append(String.format("  %-18s : %s%n", "Customer Name", c.getName()));
            sb.append(String.format("  %-18s : %s%n", "Meter Number", c.getMeterNo()));
            sb.append(String.format("  %-18s : %s%n", "Address", c.getAddress()));
            sb.append(String.format("  %-18s : %s, %s%n", "City / State", c.getCity(), c.getState()));
            sb.append(String.format("  %-18s : %s%n", "Email", c.getEmail()));
            sb.append(String.format("  %-18s : %s%n", "Phone", c.getPhone()));
            sb.append("\n");
        }

        Optional<Meter> meterOpt = new MeterDAO().findById(meterNo);
        if (meterOpt.isPresent()) {
            Meter m = meterOpt.get();
            sb.append("METER & TARIFF DETAILS\n").append(dash).append("\n");
            sb.append(String.format("  %-18s : %s%n", "Meter Location", m.getLocation()));
            sb.append(String.format("  %-18s : %s%n", "Meter Type", m.getType()));
            sb.append(String.format("  %-18s : %s%n", "Phase Code", m.getPhaseCode()));
            sb.append(String.format("  %-18s : %s%n", "Tariff / Bill Type", m.getBillType()));
            sb.append(String.format("  %-18s : %d Days%n", "Billing Cycle", m.getDays()));
            sb.append("\n");
        }

        BillRecord r = recordOpt.get();
        Bill details = new BillingService().rebuildBill(r);

        sb.append("CHARGES BREAKDOWN\n").append(dash).append("\n");
        sb.append(String.format("  %-26s : %d kWh%n", "Units Consumed", r.getUnits()));
        sb.append(String.format("  %-26s : %s%n", "Applied Tariff", details.getBillType()));
        sb.append(dash).append("\n");
        for (Map.Entry<String, BigDecimal> entry : details.getBreakdown().entrySet()) {
            sb.append(String.format("  %-26s : %14s%n", entry.getKey(), MoneyUtil.format(entry.getValue())));
        }
        sb.append(dash).append("\n");
        sb.append(String.format("  %-26s : %14s%n", "TOTAL PAYABLE", MoneyUtil.format(r.getTotalBill())));
        sb.append(String.format("  %-26s : %14s%n", "PAYMENT STATUS", r.getStatus().toUpperCase()));
        sb.append(line).append("\n");

        List<PaymentAttempt> attempts = new PaymentDAO().findByMeter(meterNo);
        attempts.stream()
                .filter(p -> p.getMonth().equalsIgnoreCase(month) && p.isVerified())
                .findFirst()
                .ifPresent(p -> {
                    sb.append("\nPAYMENT VERIFICATION RECEIPT\n").append(dash).append("\n");
                    sb.append(String.format("  %-18s : %s%n", "Transaction Ref", p.getTransactionRef()));
                    sb.append(String.format("  %-18s : %s%n", "Payment Method", p.getPaymentMethod()));
                    sb.append(String.format("  %-18s : %s%n", "Verified At", p.getVerifiedAt()));
                    sb.append(line).append("\n");
                });

        return sb.toString();
    }

    public static void main(String[] args) {
        UiTheme.install();
        SwingUtilities.invokeLater(() -> new GenerateBill(""));
    }
}