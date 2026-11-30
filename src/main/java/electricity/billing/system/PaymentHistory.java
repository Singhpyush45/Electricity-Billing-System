package electricity.billing.system;

import electricity.billing.system.model.PaymentAttempt;
import electricity.billing.system.service.PaymentService;
import electricity.billing.system.ui.UiTheme;
import electricity.billing.system.util.BackgroundTask;
import electricity.billing.system.util.MessageUtil;
import electricity.billing.system.util.MoneyUtil;
import electricity.billing.system.util.TableModelBuilder;
import java.awt.*;
import java.awt.print.PrinterException;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.TableModel;

public class PaymentHistory extends JFrame {

    private static final String[] COLUMNS = {
            "Transaction Ref", "Meter No", "Month", "Amount", "Method",
            "Status", "Failure Reason", "Attempted At", "Verified At"
    };

    private final PaymentService paymentService = new PaymentService();
    private final String role;
    private final String meter;
    private final JTable table = new JTable();

    public PaymentHistory(String role, String meter) {
        super("Payment Attempts & Audit Trail");
        UiTheme.install();
        this.role = role;
        this.meter = meter;

        setSize(1080, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UiTheme.BG);

        add(UiTheme.headerBar(
                "Admin".equalsIgnoreCase(role) ? "All Payment Attempts (Audit Trail)" : "Payment History — Meter " + meter,
                "Tracks PENDING, FAILED, CANCELLED, and VERIFIED payment attempts with timestamps"),
                BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setBackground(UiTheme.BG);
        body.setBorder(new EmptyBorder(16, 20, 16, 20));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UiTheme.LINE));
        body.add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);
        JButton btnRefresh = UiTheme.secondaryButton("Refresh");
        btnRefresh.addActionListener(e -> loadHistory());
        JButton btnPrint = UiTheme.primaryButton("Print Audit Log");
        btnPrint.addActionListener(e -> {
            try { table.print(); } catch (PrinterException ex) { MessageUtil.showError(this, ex.getMessage()); }
        });
        JButton btnClose = UiTheme.secondaryButton("Close");
        btnClose.addActionListener(e -> dispose());
        footer.add(btnRefresh); footer.add(btnPrint); footer.add(btnClose);
        body.add(footer, BorderLayout.SOUTH);

        add(body, BorderLayout.CENTER);
        loadHistory();
        setVisible(true);
    }

    private void loadHistory() {
        BackgroundTask.run(this,
                () -> "Admin".equalsIgnoreCase(role)
                        ? paymentService.getAllHistory()
                        : paymentService.getHistoryForMeter(meter),
                (List<PaymentAttempt> list) -> {
                    TableModel model = TableModelBuilder.build(COLUMNS, list, p -> new Object[] {
                            p.getTransactionRef(), p.getMeterNo(), p.getMonth(),
                            MoneyUtil.format(p.getAmount()), p.getPaymentMethod(),
                            p.getStatus().name(),
                            p.getFailureReason() == null ? "-" : p.getFailureReason(),
                            p.getAttemptedAt(),
                            p.getVerifiedAt() == null ? "-" : p.getVerifiedAt()
                    });
                    table.setModel(model);
                    UiTheme.styleTable(table, 5);
                });
    }
}