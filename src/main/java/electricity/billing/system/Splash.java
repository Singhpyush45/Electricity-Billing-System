package electricity.billing.system;

import java.awt.*;
import javax.swing.*;

public class Splash extends JFrame implements Runnable {

    private final Thread timerThread;

    Splash() {
        setUndecorated(true);
        ImageIcon i1 = new ImageIcon(Splash.class.getClassLoader().getResource("icon/elect.jpg"));
        Image i2 = i1.getImage().getScaledInstance(730, 520, Image.SCALE_SMOOTH);
        add(new JLabel(new ImageIcon(i2)));

        setSize(730, 520);
        setLocationRelativeTo(null);
        setVisible(true);

        timerThread = new Thread(this, "splash-timer");
        timerThread.start();
    }

    @Override
    public void run() {
        try {
            Thread.sleep(2500);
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
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {}
        SwingUtilities.invokeLater(Splash::new);
    }
}