package electricity.billing.system;

import electricity.billing.system.dao.BillDAO;
import electricity.billing.system.model.BillRecord;
import electricity.billing.system.ui.UiTheme;
import electricity.billing.system.util.BackgroundTask;
import electricity.billing.system.util.MoneyUtil;
import electricity.billing.system.util.TableModelBuilder;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class BillDetails extends JFrame {

    static final String[] COLUMNS = {"Meter No", "Month", "Units (kWh)", "Total Bill", "Status"};

    public BillDetails(String meter) {
        super("Bill History — Meter " + meter);
        UiTheme.install();
        setSize(800, 540);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UiTheme.BG);

        add(UiTheme.headerBar("Bill History — Meter " + meter, "Complete monthly billing record"), BorderLayout.NORTH);

        JTable table = new JTable();
        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(UiTheme.BG);
        body.setBorder(new EmptyBorder(16, 20, 16, 20));
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UiTheme.LINE));
        body.add(scroll, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        BackgroundTask.run(this, () -> new BillDAO().findByMeter(meter), bills -> {
            table.setModel(TableModelBuilder.build(COLUMNS, bills, (BillRecord b) -> new Object[] {
                    b.getMeterNo(), b.getMonth(), b.getUnits(),
                    MoneyUtil.format(b.getTotalBill()), b.getStatus()
            }));
            UiTheme.styleTable(table, 4);
        });

        setVisible(true);
    }

    public static void main(String[] args) {
        UiTheme.install();
        SwingUtilities.invokeLater(() -> new BillDetails(""));
    }
}