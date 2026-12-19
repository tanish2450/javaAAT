package library.ui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.plaf.FontUIResource;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.Collections;
import java.util.Map;
import java.util.function.IntPredicate;

/** Colours, fonts and small factory methods so every screen looks the same. */
public final class UiKit {
    private UiKit() {}

    public static final Color ACCENT = new Color(0x1F5FA8);
    public static final Color ACCENT_DARK = new Color(0x184C88);
    public static final Color BG = new Color(0xF2F4F8);
    public static final Color CARD = Color.WHITE;
    public static final Color BORDER = new Color(0xDCE1E8);
    public static final Color TEXT = new Color(0x1D2433);
    public static final Color MUTED = new Color(0x5F6878);
    public static final Color SUCCESS = new Color(0x2E7D32);
    public static final Color DANGER = new Color(0xC62828);
    public static final Color STRIPE = new Color(0xF7F9FC);
    public static final Color SELECT = new Color(0xDBE7F6);
    public static final Color OVERDUE_ROW = new Color(0xFDEDED);

    public static final Font BASE = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font BOLD = BASE.deriveFont(Font.BOLD);
    public static final Font SMALL_BOLD = BASE.deriveFont(Font.BOLD, 11.5f);
    public static final Font HEADING = BASE.deriveFont(Font.BOLD, 15f);

    public enum Kind { PRIMARY, SECONDARY, DANGER }

    /** Native look and feel plus one font everywhere. Call once before creating any window. */
    public static void install() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // the default look and feel is fine too
        }
        for (Object key : Collections.list(UIManager.getDefaults().keys())) {
            if (UIManager.get(key) instanceof Font) UIManager.put(key, new FontUIResource(BASE));
        }
    }

    /** Flat, rounded button. */
    public static JButton button(String text, Kind kind) {
        Color fill = switch (kind) { case PRIMARY -> ACCENT; case DANGER -> DANGER; case SECONDARY -> CARD; };
        Color hover = switch (kind) { case PRIMARY -> ACCENT_DARK; case DANGER -> new Color(0xA82020); case SECONDARY -> new Color(0xEEF2F7); };
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c = getModel().isPressed() ? hover.darker() : getModel().isRollover() ? hover : fill;
                g2.setColor(c);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                if (kind == Kind.SECONDARY) {
                    g2.setColor(BORDER);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setOpaque(false);
        b.setRolloverEnabled(true);
        b.setForeground(kind == Kind.SECONDARY ? TEXT : Color.WHITE);
        b.setFont(BOLD);
        b.setBorder(new EmptyBorder(8, 16, 8, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /** Text field with padding, a blue border on focus and grey hint text while empty. */
    public static JTextField field(String hint) {
        Border normal = new CompoundBorder(new LineBorder(BORDER, 1, true), new EmptyBorder(6, 9, 6, 9));
        Border focused = new CompoundBorder(new LineBorder(ACCENT, 1, true), new EmptyBorder(6, 9, 6, 9));
        JTextField f = new JTextField() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && hint != null) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(new Color(0xA0A7B3));
                    Insets in = getInsets();
                    g2.drawString(hint, in.left, in.top + g2.getFontMetrics().getAscent());
                    g2.dispose();
                }
            }
        };
        f.setBorder(normal);
        f.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { f.setBorder(focused); }
            @Override public void focusLost(FocusEvent e) { f.setBorder(normal); }
        });
        return f;
    }

    public static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(SMALL_BOLD);
        l.setForeground(MUTED);
        return l;
    }

    public static JLabel muted(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(MUTED);
        return l;
    }

    /** White rounded card with an optional heading. */
    public static JPanel card(String title, JComponent body) {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(CARD);
        p.setBorder(new CompoundBorder(new LineBorder(BORDER, 1, true), new EmptyBorder(14, 16, 16, 16)));
        if (title != null) {
            JLabel h = new JLabel(title);
            h.setFont(HEADING);
            h.setForeground(TEXT);
            p.add(h, BorderLayout.NORTH);
        }
        p.add(body, BorderLayout.CENTER);
        return p;
    }

    public static JPanel clear(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        return p;
    }

    /** Vertical form: small label above each field. */
    public static JPanel form(String[] labels, JComponent[] fields) {
        JPanel p = clear(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        for (int i = 0; i < labels.length; i++) {
            c.insets = new Insets(i == 0 ? 0 : 10, 0, 4, 0);
            p.add(label(labels[i]), c);
            c.insets = new Insets(0, 0, 0, 0);
            p.add(fields[i], c);
        }
        return p;
    }

    /** Buttons in a grid of two columns, equal width. */
    public static JPanel buttonGrid(JButton... buttons) {
        JPanel p = clear(new GridLayout(0, 2, 8, 8));
        for (JButton b : buttons) p.add(b);
        return p;
    }

    public static JScrollPane scroll(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(new LineBorder(BORDER, 1));
        sp.getViewport().setBackground(CARD);
        return sp;
    }

    /** Taller rows, light grid, striped background, styled header. highlight marks rows to tint red. */
    public static void styleTable(JTable t, IntPredicate highlight) {
        t.setRowHeight(30);
        t.setShowVerticalLines(false);
        t.setGridColor(new Color(0xECEFF3));
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setSelectionBackground(SELECT);
        t.setSelectionForeground(TEXT);
        t.setFillsViewportHeight(true);
        t.setBackground(CARD);
        t.setDefaultRenderer(Object.class, new CellRenderer(highlight));

        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(0, 34));
        h.setDefaultRenderer((table, value, sel, foc, row, col) -> {
            JLabel l = new JLabel(String.valueOf(value));
            l.setFont(SMALL_BOLD);
            l.setForeground(MUTED);
            l.setOpaque(true);
            l.setBackground(new Color(0xEEF2F7));
            l.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, BORDER), new EmptyBorder(0, 10, 0, 10)));
            return l;
        });
    }

    /** Background for a row: selected, highlighted (overdue), or striped. */
    static Color rowBackground(JTable t, int row, boolean selected, IntPredicate highlight) {
        if (selected) return SELECT;
        if (highlight != null && highlight.test(t.convertRowIndexToModel(row))) return OVERDUE_ROW;
        return row % 2 == 0 ? CARD : STRIPE;
    }

    static class CellRenderer extends DefaultTableCellRenderer {
        private final IntPredicate highlight;
        CellRenderer(IntPredicate highlight) { this.highlight = highlight; }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, false, row, col);
            setBorder(new EmptyBorder(0, 10, 0, 10));
            setForeground(TEXT);
            setFont(BASE);
            setBackground(rowBackground(t, row, sel, highlight));
            return this;
        }
    }

    /** Draws the cell value as a coloured pill, e.g. ISSUED / RETURNED / OVERDUE. */
    public static class BadgeRenderer extends DefaultTableCellRenderer {
        private static final Map<String, Color[]> COLORS = Map.of(
                "ISSUED", new Color[]{new Color(0xE3EDFA), ACCENT},
                "RETURNED", new Color[]{new Color(0xE6F4EA), SUCCESS},
                "OVERDUE", new Color[]{new Color(0xFBDADA), DANGER},
                "STUDENT", new Color[]{new Color(0xECEBFD), new Color(0x4F46B8)},
                "FACULTY", new Color[]{new Color(0xFFF1DE), new Color(0xA85A00)});
        private final IntPredicate highlight;
        private Color pill = Color.LIGHT_GRAY, rowBg = CARD;

        public BadgeRenderer(IntPredicate highlight) { this.highlight = highlight; }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, false, row, col);
            Color[] c = COLORS.getOrDefault(String.valueOf(v), new Color[]{new Color(0xEEEEEE), TEXT});
            pill = c[0];
            setForeground(c[1]);
            setFont(SMALL_BOLD);
            setBorder(new EmptyBorder(0, 18, 0, 10));
            rowBg = rowBackground(t, row, sel, highlight);
            setOpaque(false);
            return this;
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(rowBg);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = g2.getFontMetrics(getFont()).stringWidth(getText()) + 18;
            int h = 20;
            g2.setColor(pill);
            g2.fillRoundRect(9, (getHeight() - h) / 2, w, h, h, h);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
