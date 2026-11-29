package electricity.billing.system;

import electricity.billing.system.exception.EBSException;
import electricity.billing.system.model.PaymentAttempt;
import electricity.billing.system.service.PaymentService;
import electricity.billing.system.util.MessageUtil;
import electricity.billing.system.util.MoneyUtil;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class Paytm extends JFrame implements ActionListener {

    private final String meter;
    private final PaymentAttempt attempt;
    private final PaymentService paymentService = new PaymentService();
    private final JTextField tfCode;
    private final JButton btnVerify, btnFail, btnCancel;

    Paytm(String meter, PaymentAttempt attempt) {
        super("Payment Verification Gateway");
        this.meter = meter;
        this.attempt = attempt;

        setSize(560, 420);
        setLocation(450, 180);
        setLayout(null);
        getContentPane().setBackground(Color.WHITE);

        JLabel title = new JLabel("Verify Electricity Bill Payment");
        title.setFont(new Font("Tahoma", Font.BOLD, 20));
        title.setBounds(110, 20, 360, 30);
        add(title);

        addRow("Transaction Ref:", attempt.getTransactionRef(), 75);
        addRow("Meter / Month:", attempt.getMeterNo() + " / " + attempt.getMonth(), 110);
        addRow("Amount Payable:", MoneyUtil.format(attempt.getAmount()), 145);
        addRow("Method / Status:", attempt.getPaymentMethod() + " (" + attempt.getStatus() + ")", 180);
        addRow("Demo OTP Code:", attempt.getVerificationCode(), 215);

        JLabel lblCode = new JLabel("Enter Verification Code:");
        lblCode.setBounds(50, 260, 180, 25);
        add(lblCode);

        tfCode = new JTextField();
        tfCode.setBounds(230, 260, 240, 25);
        add(tfCode);

        btnVerify = new JButton("Verify & Pay");
        btnVerify.setBounds(50, 315, 130, 30);
        btnVerify.setBackground(new Color(0, 128, 0));
        btnVerify.setForeground(Color.WHITE);
        btnVerify.addActionListener(this);
        add(btnVerify);

        btnFail = new JButton("Simulate Failure");
        btnFail.setBounds(200, 315, 150, 30);
        btnFail.setBackground(new Color(180, 40, 40));
        btnFail.setForeground(Color.WHITE);
        btnFail.addActionListener(this);
        add(btnFail);

        btnCancel = new JButton("Cancel");
        btnCancel.setBounds(370, 315, 100, 30);
        btnCancel.setBackground(Color.DARK_GRAY);
        btnCancel.setForeground(Color.WHITE);
        btnCancel.addActionListener(this);
        add(btnCancel);

        setVisible(true);
    }

    private void addRow(String label, String value, int y) {
        JLabel l = new JLabel(label);
        l.setFont(new Font("Tahoma", Font.BOLD, 13));
        l.setBounds(50, y, 160, 22);
        add(l);

        JLabel v = new JLabel(value);
        v.setFont(new Font("Tahoma", Font.PLAIN, 13));
        v.setBounds(230, y, 280, 22);
        add(v);
    }

    @Override
    public void actionPerformed(ActionEvent ae) {
        try {
            if (ae.getSource() == btnVerify) {
                PaymentAttempt verified = paymentService.verifyPayment(
                        attempt.getTransactionRef(), tfCode.getText());
                MessageUtil.showInfo(this,
                        "Payment Verified!\nRef: " + verified.getTransactionRef()
                        + "\nVerified At: " + verified.getVerifiedAt()
                        + "\nBill status is now Paid.");
                setVisible(false);
                new PayBill(meter);
            } else if (ae.getSource() == btnFail) {
                paymentService.failPayment(attempt.getTransactionRef(), "Simulated gateway decline");
                MessageUtil.showError(this, "Payment Failed and logged. Bill remains Not Paid.");
                setVisible(false);
                new PayBill(meter);
            } else {
                paymentService.cancelPayment(attempt.getTransactionRef());
                MessageUtil.showInfo(this, "Payment Cancelled. Bill remains Not Paid.");
                setVisible(false);
                new PayBill(meter);
            }
        } catch (EBSException e) {
            MessageUtil.showError(this, e.getMessage());
            setVisible(false);
            new PayBill(meter);
        }
    }
}