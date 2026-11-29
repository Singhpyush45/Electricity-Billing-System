package electricity.billing.system;

import electricity.billing.system.dao.BillDAO;
import electricity.billing.system.dao.CustomerDAO;
import electricity.billing.system.exception.EBSException;
import electricity.billing.system.model.BillKey;
import electricity.billing.system.model.BillRecord;
import electricity.billing.system.model.Customer;
import electricity.billing.system.model.PaymentAttempt;
import electricity.billing.system.service.PaymentService;
import electricity.billing.system.util.MessageUtil;
import electricity.billing.system.util.MoneyUtil;
import electricity.billing.system.util.Months;
import java.awt.*;
import java.awt.event.*;
import java.util.Optional;
import javax.swing.*;

public class PayBill extends JFrame implements ActionListener {

    Choice cmonth, cmethod;
    JButton pay, back;
    String meter;
    JLabel labelunits, labeltotalbill, labelstatus;
    private final BillDAO billDAO = new BillDAO();
    private final PaymentService paymentService = new PaymentService();
    private BillRecord currentBill;

    PayBill(String meter) {
        this.meter = meter;
        setLayout(null);
        setBounds(300, 150, 900, 600);

        JLabel heading = new JLabel("Electricity Bill Payment");
        heading.setFont(new Font("Tahoma", Font.BOLD, 24));
        heading.setBounds(120, 5, 400, 30);
        add(heading);

        addLabel("Meter Number", 35, 80);
        JLabel meternumber = addValue(meter, 300, 80);

        addLabel("Name", 35, 130);
        JLabel labelname = addValue("", 300, 130);

        addLabel("Month", 35, 180);
        cmonth = new Choice();
        cmonth.setBounds(300, 180, 200, 20);
        Months.fill(cmonth);
        add(cmonth);

        addLabel("Payment Method", 35, 230);
        cmethod = new Choice();
        cmethod.add("UPI / Paytm");
        cmethod.add("Debit / Credit Card");
        cmethod.add("Net Banking");
        cmethod.setBounds(300, 230, 200, 20);
        add(cmethod);

        addLabel("Units", 35, 280);
        labelunits = addValue("", 300, 280);

        addLabel("Total Bill", 35, 330);
        labeltotalbill = addValue("", 300, 330);

        addLabel("Status", 35, 380);
        labelstatus = addValue("", 300, 380);
        labelstatus.setForeground(Color.RED);

        try {
            Optional<Customer> customer = new CustomerDAO().findById(meter);
            customer.ifPresent(c -> labelname.setText(c.getName()));
        } catch (EBSException e) {
            MessageUtil.showError(this, e);
        }
        loadBill(cmonth.getSelectedItem());

        cmonth.addItemListener(ae -> loadBill(cmonth.getSelectedItem()));

        pay = new JButton("Proceed to Verify");
        pay.setBackground(Color.BLACK);
        pay.setForeground(Color.WHITE);
        pay.setBounds(80, 450, 160, 28);
        pay.addActionListener(this);
        add(pay);

        back = new JButton("Back");
        back.setBackground(Color.BLACK);
        back.setForeground(Color.WHITE);
        back.setBounds(260, 450, 100, 28);
        back.addActionListener(this);
        add(back);

        getContentPane().setBackground(Color.WHITE);
        ImageIcon i1 = new ImageIcon(Splash.class.getClassLoader().getResource("icon/bill.png"));
        Image i2 = i1.getImage().getScaledInstance(420, 240, Image.SCALE_SMOOTH);
        JLabel image = new JLabel(new ImageIcon(i2));
        image.setBounds(480, 140, 420, 240);
        add(image);

        setVisible(true);
    }

    private JLabel addLabel(String text, int x, int y) {
        JLabel lbl = new JLabel(text);
        lbl.setBounds(x, y, 200, 20);
        add(lbl);
        return lbl;
    }

    private JLabel addValue(String text, int x, int y) {
        JLabel lbl = new JLabel(text);
        lbl.setBounds(x, y, 200, 20);
        add(lbl);
        return lbl;
    }

    private void loadBill(String month) {
        try {
            currentBill = billDAO.findById(new BillKey(meter, month)).orElse(null);
        } catch (EBSException e) {
            currentBill = null;
            MessageUtil.showError(this, e);
        }
        if (currentBill == null) {
            labelunits.setText("-");
            labeltotalbill.setText("-");
            labelstatus.setText("No Bill");
            labelstatus.setForeground(Color.GRAY);
        } else {
            labelunits.setText(String.valueOf(currentBill.getUnits()));
            labeltotalbill.setText(MoneyUtil.format(currentBill.getTotalBill()));
            labelstatus.setText(currentBill.getStatus());
            labelstatus.setForeground(currentBill.isPaid() ? new Color(0, 128, 0) : Color.RED);
        }
    }

    @Override
    public void actionPerformed(ActionEvent ae) {
        if (ae.getSource() == pay) {
            if (currentBill == null) {
                MessageUtil.showError(this, "There is no bill for " + cmonth.getSelectedItem() + ".");
                return;
            }
            if (currentBill.isPaid()) {
                MessageUtil.showInfo(this, "This bill is already paid.");
                return;
            }
            try {
                PaymentAttempt attempt = paymentService.initiatePayment(
                        meter, currentBill.getMonth(), cmethod.getSelectedItem());
                setVisible(false);
                new Paytm(meter, attempt);
            } catch (EBSException e) {
                MessageUtil.showError(this, e.getMessage());
            }
        } else {
            setVisible(false);
        }
    }

    public static void main(String[] args) {
        new PayBill("");
    }
}