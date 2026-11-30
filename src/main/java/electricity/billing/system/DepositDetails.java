package electricity.billing.system;

import electricity.billing.system.dao.BillDAO;
import electricity.billing.system.dao.CustomerDAO;
import electricity.billing.system.model.BillKey;
import electricity.billing.system.model.BillRecord;
import electricity.billing.system.ui.UiTheme;
import electricity.billing.system.util.BackgroundTask;
import electricity.billing.system.util.MessageUtil;
import electricity.billing.system.util.MoneyUtil;
import electricity.billing.system.util.Months;
import electricity.billing.system.util.TableModelBuilder;
import java.awt.*;
import java.awt.print.PrinterException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class DepositDetails extends JFrame {

    static final String[] COLUMNS = {"Meter No", "Month", "Units (kWh)", "Total Bill", "Status"};

    private final JComboBox<String> cbMeter = new JComboBox<>();
    private final JComboBox<String> cbMonth = new JComboBox<>(Months.ALL.toArray(new String[0]));
    private final JTable table = new JTable();
    private final BillDAO billDAO = new BillDAO();

    public DepositDetails() {
        super("Deposit & Bill Details");
        UiTheme.install();
        setSize(860, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UiTheme.BG);

        add(UiTheme.headerBar("Deposit & Monthly Bills", "Filter bills by meter and month or export to print"), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setBackground(UiTheme.BG);
        body.setBorder(new EmptyBorder(16, 20, 16, 20));

        JPanel controls = UiTheme.cardPanel();
        controls.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));
        controls.add(new JLabel("Meter:"));
        cbMeter.setPreferredSize(new Dimension(130, 32));
        controls.add(cbMeter);
        controls.add(new JLabel("Month:"));
        cbMonth.setPreferredSize(new Dimension(130, 32));
        controls.add(cbMonth);

        JButton btnSearch = UiTheme.primaryButton("Search");
        btnSearch.addActionListener(e -> searchBill());
        JButton btnAll = UiTheme.secondaryButton("Show All");
        btnAll.addActionListener(e -> loadAllBills());
        JButton btnPrint = UiTheme.darkButton("Print");
        btnPrint.addActionListener(e -> {
            try { table.print(); } catch (PrinterException ex) { MessageUtil.showError(this, ex.getMessage()); }
        });
        controls.add(btnSearch); controls.add(btnAll); controls.add(btnPrint);
        body.add(controls, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UiTheme.LINE));
        body.add(scroll, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        BackgroundTask.run(this, new CustomerDAO()::getAllMeterNumbers, meters -> {
            for (String m : meters) cbMeter.addItem(m);
        });

        loadAllBills();
        setVisible(true);
    }

    private void loadAllBills() {
        BackgroundTask.run(this, billDAO::findAll, this::showBills);
    }

    private void searchBill() {
        Object meterObj = cbMeter.getSelectedItem();
        String month = (String) cbMonth.getSelectedItem();
        if (meterObj == null) {
            MessageUtil.showError(this, "No customers found.");
            return;
        }
        String meter = meterObj.toString();
        BackgroundTask.run(this, () -> billDAO.findById(new BillKey(meter, month)), result -> {
            List<BillRecord> rows = new ArrayList<>();
            result.ifPresent(rows::add);
            showBills(rows);
            if (rows.isEmpty()) {
                MessageUtil.showInfo(this, "No bill found for meter " + meter + " in " + month + ".");
            }
        });
    }

    private void showBills(List<BillRecord> bills) {
        table.setModel(TableModelBuilder.build(COLUMNS, bills, (BillRecord b) -> new Object[] {
                b.getMeterNo(), b.getMonth(), b.getUnits(),
                MoneyUtil.format(b.getTotalBill()), b.getStatus()
        }));
        UiTheme.styleTable(table, 4);
    }
}