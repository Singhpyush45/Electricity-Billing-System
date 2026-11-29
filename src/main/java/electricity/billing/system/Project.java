package electricity.billing.system;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class Project extends JFrame implements ActionListener {

    private final String atype;
    private final String meter;

    Project(String atype, String meter) {
        this.atype = atype;
        this.meter = meter;
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        ImageIcon i1 = new ImageIcon(Splash.class.getClassLoader().getResource("icon/elect1.jpg"));
        Image i2 = i1.getImage().getScaledInstance(1550, 850, Image.SCALE_SMOOTH);
        add(new JLabel(new ImageIcon(i2)), BorderLayout.CENTER);

        JMenuBar mb = new JMenuBar();
        setJMenuBar(mb);

        JMenu master = new JMenu("Master");
        master.setForeground(new Color(29, 78, 216));
        master.add(menuItem("New Customer", "icon/icon1.png", 'D', KeyEvent.VK_D));
        master.add(menuItem("Customer Details", "icon/icon2.png", 'M', KeyEvent.VK_M));
        master.add(menuItem("Deposit Details", "icon/icon3.png", 'N', KeyEvent.VK_N));
        master.add(menuItem("Calculate Bill", "icon/icon5.png", 'B', KeyEvent.VK_B));

        JMenu info = new JMenu("Information");
        info.setForeground(new Color(185, 28, 28));
        info.add(menuItem("Update Information", "icon/icon4.png", 'P', KeyEvent.VK_P));
        info.add(menuItem("View Information", "icon/icon6.png", 'L', KeyEvent.VK_L));

        JMenu user = new JMenu("User");
        user.setForeground(new Color(29, 78, 216));
        user.add(menuItem("Pay Bill", "icon/icon4.png", 'R', KeyEvent.VK_R));
        user.add(menuItem("Bill Details", "icon/icon6.png", 'B', KeyEvent.VK_B));
        user.add(menuItem("Payment History", "icon/icon3.png", 'H', KeyEvent.VK_H));

        JMenu report = new JMenu("Report");
        report.setForeground(new Color(185, 28, 28));
        report.add(menuItem("Generate Bill", "icon/icon7.png", 'G', KeyEvent.VK_G));
        if ("Admin".equals(atype)) {
            report.add(menuItem("Payment History", "icon/icon3.png", 'H', KeyEvent.VK_H));
        }

        JMenu utility = new JMenu("Utility");
        utility.setForeground(new Color(29, 78, 216));
        utility.add(menuItem("Notepad", "icon/icon12.png", 'T', KeyEvent.VK_T));
        utility.add(menuItem("Calculator", "icon/icon9.png", 'C', KeyEvent.VK_C));

        JMenu mexit = new JMenu("Exit");
        mexit.setForeground(new Color(185, 28, 28));
        mexit.add(menuItem("Logout", "icon/icon11.png", 'W', KeyEvent.VK_W));

        if ("Admin".equals(atype)) {
            mb.add(master);
            mb.add(report);
        } else {
            mb.add(info);
            mb.add(user);
            mb.add(report);
        }
        mb.add(utility);
        mb.add(mexit);

        setVisible(true);
    }

    private JMenuItem menuItem(String label, String iconPath, char mnemonic, int keyCode) {
        JMenuItem item = new JMenuItem(label);
        item.setFont(new Font("SansSerif", Font.PLAIN, 13));
        item.setBackground(Color.WHITE);
        ImageIcon raw = new ImageIcon(Splash.class.getClassLoader().getResource(iconPath));
        Image scaled = raw.getImage().getScaledInstance(18, 18, Image.SCALE_SMOOTH);
        item.setIcon(new ImageIcon(scaled));
        item.setMnemonic(mnemonic);
        item.setAccelerator(KeyStroke.getKeyStroke(keyCode, InputEvent.CTRL_DOWN_MASK));
        item.addActionListener(this);
        return item;
    }

    @Override
    public void actionPerformed(ActionEvent ae) {
        String msg = ae.getActionCommand();
        switch (msg) {
            case "New Customer" -> new NewCustomer();
            case "Customer Details" -> new CustomerDetails();
            case "Deposit Details" -> new DepositDetails();
            case "Calculate Bill" -> new CalculateBill();
            case "View Information" -> new ViewInformation(meter);
            case "Update Information" -> new UpdateInformation(meter);
            case "Bill Details" -> new BillDetails(meter);
            case "Pay Bill" -> new PayBill(meter);
            case "Generate Bill" -> new GenerateBill("Admin".equals(atype) ? "" : meter);
            case "Payment History" -> new PaymentHistory(atype, meter);
            case "Notepad" -> launchTool("notepad.exe");
            case "Calculator" -> launchTool("calc.exe");
            case "Logout" -> {
                dispose();
                new Login();
            }
            default -> {}
        }
    }

    private void launchTool(String exe) {
        try {
            new ProcessBuilder(exe).start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        new Project("Admin", "");
    }
}