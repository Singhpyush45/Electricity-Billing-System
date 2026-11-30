package electricity.billing.system;

import electricity.billing.system.dao.MeterDAO;
import electricity.billing.system.model.Meter;
import electricity.billing.system.ui.UiTheme;
import electricity.billing.system.util.BackgroundTask;
import electricity.billing.system.util.MessageUtil;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class MeterInfo extends JFrame {

    private final String meterNumber;
    private final JComboBox<String> cbLocation, cbType, cbPhase, cbBillType;
    private final JButton btnSubmit;

    public MeterInfo(String meterNumber) {
        super("Meter Configuration — " + meterNumber);
        UiTheme.install();
        this.meterNumber = meterNumber;

        setSize(540, 490);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UiTheme.BG);

        add(UiTheme.headerBar("Meter & Tariff Setup", "Step 2 of 2 — Configure hardware specs and billing tariff"), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setBackground(UiTheme.BG);
        body.setBorder(new EmptyBorder(18, 22, 18, 22));

        JPanel card = UiTheme.cardPanel();
        card.setLayout(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(7, 6, 7, 6);
        gc.fill = GridBagConstraints.HORIZONTAL;

        JLabel meterVal = new JLabel(meterNumber);
        meterVal.setFont(new Font("Consolas", Font.BOLD, 16));
        meterVal.setForeground(UiTheme.PRIMARY);
        addRow(card, gc, 0, "Meter Number", meterVal);

        cbLocation = combo("Outside", "Inside");
        addRow(card, gc, 1, "Meter Location", cbLocation);

        cbType = combo("Smart Meter", "Electric Meter", "Solar Meter");
        addRow(card, gc, 2, "Meter Type", cbType);

        cbPhase = combo("011", "022", "033", "044", "055", "066", "077", "088", "099");
        addRow(card, gc, 3, "Phase Code", cbPhase);

        cbBillType = combo("Normal", "Industrial");
        addRow(card, gc, 4, "Tariff / Bill Type", cbBillType);

        JLabel cycleVal = new JLabel(Meter.DEFAULT_DAYS + " Days (Standard Monthly Cycle)");
        cycleVal.setFont(UiTheme.FONT_BODY);
        cycleVal.setForeground(UiTheme.MUTED);
        addRow(card, gc, 5, "Billing Cycle", cycleVal);

        body.add(card, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);
        btnSubmit = UiTheme.successButton("Complete Registration");
        btnSubmit.addActionListener(e -> saveMeter());
        footer.add(btnSubmit);
        body.add(footer, BorderLayout.SOUTH);

        add(body, BorderLayout.CENTER);
        getRootPane().setDefaultButton(btnSubmit);
        setVisible(true);
    }

    private static JComboBox<String> combo(String... items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setPreferredSize(new Dimension(260, 34));
        return cb;
    }

    private static void addRow(JPanel panel, GridBagConstraints gc, int row, String label, JComponent comp) {
        gc.gridy = row;
        gc.gridx = 0; gc.weightx = 0.36;
        JLabel l = new JLabel(label);
        l.setFont(UiTheme.FONT_BOLD);
        l.setForeground(UiTheme.MUTED);
        panel.add(l, gc);
        gc.gridx = 1; gc.weightx = 0.64;
        panel.add(comp, gc);
    }

    private void saveMeter() {
        btnSubmit.setEnabled(false);
        BackgroundTask.run(this, () -> {
            Meter meter = new Meter(
                    meterNumber,
                    (String) cbLocation.getSelectedItem(),
                    (String) cbType.getSelectedItem(),
                    (String) cbPhase.getSelectedItem(),
                    (String) cbBillType.getSelectedItem(),
                    Meter.DEFAULT_DAYS);
            new MeterDAO().add(meter);
            return meter;
        }, saved -> {
            MessageUtil.showInfo(this, "Meter " + saved.getMeterNo() + " (" + saved.getBillType() + " tariff) configured successfully!");
            dispose();
        }, () -> btnSubmit.setEnabled(true));
    }

    public static void main(String[] args) {
        UiTheme.install();
        SwingUtilities.invokeLater(() -> new MeterInfo(""));
    }
}