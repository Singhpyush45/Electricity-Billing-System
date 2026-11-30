package electricity.billing.system;

import electricity.billing.system.dao.BillDAO;
import electricity.billing.system.dao.CustomerDAO;
import electricity.billing.system.model.BillRecord;
import electricity.billing.system.ui.UiTheme;
import electricity.billing.system.util.BackgroundTask;
import electricity.billing.system.util.MoneyUtil;
import electricity.billing.system.util.TableModelBuilder;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;

public class Project extends JFrame {

    private static final String[] BILL_COLUMNS = {"Meter No", "Month", "Units (kWh)", "Total Bill", "Status"};

    private final String atype;
    private final String meter;
    private final boolean isAdmin;

    private final JLabel kpi1Val = new JLabel("...");
    private final JLabel kpi2Val = new JLabel("...");
    private final JLabel kpi3Val = new JLabel("...");
    private final JLabel kpi4Val = new JLabel("...");
    private final JTable billsTable = new JTable();
    private final JTextField searchField = new JTextField(18);
    private TableRowSorter<TableModel> sorter;

    public Project(String atype, String meter) {
        super("Electricity Billing System — " + ("Admin".equalsIgnoreCase(atype) ? "Admin Console" : "Customer Portal"));
        UiTheme.install();
        this.atype = atype == null ? "Customer" : atype;
        this.meter = meter == null ? "" : meter;
        this.isAdmin = "Admin".equalsIgnoreCase(this.atype);

        setSize(1220, 760);
        setMinimumSize(new Dimension(1020, 640));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(buildSidebar(), BorderLayout.WEST);
        add(buildMainArea(), BorderLayout.CENTER);

        loadDashboardData();
        setVisible(true);
    }

    private JPanel buildSidebar() {
        JPanel side = new JPanel(new BorderLayout());
        side.setPreferredSize(new Dimension(240, 0));
        side.setBackground(UiTheme.SIDEBAR);
        side.setBorder(new EmptyBorder(20, 14, 18, 14));

        // Brand
        JLabel brand = new JLabel("  EBS Desktop", UiTheme.icon("bolt", 22, new Color(56, 189, 248)), SwingConstants.LEFT);
        brand.setFont(new Font("Segoe UI", Font.BOLD, 17));
        brand.setForeground(Color.WHITE);
        brand.setBorder(new EmptyBorder(4, 8, 18, 8));
        side.add(brand, BorderLayout.NORTH);

        // Nav list
        JPanel nav = new JPanel();
        nav.setOpaque(false);
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));

        nav.add(navSection("WORKSPACE"));
        nav.add(navButton("Overview Dashboard", "home", true, this::loadDashboardData));

        if (isAdmin) {
            nav.add(navSection("MANAGEMENT"));
            nav.add(navButton("New Customer", "userPlus", false, NewCustomer::new));
            nav.add(navButton("Customer Details", "users", false, CustomerDetails::new));
            nav.add(navButton("Calculate Bill", "calc", false, CalculateBill::new));
            nav.add(navButton("Deposit & Bills", "bill", false, DepositDetails::new));
            nav.add(navSection("REPORTS & AUDIT"));
            nav.add(navButton("Bill Receipt", "receipt", false, () -> new GenerateBill("")));
            nav.add(navButton("Payment History", "history", false, () -> new PaymentHistory(atype, meter)));
        } else {
            nav.add(navSection("MY ACCOUNT"));
            nav.add(navButton("Pay Bill (OTP)", "card", false, () -> new PayBill(meter)));
            nav.add(navButton("Bill History", "bill", false, () -> new BillDetails(meter)));
            nav.add(navButton("Bill Receipt", "receipt", false, () -> new GenerateBill(meter)));
            nav.add(navButton("Payment History", "history", false, () -> new PaymentHistory(atype, meter)));
            nav.add(navSection("PROFILE"));
            nav.add(navButton("View Information", "user", false, () -> new ViewInformation(meter)));
            nav.add(navButton("Update Information", "users", false, () -> new UpdateInformation(meter)));
        }

        nav.add(navSection("UTILITIES"));
        nav.add(navButton("Calculator", "calc", false, () -> launchTool("calc.exe")));
        nav.add(navButton("Notepad", "receipt", false, () -> launchTool("notepad.exe")));

        JScrollPane navScroll = new JScrollPane(nav);
        navScroll.setBorder(null);
        navScroll.setOpaque(false);
        navScroll.getViewport().setOpaque(false);
        side.add(navScroll, BorderLayout.CENTER);

        // Footer
        JPanel foot = new JPanel();
        foot.setOpaque(false);
        foot.setLayout(new BoxLayout(foot, BoxLayout.Y_AXIS));
        foot.setBorder(new EmptyBorder(14, 4, 0, 4));

        JLabel roleLbl = new JLabel(isAdmin ? "System Administrator" : "Customer • Meter " + meter);
        roleLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        roleLbl.setForeground(new Color(226, 232, 240));
        roleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        foot.add(roleLbl);
        foot.add(Box.createVerticalStrut(10));

        JButton logoutBtn = new JButton("Sign Out", UiTheme.icon("logout", 15, Color.WHITE));
        logoutBtn.setFont(UiTheme.FONT_BOLD);
        logoutBtn.setBackground(UiTheme.SIDEBAR_HOVER);
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        logoutBtn.addActionListener(e -> {
            dispose();
            new Login();
        });
        foot.add(logoutBtn);
        side.add(foot, BorderLayout.SOUTH);

        return side;
    }

    private JLabel navSection(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 10));
        l.setForeground(new Color(100, 116, 139));
        l.setBorder(new EmptyBorder(14, 10, 6, 8));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JButton navButton(String label, String iconName, boolean active, Runnable action) {
        JButton b = new JButton("  " + label, UiTheme.icon(iconName, 16, active ? Color.WHITE : new Color(148, 163, 184)));
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setFont(active ? UiTheme.FONT_BOLD : UiTheme.FONT_BODY);
        b.setForeground(active ? Color.WHITE : new Color(203, 213, 225));
        b.setBackground(active ? UiTheme.PRIMARY : UiTheme.SIDEBAR);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        b.setBorder(new EmptyBorder(8, 12, 8, 12));
        if (!active) {
            b.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseEntered(java.awt.event.MouseEvent e) { b.setBackground(UiTheme.SIDEBAR_HOVER); b.setForeground(Color.WHITE); }
                @Override public void mouseExited(java.awt.event.MouseEvent e) { b.setBackground(UiTheme.SIDEBAR); b.setForeground(new Color(203, 213, 225)); }
            });
        }
        b.addActionListener(e -> action.run());
        return b;
    }

    private JPanel buildMainArea() {
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(UiTheme.BG);

        // Top Bar
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(UiTheme.SURFACE);
        top.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.LINE),
                new EmptyBorder(14, 24, 14, 24)));

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        JLabel h1 = new JLabel(isAdmin ? "Admin Overview Dashboard" : "Customer Billing Overview");
        h1.setFont(UiTheme.FONT_TITLE);
        h1.setForeground(UiTheme.INK);
        JLabel sub = new JLabel("FlatLaf Desktop Console  •  MySQL  •  BCrypt & Verified Payments");
        sub.setFont(UiTheme.FONT_SUBTITLE);
        sub.setForeground(UiTheme.MUTED);
        titleBox.add(h1);
        titleBox.add(sub);
        top.add(titleBox, BorderLayout.WEST);

        JButton btnRefresh = UiTheme.secondaryButton("Refresh Data");
        btnRefresh.setIcon(UiTheme.icon("refresh", 14, new Color(51, 65, 85)));
        btnRefresh.addActionListener(e -> loadDashboardData());
        top.add(btnRefresh, BorderLayout.EAST);
        wrap.add(top, BorderLayout.NORTH);

        // Main Content
        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setBackground(UiTheme.BG);
        content.setBorder(new EmptyBorder(20, 24, 24, 24));

        // Top stack: KPIs + Quick Actions
        JPanel topStack = new JPanel();
        topStack.setOpaque(false);
        topStack.setLayout(new BoxLayout(topStack, BoxLayout.Y_AXIS));

        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiGrid.setOpaque(false);
        kpiGrid.add(UiTheme.kpiCard(isAdmin ? "Customers" : "Meter Number", kpi1Val, "users", UiTheme.PRIMARY_SOFT, UiTheme.PRIMARY));
        kpiGrid.add(UiTheme.kpiCard("Total Billed", kpi2Val, "bill", UiTheme.INDIGO_SOFT, UiTheme.INDIGO));
        kpiGrid.add(UiTheme.kpiCard("Collected (Paid)", kpi3Val, "check", UiTheme.OK_BG, UiTheme.OK));
        kpiGrid.add(UiTheme.kpiCard("Unpaid Bills", kpi4Val, "alert", UiTheme.WARN_BG, UiTheme.WARN));
        topStack.add(kpiGrid);
        topStack.add(Box.createVerticalStrut(16));

        JPanel quickBar = UiTheme.cardPanel();
        quickBar.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));
        JLabel qLbl = new JLabel("Quick Actions:");
        qLbl.setFont(UiTheme.FONT_BOLD);
        qLbl.setForeground(UiTheme.MUTED);
        quickBar.add(qLbl);

        if (isAdmin) {
            JButton b1 = UiTheme.primaryButton("+ New Customer");
            b1.addActionListener(e -> new NewCustomer());
            JButton b2 = UiTheme.darkButton("Calculate Bill");
            b2.addActionListener(e -> new CalculateBill());
            JButton b3 = UiTheme.successButton("Print Bill Receipt");
            b3.addActionListener(e -> new GenerateBill(""));
            JButton b4 = UiTheme.secondaryButton("Payment Audit Log");
            b4.addActionListener(e -> new PaymentHistory(atype, meter));
            quickBar.add(b1); quickBar.add(b2); quickBar.add(b3); quickBar.add(b4);
        } else {
            JButton b1 = UiTheme.successButton("Pay Bill (OTP)");
            b1.addActionListener(e -> new PayBill(meter));
            JButton b2 = UiTheme.primaryButton("Print Bill Receipt");
            b2.addActionListener(e -> new GenerateBill(meter));
            JButton b3 = UiTheme.secondaryButton("Payment History");
            b3.addActionListener(e -> new PaymentHistory(atype, meter));
            quickBar.add(b1); quickBar.add(b2); quickBar.add(b3);
        }
        topStack.add(quickBar);
        content.add(topStack, BorderLayout.NORTH);

        // Bills Table Card
        JPanel tableCard = UiTheme.cardPanel();
        tableCard.setLayout(new BorderLayout(0, 12));

        JPanel tableHead = new JPanel(new BorderLayout(10, 0));
        tableHead.setOpaque(false);
        JLabel tTitle = new JLabel(isAdmin ? "Recent Electricity Bills" : "My Electricity Bills");
        tTitle.setFont(UiTheme.FONT_SECTION);
        tTitle.setForeground(UiTheme.INK);
        tableHead.add(tTitle, BorderLayout.WEST);

        JPanel searchWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchWrap.setOpaque(false);
        UiTheme.placeholder(searchField, "Filter by meter, month, status...");
        searchField.setPreferredSize(new Dimension(220, 32));
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { applyFilter(); }
            @Override public void removeUpdate(DocumentEvent e) { applyFilter(); }
            @Override public void changedUpdate(DocumentEvent e) { applyFilter(); }
        });
        JButton openReceiptBtn = UiTheme.darkButton("Open Receipt");
        openReceiptBtn.addActionListener(e -> new GenerateBill(isAdmin ? "" : meter));
        searchWrap.add(searchField);
        searchWrap.add(openReceiptBtn);
        tableHead.add(searchWrap, BorderLayout.EAST);
        tableCard.add(tableHead, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(billsTable);
        scroll.setBorder(BorderFactory.createLineBorder(UiTheme.LINE));
        tableCard.add(scroll, BorderLayout.CENTER);
        content.add(tableCard, BorderLayout.CENTER);

        wrap.add(content, BorderLayout.CENTER);
        return wrap;
    }

    private void loadDashboardData() {
        BackgroundTask.run(this, () -> {
            List<BillRecord> bills = isAdmin ? new BillDAO().findAll() : new BillDAO().findByMeter(meter);
            int custCount = isAdmin ? new CustomerDAO().getAllMeterNumbers().size() : 1;
            return new DashboardSnapshot(custCount, bills);
        }, snap -> {
            BigDecimal billed = BigDecimal.ZERO;
            BigDecimal paid = BigDecimal.ZERO;
            long unpaid = 0;
            for (BillRecord b : snap.bills) {
                BigDecimal amt = b.getTotalBill() == null ? BigDecimal.ZERO : b.getTotalBill();
                billed = billed.add(amt);
                if (b.isPaid()) paid = paid.add(amt);
                else unpaid++;
            }
            kpi1Val.setText(isAdmin ? String.valueOf(snap.customerCount) : meter);
            kpi2Val.setText(MoneyUtil.format(billed));
            kpi3Val.setText(MoneyUtil.format(paid));
            kpi4Val.setText(String.valueOf(unpaid));

            TableModel model = TableModelBuilder.build(BILL_COLUMNS, snap.bills, b -> new Object[] {
                    b.getMeterNo(), b.getMonth(), b.getUnits(),
                    MoneyUtil.format(b.getTotalBill()), b.getStatus()
            });
            billsTable.setModel(model);
            UiTheme.styleTable(billsTable, 4);
            sorter = new TableRowSorter<>(model);
            billsTable.setRowSorter(sorter);
            applyFilter();
        });
    }

    private void applyFilter() {
        if (sorter == null) return;
        String q = searchField.getText().trim();
        sorter.setRowFilter(q.isEmpty() ? null : RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(q)));
    }

    private void launchTool(String exe) {
        try {
            new ProcessBuilder(exe).start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private record DashboardSnapshot(int customerCount, List<BillRecord> bills) {}

    public static void main(String[] args) {
        UiTheme.install();
        SwingUtilities.invokeLater(() -> new Project("Admin", ""));
    }
}