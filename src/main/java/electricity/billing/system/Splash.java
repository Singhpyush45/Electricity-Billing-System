package electricity.billing.system;

import electricity.billing.system.ui.UiTheme;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class Splash extends JFrame implements Runnable {

    Splash() {
        UiTheme.install();
        setUndecorated(true);
        setSize(520, 310);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(15, 23, 42), getWidth(), getHeight(), new Color(30, 58, 138));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        root.setBorder(new EmptyBorder(36, 40, 32, 40));

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        JLabel iconLbl = new JLabel(UiTheme.icon("bolt", 48, new Color(56, 189, 248)));
        iconLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(iconLbl);
        center.add(Box.createVerticalStrut(16));

        JLabel title = new JLabel("Electricity Billing System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(title);
        center.add(Box.createVerticalStrut(6));

        JLabel sub = new JLabel("Desktop Management Console  •  v2.0  •  BCrypt & BigDecimal Secured");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(new Color(148, 163, 184));
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(sub);

        root.add(center, BorderLayout.CENTER);

        JProgressBar bar = new JProgressBar();
        bar.setIndeterminate(true);
        bar.setPreferredSize(new Dimension(420, 6));
        bar.setForeground(new Color(56, 189, 248));
        bar.setBackground(new Color(30, 41, 59));
        bar.setBorderPainted(false);
        root.add(bar, BorderLayout.SOUTH);

        setContentPane(root);
        setVisible(true);

        new Thread(this, "splash-timer").start();
    }

    @Override
    public void run() {
        try {
            Thread.sleep(1600);
            SwingUtilities.invokeLater(() -> {
                setVisible(false);
                dispose();
                new Login();
            });
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) {
        UiTheme.install();
        SwingUtilities.invokeLater(Splash::new);
    }
}