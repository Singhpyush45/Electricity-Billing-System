package electricity.billing.system;

import electricity.billing.system.model.PaymentAttempt;
import electricity.billing.system.service.PaymentService;
import electricity.billing.system.util.BackgroundTask;
import electricity.billing.system.util.MessageUtil;
import electricity.billing.system.util.MoneyUtil;
import electricity.billing.system.util.TableModelBuilder;
import java.awt.*;
import java.awt.print.PrinterException;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class PaymentHistory extends JFrame {

    private static final String[] COLUMNS = {
            "Transaction Ref", "Meter No", "Month", "Amount", "Method",
            "Status", "Failure Reason", "Attempted At", "Verified At"
    };

    private final PaymentService paymentService = new PaymentService();
    private final String role;
    private final String meter;
    private final JTable table;

    public PaymentHistory(String role, String meter) {
        super("Payment Attempts & Verification Audit Log");
        this.role = role;
        this.meter = meter;

        setSize(1050, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(0, 8));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(15, 23, 42));
        header.setBorder(new EmptyBorder(12, 16, 12, 16));
        JLabel title = new JLabel("Admin".equalsIgnoreCase(role)
                ? "All Payment Attempts (Audit Trail)"
                : "Payment History — Meter " + meter);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        header.add(title, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        table = new JTable();
        table.setRowHeight(26);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> loadHistory());
        JButton btnPrint = new JButton("Print");
        btnPrint.addActionListener(e -> {
            try {
                table.print();
            } catch (PrinterException ex) {
                MessageUtil.showError(this, "Could not print: " + ex.getMessage());
            }
        });
        JButton btnClose = new JButton("Close");
        btnClose.addActionListener(e -> dispose());
        footer.add(btnRefresh);
        footer.add(btnPrint);
        footer.add(btnClose);
        add(footer, BorderLayout.SOUTH);

        loadHistory();
        setVisible(true);
    }

    private void loadHistory() {
        BackgroundTask.run(this,
                () -> "Admin".equalsIgnoreCase(role)
                        ? paymentService.getAllHistory()
                        : paymentService.getHistoryForMeter(meter),
                (List<PaymentAttempt> list) -> table.setModel(
                        TableModelBuilder.build(COLUMNS, list, p -> new Object[] {
                                p.getTransactionRef(),
                                p.getMeterNo(),
                                p.getMonth(),
                                MoneyUtil.format(p.getAmount()),
                                p.getPaymentMethod(),
                                p.getStatus().name(),
                                p.getFailureReason() == null ? "-" : p.getFailureReason(),
                                p.getAttemptedAt(),
                                p.getVerifiedAt() == null ? "-" : p.getVerifiedAt()
                        })));
    }
}