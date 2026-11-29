package electricity.billing.system;

import electricity.billing.system.dao.BillDAO;
import electricity.billing.system.model.BillRecord;
import electricity.billing.system.util.BackgroundTask;
import electricity.billing.system.util.MoneyUtil;
import electricity.billing.system.util.TableModelBuilder;
import java.awt.*;
import javax.swing.*;

public class BillDetails extends JFrame {

    static final String[] COLUMNS = {"Meter No", "Month", "Units (kWh)", "Total Bill", "Status"};

    BillDetails(String meter) {
        super("Bill History — Meter " + meter);
        setSize(760, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(Color.WHITE);

        JTable table = new JTable();
        table.setRowHeight(26);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));

        BackgroundTask.run(this, () -> new BillDAO().findByMeter(meter), bills ->
                table.setModel(TableModelBuilder.build(COLUMNS, bills, (BillRecord b) -> new Object[] {
                        b.getMeterNo(), b.getMonth(), b.getUnits(),
                        MoneyUtil.format(b.getTotalBill()), b.getStatus()
                })));

        add(new JScrollPane(table), BorderLayout.CENTER);
        setVisible(true);
    }

    public static void main(String[] args) {
        new BillDetails("");
    }
}