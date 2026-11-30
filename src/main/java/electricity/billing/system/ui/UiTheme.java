package electricity.billing.system.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLightLaf;
import java.awt.*;
import java.awt.geom.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

public final class UiTheme {

    public static final Color BG = new Color(241, 245, 249);
    public static final Color SURFACE = Color.WHITE;
    public static final Color SIDEBAR = new Color(15, 23, 42);
    public static final Color SIDEBAR_HOVER = new Color(30, 41, 59);
    public static final Color INK = new Color(15, 23, 42);
    public static final Color MUTED = new Color(100, 116, 139);
    public static final Color LINE = new Color(226, 232, 240);
    public static final Color PRIMARY = new Color(37, 99, 235);
    public static final Color PRIMARY_SOFT = new Color(219, 234, 254);
    public static final Color INDIGO = new Color(67, 56, 202);
    public static final Color INDIGO_SOFT = new Color(224, 231, 255);
    public static final Color OK = new Color(21, 128, 61);
    public static final Color OK_BG = new Color(220, 252, 231);
    public static final Color WARN = new Color(180, 83, 9);
    public static final Color WARN_BG = new Color(254, 243, 199);
    public static final Color ERR = new Color(185, 28, 28);
    public static final Color ERR_BG = new Color(254, 226, 226);

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_SECTION = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL_CAPS = new Font("Segoe UI", Font.BOLD, 11);

    private static boolean installed = false;

    private UiTheme() {}

    public static void install() {
        if (installed) return;
        installed = true;
        try {
            UIManager.put("Button.arc", 10);
            UIManager.put("Component.arc", 10);
            UIManager.put("TextComponent.arc", 10);
            UIManager.put("ProgressBar.arc", 999);
            UIManager.put("ScrollBar.thumbArc", 999);
            UIManager.put("ScrollBar.width", 10);
            UIManager.put("Component.focusWidth", 1);
            UIManager.put("Component.accentColor", PRIMARY);
            UIManager.put("Table.showHorizontalLines", true);
            UIManager.put("Table.showVerticalLines", false);
            UIManager.put("Table.gridColor", LINE);
            UIManager.put("Table.selectionBackground", PRIMARY_SOFT);
            UIManager.put("Table.selectionForeground", INK);
            UIManager.put("defaultFont", FONT_BODY);
            FlatLightLaf.setup();
        } catch (Exception e) {
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception ignored) {}
        }
    }

    public static JButton primaryButton(String text) {
        return styledButton(text, PRIMARY, Color.WHITE);
    }

    public static JButton successButton(String text) {
        return styledButton(text, OK, Color.WHITE);
    }

    public static JButton dangerButton(String text) {
        return styledButton(text, ERR, Color.WHITE);
    }

    public static JButton darkButton(String text) {
        return styledButton(text, SIDEBAR, Color.WHITE);
    }

    public static JButton secondaryButton(String text) {
        JButton b = styledButton(text, new Color(241, 245, 249), new Color(51, 65, 85));
        b.setBorder(new CompoundBorder(new LineBorder(new Color(203, 213, 225), 1, true), new EmptyBorder(8, 14, 8, 14)));
        return b;
    }

    private static JButton styledButton(String text, Color bg, Color fg) {
        JButton b = new JButton(text);
        b.setFont(FONT_BOLD);
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(9, 16, 9, 16));
        return b;
    }

    public static void placeholder(JTextField field, String text) {
        field.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, text);
    }

    public static void enablePasswordReveal(JPasswordField field) {
        field.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true");
    }

    public static JPanel cardPanel() {
        JPanel p = new JPanel();
        p.setBackground(SURFACE);
        p.setBorder(new CompoundBorder(new LineBorder(LINE, 1, true), new EmptyBorder(18, 20, 18, 20)));
        return p;
    }

    public static JPanel headerBar(String title, String subtitle) {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(SIDEBAR);
        bar.setBorder(new EmptyBorder(16, 22, 16, 22));
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(title);
        t.setForeground(Color.WHITE);
        t.setFont(new Font("Segoe UI", Font.BOLD, 18));
        text.add(t);
        if (subtitle != null && !subtitle.isEmpty()) {
            JLabel s = new JLabel(subtitle);
            s.setForeground(new Color(148, 163, 184));
            s.setFont(FONT_SUBTITLE);
            s.setBorder(new EmptyBorder(2, 0, 0, 0));
            text.add(s);
        }
        bar.add(text, BorderLayout.WEST);
        return bar;
    }

    public static JPanel kpiCard(String label, JLabel valueLabel, String iconName, Color iconBg, Color iconFg) {
        JPanel card = cardPanel();
        card.setLayout(new BorderLayout(12, 0));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JLabel lbl = new JLabel(label.toUpperCase());
        lbl.setFont(FONT_SMALL_CAPS);
        lbl.setForeground(MUTED);
        left.add(lbl);
        left.add(Box.createVerticalStrut(6));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valueLabel.setForeground(INK);
        left.add(valueLabel);

        JPanel iconWrap = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(iconBg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
            }
        };
        iconWrap.setOpaque(false);
        iconWrap.setPreferredSize(new Dimension(44, 44));
        iconWrap.add(new JLabel(icon(iconName, 20, iconFg)));

        card.add(left, BorderLayout.CENTER);
        card.add(iconWrap, BorderLayout.EAST);
        return card;
    }

    public static void styleTable(JTable table, int statusColumnIndex) {
        table.setRowHeight(36);
        table.setFont(FONT_BODY);
        table.setForeground(INK);
        table.setBackground(SURFACE);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(LINE);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_SMALL_CAPS);
        header.setBackground(new Color(248, 250, 252));
        header.setForeground(MUTED);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 36));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer cellPad = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                l.setBorder(new EmptyBorder(0, 12, 0, 12));
                if (!sel) {
                    l.setBackground(r % 2 == 0 ? SURFACE : new Color(248, 250, 252));
                }
                return l;
            }
        };
        table.setDefaultRenderer(Object.class, cellPad);

        if (statusColumnIndex >= 0 && statusColumnIndex < table.getColumnCount()) {
            table.getColumnModel().getColumn(statusColumnIndex).setCellRenderer(new StatusBadgeRenderer());
        }
    }

    public static class StatusBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            String text = value == null ? "" : value.toString().trim();
            String upper = text.toUpperCase();
            Color fg = MUTED;
            Color bg = new Color(241, 245, 249);
            if ("PAID".equals(upper) || "VERIFIED".equals(upper)) {
                fg = OK; bg = OK_BG;
            } else if ("NOT PAID".equals(upper) || "PENDING".equals(upper)) {
                fg = WARN; bg = WARN_BG;
            } else if ("FAILED".equals(upper) || "CANCELLED".equals(upper)) {
                fg = ERR; bg = ERR_BG;
            }

            final Color badgeFg = fg;
            final Color badgeBg = bg;
            JPanel cell = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
            cell.setBackground(isSelected ? PRIMARY_SOFT : (row % 2 == 0 ? SURFACE : new Color(248, 250, 252)));

            JLabel pill = new JLabel(text) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(badgeBg);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            pill.setForeground(badgeFg);
            pill.setFont(new Font("Segoe UI", Font.BOLD, 11));
            pill.setBorder(new EmptyBorder(3, 10, 3, 10));
            cell.add(pill);
            return cell;
        }
    }

    public static Icon icon(String name, int size, Color color) {
        return new VectorIcon(name, size, color);
    }

    private static final class VectorIcon implements Icon {
        private final String name;
        private final int size;
        private final Color color;

        VectorIcon(String name, int size, Color color) {
            this.name = name;
            this.size = size;
            this.color = color;
        }

        @Override public int getIconWidth() { return size; }
        @Override public int getIconHeight() { return size; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.translate(x, y);
            double s = size / 24.0;
            g2.scale(s, s);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2.1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            switch (name) {
                case "bolt" -> {
                    Path2D p = new Path2D.Double();
                    p.moveTo(13, 2); p.lineTo(3, 14); p.lineTo(12, 14);
                    p.lineTo(11, 22); p.lineTo(21, 10); p.lineTo(12, 10); p.closePath();
                    g2.draw(p);
                }
                case "users" -> {
                    g2.draw(new Ellipse2D.Double(5, 4, 7, 7));
                    g2.draw(new Arc2D.Double(2, 14, 13, 10, 0, 180, Arc2D.OPEN));
                    g2.draw(new Ellipse2D.Double(14, 5, 5, 5));
                    g2.draw(new Arc2D.Double(14, 14, 8, 8, 0, 140, Arc2D.OPEN));
                }
                case "userPlus" -> {
                    g2.draw(new Ellipse2D.Double(5, 4, 8, 8));
                    g2.draw(new Arc2D.Double(2, 15, 14, 10, 0, 180, Arc2D.OPEN));
                    g2.draw(new Line2D.Double(19, 8, 19, 14));
                    g2.draw(new Line2D.Double(16, 11, 22, 11));
                }
                case "bill", "receipt" -> {
                    g2.draw(new RoundRectangle2D.Double(4, 2, 16, 20, 3, 3));
                    g2.draw(new Line2D.Double(8, 8, 16, 8));
                    g2.draw(new Line2D.Double(8, 12, 16, 12));
                    g2.draw(new Line2D.Double(8, 16, 13, 16));
                }
                case "calc" -> {
                    g2.draw(new RoundRectangle2D.Double(4, 2, 16, 20, 3, 3));
                    g2.draw(new Rectangle2D.Double(7, 5, 10, 4));
                    g2.draw(new Line2D.Double(8, 13, 10, 13));
                    g2.draw(new Line2D.Double(14, 13, 16, 13));
                    g2.draw(new Line2D.Double(8, 17, 10, 17));
                    g2.draw(new Line2D.Double(14, 17, 16, 17));
                }
                case "card", "history" -> {
                    g2.draw(new RoundRectangle2D.Double(2, 5, 20, 14, 3, 3));
                    g2.draw(new Line2D.Double(2, 10, 22, 10));
                    g2.draw(new Line2D.Double(6, 15, 11, 15));
                }
                case "check" -> {
                    Path2D p = new Path2D.Double();
                    p.moveTo(4, 13); p.lineTo(9, 18); p.lineTo(20, 6);
                    g2.draw(p);
                }
                case "alert" -> {
                    g2.draw(new Ellipse2D.Double(3, 3, 18, 18));
                    g2.draw(new Line2D.Double(12, 8, 12, 13));
                    g2.draw(new Line2D.Double(12, 16.5, 12, 16.6));
                }
                case "home" -> {
                    Path2D p = new Path2D.Double();
                    p.moveTo(3, 11); p.lineTo(12, 3); p.lineTo(21, 11);
                    g2.draw(p);
                    g2.draw(new Rectangle2D.Double(6, 11, 12, 9));
                }
                case "user" -> {
                    g2.draw(new Ellipse2D.Double(8, 4, 8, 8));
                    g2.draw(new Arc2D.Double(4, 15, 16, 10, 0, 180, Arc2D.OPEN));
                }
                case "logout" -> {
                    g2.draw(new Line2D.Double(9, 21, 5, 21));
                    g2.draw(new Line2D.Double(5, 21, 5, 3));
                    g2.draw(new Line2D.Double(5, 3, 9, 3));
                    g2.draw(new Line2D.Double(10, 12, 20, 12));
                    g2.draw(new Line2D.Double(16, 8, 20, 12));
                    g2.draw(new Line2D.Double(16, 16, 20, 12));
                }
                case "refresh" -> {
                    g2.draw(new Arc2D.Double(4, 4, 16, 16, 30, 290, Arc2D.OPEN));
                    g2.draw(new Line2D.Double(16, 3, 20, 7));
                    g2.draw(new Line2D.Double(20, 7, 15, 8));
                }
                case "print" -> {
                    g2.draw(new Rectangle2D.Double(6, 3, 12, 6));
                    g2.draw(new RoundRectangle2D.Double(3, 9, 18, 8, 2, 2));
                    g2.draw(new Rectangle2D.Double(6, 14, 12, 7));
                }
                default -> g2.draw(new Ellipse2D.Double(4, 4, 16, 16));
            }
            g2.dispose();
        }
    }
}