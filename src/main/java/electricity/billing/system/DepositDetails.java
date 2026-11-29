package electricity.billing.system;

import electricity.billing.system.dao.BillDAO;
import electricity.billing.system.dao.CustomerDAO;
import electricity.billing.system.model.BillKey;
import electricity.billing.system.model.BillRecord;
import electricity.billing.system.util.BackgroundTask;
import electricity.billing.system.util.MessageUtil;
import electricity.billing.system.util.MoneyUtil;
import electricity.billing.system.util.Months;
import electricity.billing.system.util.TableModelBuilder;
import java.awt.*;
import java.awt.event.*;
import java.awt.print.PrinterException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class DepositDetails extends JFrame implements ActionListener {

    static final String[] COLUMNS = {"Meter No", "Month", "Units (kWh)", "Total Bill", "Status"};

    Choice meternumber, cmonth;
    JTable table;
    JButton search, print, showAll;
    private final BillDAO billDAO = new BillDAO();

    DepositDetails() {
        super("Deposit & Bill Details");
        setSize(760, 660);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(0, 8));
        getContentPane().setBackground(Color.WHITE);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        top.setBackground(new Color(241, 245, 249));
        top.add(new JLabel("Meter:"));
        meternumber = new Choice();
        top.add(meternumber);

        BackgroundTask.run(this, new CustomerDAO()::getAllMeterNumbers, meters -> {
            for (String m : meters) meternumber.add(m);
        });

        top.add(new JLabel("Month:"));
        cmonth = new Choice();
        Months.fill(cmonth);
        top.add(cmonth);

        search = new JButton("Search");
        search.addActionListener(this);
        top.add(search);

        showAll = new JButton("Show All");
        showAll.addActionListener(this);
        top.add(showAll);

        print = new JButton("Print");
        print.addActionListener(this);
        top.add(print);

        add(top, BorderLayout.NORTH);

        table = new JTable();
        table.setRowHeight(26);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        loadAllBills();
        add(new JScrollPane(table), BorderLayout.CENTER);

        setVisible(true);
    }

    private void loadAllBills() {
        BackgroundTask.run(this, billDAO::findAll, this::showBills);
    }

    private void showBills(List<BillRecord> bills) {
        table.setModel(TableModelBuilder.build(COLUMNS, bills, (BillRecord b) -> new Object[] {
                b.getMeterNo(), b.getMonth(), b.getUnits(),
                MoneyUtil.format(b.getTotalBill()), b.getStatus()
        }));
    }

    @Override
    public void actionPerformed(ActionEvent ae) {
        if (ae.getSource() == search) {
            String meter = meternumber.getSelectedItem();
            String month = cmonth.getSelectedItem();
            if (meter == null) {
                MessageUtil.showError(this, "No customers found.");
                return;
            }
            BackgroundTask.run(this, () -> billDAO.findById(new BillKey(meter, month)), result -> {
                List<BillRecord> rows = new ArrayList<>();
                result.ifPresent(rows::add);
                showBills(rows);
                if (rows.isEmpty()) {
                    MessageUtil.showInfo(this, "No bill found for meter " + meter + " in " + month + ".");
                }
            });
        } else if (ae.getSource() == showAll) {
            loadAllBills();
        } else {
            try {
                table.print();
            } catch (PrinterException e) {
                MessageUtil.showError(this, "Could not print: " + e.getMessage());
            }
        }
    }
}