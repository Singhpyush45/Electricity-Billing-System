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
    private final JButton btnLoad, btnPrint, btnClose;

    public GenerateBill(String meter) {
        super("Electricity Bill Receipt");
        this.fixedMeter = meter == null ? "" : meter.trim();
        this.adminMode = this.fixedMeter.isEmpty();

        setSize(620, 760);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(0, 8));
        getContentPane().setBackground(new Color(248, 250, 252));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        topBar.setBackground(new Color(15, 23, 42));
        topBar.setBorder(new EmptyBorder(6, 12, 6, 12));

        JLabel heading = new JLabel("Bill Receipt");
        heading.setForeground(Color.WHITE);
        heading.setFont(new Font("SansSerif", Font.BOLD, 16));
        topBar.add(heading);

        JLabel lblMeter = new JLabel("Meter:");
        lblMeter.setForeground(new Color(203, 213, 225));
        topBar.add(lblMeter);

        if (adminMode) {
            cbMeter = new JComboBox<>();
            cbMeter.setPreferredSize(new Dimension(130, 28));
            topBar.add(cbMeter);
        } else {
            JLabel meterBadge = new JLabel(fixedMeter);
            meterBadge.setForeground(new Color(56, 189, 248));
            meterBadge.setFont(new Font("SansSerif", Font.BOLD, 14));
            topBar.add(meterBadge);
        }

        JLabel lblMonth = new JLabel("Month:");
        lblMonth.setForeground(new Color(203, 213, 225));
        topBar.add(lblMonth);

        cbMonth = new JComboBox<>(Months.ALL.toArray(new String[0]));
        cbMonth.setPreferredSize(new Dimension(130, 28));
        topBar.add(cbMonth);

        btnLoad = new JButton("Load Bill");
        btnLoad.setBackground(new Color(37, 99, 235));
        btnLoad.setForeground(Color.WHITE);
        btnLoad.addActionListener(e -> loadSelectedBill());
        topBar.add(btnLoad);

        add(topBar, BorderLayout.NORTH);

        area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setBackground(Color.WHITE);
        area.setForeground(new Color(15, 23, 42));
        area.setMargin(new Insets(18, 22, 18, 22));
        area.setText("\n  Select a meter and month, then click 'Load Bill' to view or print the itemized receipt.");

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(new EmptyBorder(4, 14, 4, 14));
        add(scroll, BorderLayout.CENTER);

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        bottomBar.setBackground(new Color(241, 245, 249));

        btnPrint = new JButton("Print / Save PDF");
        btnPrint.setBackground(new Color(15, 118, 110));
        btnPrint.setForeground(Color.WHITE);
        btnPrint.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnPrint.addActionListener(e -> printReceipt());
        bottomBar.add(btnPrint);

        btnClose = new JButton("Close");
        btnClose.addActionListener(e -> dispose());
        bottomBar.add(btnClose);

        add(bottomBar, BorderLayout.SOUTH);

        cbMonth.addActionListener(e -> loadSelectedBill());

        if (adminMode) {
            BackgroundTask.run(this, () -> new CustomerDAO().getAllMeterNumbers(), (List<String> meters) -> {
                for (String m : meters) {
                    cbMeter.addItem(m);
                }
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

        BackgroundTask.run(
                this,
                () -> buildBillText(meterNo, month),
                text -> {
                    area.setText(text);
                    area.setCaretPosition(0);
                },
                () -> btnLoad.setEnabled(true));
    }

    private void printReceipt() {
        if (area.getText().trim().isEmpty()) {
            MessageUtil.showError(this, "No bill loaded to print.");
            return;
        }
        try {
            boolean done = area.print();
            if (done) {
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
        new GenerateBill("");
    }
}