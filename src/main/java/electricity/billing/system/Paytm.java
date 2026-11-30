package electricity.billing.system;

import electricity.billing.system.model.PaymentAttempt;
import electricity.billing.system.service.PaymentService;
import electricity.billing.system.ui.UiTheme;
import electricity.billing.system.util.BackgroundTask;
import electricity.billing.system.util.MessageUtil;
import electricity.billing.system.util.MoneyUtil;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class Paytm extends JFrame {

    private final PaymentService paymentService = new PaymentService();
    private final String meter;
    private final PaymentAttempt attempt;
    private final JTextField tfCode;
    private final JButton btnVerify, btnFail, btnCancel;

    public Paytm(String meter, PaymentAttempt attempt) {
        super("Payment Verification Gateway");
        UiTheme.install();
        this.meter = meter;
        this.attempt = attempt;

        setSize(520, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UiTheme.BG);

        add(UiTheme.headerBar("Verify Electricity Bill Payment", "Two-step OTP verification before marking bill as Paid"), BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setBackground(UiTheme.BG);
        body.setBorder(new EmptyBorder(20, 24, 20, 24));
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        JPanel summary = UiTheme.cardPanel();
        summary.setLayout(new GridLayout(4, 2, 8, 8));
        summary.setAlignmentX(Component.LEFT_ALIGNMENT);
        addPair(summary, "Transaction Ref", attempt.getTransactionRef(), UiTheme.INK);
        addPair(summary, "Meter / Month", attempt.getMeterNo() + "  •  " + attempt.getMonth(), UiTheme.INK);
        addPair(summary, "Payment Method", attempt.getPaymentMethod(), UiTheme.INK);
        addPair(summary, "Payable Amount", MoneyUtil.format(attempt.getAmount()), UiTheme.OK);
        body.add(summary);
        body.add(Box.createVerticalStrut(14));

        // Demo OTP Banner
        JPanel otpBanner = new JPanel(new BorderLayout());
        otpBanner.setBackground(UiTheme.PRIMARY_SOFT);
        otpBanner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(147, 197, 253), 1, true),
                new EmptyBorder(12, 16, 12, 16)));
        otpBanner.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel otpLbl = new JLabel("Demo OTP Code");
        otpLbl.setFont(UiTheme.FONT_BOLD);
        otpLbl.setForeground(UiTheme.PRIMARY);
        JLabel otpVal = new JLabel(attempt.getVerificationCode());
        otpVal.setFont(new Font("Consolas", Font.BOLD, 20));
        otpVal.setForeground(UiTheme.INK);
        otpBanner.add(otpLbl, BorderLayout.WEST);
        otpBanner.add(otpVal, BorderLayout.EAST);
        body.add(otpBanner);
        body.add(Box.createVerticalStrut(14));

        JLabel inputLbl = new JLabel("Enter 6-Digit Verification Code");
        inputLbl.setFont(UiTheme.FONT_BOLD);
        inputLbl.setForeground(UiTheme.INK);
        inputLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(inputLbl);
        body.add(Box.createVerticalStrut(6));

        tfCode = new JTextField();
        UiTheme.placeholder(tfCode, "Type the 6-digit Demo OTP code above");
        tfCode.setFont(new Font("Consolas", Font.BOLD, 16));
        tfCode.setAlignmentX(Component.LEFT_ALIGNMENT);
        tfCode.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        body.add(tfCode);
        body.add(Box.createVerticalStrut(18));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnVerify = UiTheme.successButton("Verify & Pay");
        btnVerify.addActionListener(e -> verify());
        btnFail = UiTheme.dangerButton("Simulate Failure");
        btnFail.addActionListener(e -> fail());
        btnCancel = UiTheme.secondaryButton("Cancel");
        btnCancel.addActionListener(e -> cancel());

        actions.add(btnCancel);
        actions.add(btnFail);
        actions.add(btnVerify);
        body.add(actions);

        add(body, BorderLayout.CENTER);
        getRootPane().setDefaultButton(btnVerify);
        setVisible(true);
    }

    private static void addPair(JPanel p, String k, String v, Color valColor) {
        JLabel kl = new JLabel(k);
        kl.setFont(UiTheme.FONT_BOLD);
        kl.setForeground(UiTheme.MUTED);
        JLabel vl = new JLabel(v);
        vl.setFont(UiTheme.FONT_BOLD);
        vl.setForeground(valColor);
        vl.setHorizontalAlignment(SwingConstants.RIGHT);
        p.add(kl);
        p.add(vl);
    }

    private void verify() {
        String code = tfCode.getText().trim();
        setButtonsEnabled(false);
        BackgroundTask.run(this,
                () -> paymentService.verifyPayment(attempt.getTransactionRef(), code),
                verified -> {
                    MessageUtil.showInfo(this, "Payment Verified! Ref: " + verified.getTransactionRef() + "\nBill is now marked Paid.");
                    dispose();
                    new PayBill(meter);
                },
                () -> setButtonsEnabled(true));
    }

    private void fail() {
        setButtonsEnabled(false);
        BackgroundTask.run(this,
                () -> paymentService.failPayment(attempt.getTransactionRef(), "Simulated gateway decline"),
                failed -> {
                    MessageUtil.showInfo(this, "Payment marked FAILED. Bill remains Not Paid.");
                    dispose();
                    new PayBill(meter);
                },
                () -> setButtonsEnabled(true));
    }

    private void cancel() {
        setButtonsEnabled(false);
        BackgroundTask.run(this,
                () -> paymentService.cancelPayment(attempt.getTransactionRef()),
                cancelled -> {
                    MessageUtil.showInfo(this, "Payment cancelled. Bill remains Not Paid.");
                    dispose();
                    new PayBill(meter);
                },
                () -> setButtonsEnabled(true));
    }

    private void setButtonsEnabled(boolean enabled) {
        btnVerify.setEnabled(enabled);
        btnFail.setEnabled(enabled);
        btnCancel.setEnabled(enabled);
    }
}