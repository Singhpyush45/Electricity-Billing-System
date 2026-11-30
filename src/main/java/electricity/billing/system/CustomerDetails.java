package electricity.billing.system;

import electricity.billing.system.dao.CustomerDAO;
import electricity.billing.system.model.Customer;
import electricity.billing.system.ui.UiTheme;
import electricity.billing.system.util.BackgroundTask;
import electricity.billing.system.util.MessageUtil;
import electricity.billing.system.util.TableModelBuilder;
import java.awt.*;
import java.awt.print.PrinterException;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;

public class CustomerDetails extends JFrame {

    private static final String[] COLUMNS = {
            "Meter No", "Customer Name", "Address", "City", "State", "Email", "Phone"
    };

    private final JTable table = new JTable();
    private final JTextField searchField = new JTextField(20);
    private TableRowSorter<TableModel> sorter;

    public CustomerDetails() {
        super("Registered Customers");
        UiTheme.install();

        setSize(1020, 580);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UiTheme.BG);

        add(UiTheme.headerBar("Customer Directory", "Search, review, or print all registered electricity consumers"), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setBackground(UiTheme.BG);
        body.setBorder(new EmptyBorder(16, 20, 16, 20));

        JPanel toolbar = UiTheme.cardPanel();
        toolbar.setLayout(new BorderLayout(10, 0));

        UiTheme.placeholder(searchField, "Search by name, meter, city, phone...");
        searchField.setPreferredSize(new Dimension(260, 34));
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { applyFilter(); }
            @Override public void removeUpdate(DocumentEvent e) { applyFilter(); }
            @Override public void changedUpdate(DocumentEvent e) { applyFilter(); }
        });
        toolbar.add(searchField, BorderLayout.WEST);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        JButton btnAdd = UiTheme.primaryButton("+ New Customer");
        btnAdd.addActionListener(e -> new NewCustomer());
        JButton btnRefresh = UiTheme.secondaryButton("Refresh");
        btnRefresh.addActionListener(e -> loadCustomers());
        JButton btnPrint = UiTheme.darkButton("Print");
        btnPrint.addActionListener(e -> {
            try { table.print(); } catch (PrinterException ex) { MessageUtil.showError(this, ex.getMessage()); }
        });
        btns.add(btnAdd); btns.add(btnRefresh); btns.add(btnPrint);
        toolbar.add(btns, BorderLayout.EAST);
        body.add(toolbar, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UiTheme.LINE));
        body.add(scroll, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        loadCustomers();
        setVisible(true);
    }

    private void loadCustomers() {
        BackgroundTask.run(this, () -> new CustomerDAO().findAll(), (List<Customer> list) -> {
            TableModel model = TableModelBuilder.build(COLUMNS, list, c -> new Object[] {
                    c.getMeterNo(), c.getName(), c.getAddress(),
                    c.getCity(), c.getState(), c.getEmail(), c.getPhone()
            });
            table.setModel(model);
            UiTheme.styleTable(table, -1);
            sorter = new TableRowSorter<>(model);
            table.setRowSorter(sorter);
            applyFilter();
        });
    }

    private void applyFilter() {
        if (sorter == null) return;
        String q = searchField.getText().trim();
        sorter.setRowFilter(q.isEmpty() ? null : RowFilter.regexFilter("(?i)" + Pattern.quote(q)));
    }

    public static void main(String[] args) {
        UiTheme.install();
        SwingUtilities.invokeLater(CustomerDetails::new);
    }
}