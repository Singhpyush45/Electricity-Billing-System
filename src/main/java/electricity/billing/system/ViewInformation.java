package electricity.billing.system;

import electricity.billing.system.dao.CustomerDAO;
import electricity.billing.system.dao.MeterDAO;
import electricity.billing.system.model.Customer;
import electricity.billing.system.model.Meter;
import electricity.billing.system.ui.UiTheme;
import electricity.billing.system.util.BackgroundTask;
import java.awt.*;
import java.util.Optional;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class ViewInformation extends JFrame {

    private final JLabel lblName = val(), lblMeter = val(), lblAddress = val(),
            lblCity = val(), lblState = val(), lblEmail = val(), lblPhone = val();
    private final JLabel lblLoc = val(), lblType = val(), lblPhase = val(), lblTariff = val();

    public ViewInformation(String meter) {
        super("Customer Profile — Meter " + meter);
        UiTheme.install();

        setSize(680, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UiTheme.BG);

        add(UiTheme.headerBar("Customer Information", "Profile and assigned electricity meter details"), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setBackground(UiTheme.BG);
        body.setBorder(new EmptyBorder(18, 22, 18, 22));

        JPanel cards = new JPanel(new GridLayout(1, 2, 16, 0));
        cards.setOpaque(false);

        JPanel left = UiTheme.cardPanel();
        left.setLayout(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 4, 6, 4);
        gc.fill = GridBagConstraints.HORIZONTAL;
        addSectionTitle(left, gc, "Personal Details");
        addPair(left, gc, 1, "Name", lblName);
        lblMeter.setForeground(UiTheme.PRIMARY);
        addPair(left, gc, 2, "Meter No", lblMeter);
        addPair(left, gc, 3, "Address", lblAddress);
        addPair(left, gc, 4, "City", lblCity);
        addPair(left, gc, 5, "State", lblState);
        addPair(left, gc, 6, "Email", lblEmail);
        addPair(left, gc, 7, "Phone", lblPhone);

        JPanel right = UiTheme.cardPanel();
        right.setLayout(new GridBagLayout());
        GridBagConstraints gc2 = new GridBagConstraints();
        gc2.insets = new Insets(6, 4, 6, 4);
        gc2.fill = GridBagConstraints.HORIZONTAL;
        addSectionTitle(right, gc2, "Meter & Tariff");
        addPair(right, gc2, 1, "Location", lblLoc);
        addPair(right, gc2, 2, "Meter Type", lblType);
        addPair(right, gc2, 3, "Phase Code", lblPhase);
        lblTariff.setForeground(UiTheme.OK);
        addPair(right, gc2, 4, "Bill Type", lblTariff);
        gc2.gridy = 5; gc2.weighty = 1.0;
        right.add(Box.createGlue(), gc2);

        cards.add(left);
        cards.add(right);
        body.add(cards, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);
        JButton btnEdit = UiTheme.primaryButton("Edit Contact Info");
        btnEdit.addActionListener(e -> {
            dispose();
            new UpdateInformation(meter);
        });
        JButton btnClose = UiTheme.secondaryButton("Close");
        btnClose.addActionListener(e -> dispose());
        footer.add(btnEdit);
        footer.add(btnClose);
        body.add(footer, BorderLayout.SOUTH);

        add(body, BorderLayout.CENTER);

        BackgroundTask.run(this, () -> {
            Optional<Customer> c = new CustomerDAO().findById(meter);
            Optional<Meter> m = new MeterDAO().findById(meter);
            return new ProfileData(c.orElse(null), m.orElse(null));
        }, data -> {
            if (data.customer != null) {
                lblName.setText(data.customer.getName());
                lblMeter.setText(data.customer.getMeterNo());
                lblAddress.setText(data.customer.getAddress());
                lblCity.setText(data.customer.getCity());
                lblState.setText(data.customer.getState());
                lblEmail.setText(data.customer.getEmail());
                lblPhone.setText(data.customer.getPhone());
            }
            if (data.meter != null) {
                lblLoc.setText(data.meter.getLocation());
                lblType.setText(data.meter.getType());
                lblPhase.setText(data.meter.getPhaseCode());
                lblTariff.setText(data.meter.getBillType());
            }
        });

        setVisible(true);
    }

    private static JLabel val() {
        JLabel l = new JLabel("-");
        l.setFont(UiTheme.FONT_BOLD);
        l.setForeground(UiTheme.INK);
        return l;
    }

    private static void addSectionTitle(JPanel p, GridBagConstraints gc, String text) {
        gc.gridy = 0; gc.gridx = 0; gc.gridwidth = 2; gc.weightx = 1.0;
        JLabel t = new JLabel(text);
        t.setFont(UiTheme.FONT_SECTION);
        t.setForeground(UiTheme.INK);
        t.setBorder(new EmptyBorder(0, 0, 8, 0));
        p.add(t, gc);
        gc.gridwidth = 1;
    }

    private static void addPair(JPanel p, GridBagConstraints gc, int row, String k, JLabel v) {
        gc.gridy = row;
        gc.gridx = 0; gc.weightx = 0.36;
        JLabel kl = new JLabel(k);
        kl.setFont(UiTheme.FONT_BODY);
        kl.setForeground(UiTheme.MUTED);
        p.add(kl, gc);
        gc.gridx = 1; gc.weightx = 0.64;
        p.add(v, gc);
    }

    private record ProfileData(Customer customer, Meter meter) {}

    public static void main(String[] args) {
        UiTheme.install();
        SwingUtilities.invokeLater(() -> new ViewInformation(""));
    }
}