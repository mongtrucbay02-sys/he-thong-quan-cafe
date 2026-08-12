package ui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

public class UITheme {

    // ── Màu chính ────────────────────────────────────────────────────
    public static final Color SIDEBAR_BG      = new Color(28, 37, 54);
    public static final Color SIDEBAR_HOVER   = new Color(42, 55, 79);
    public static final Color SIDEBAR_ACTIVE  = new Color(201, 109, 47);
    public static final Color ACCENT          = new Color(201, 109, 47);   // Nâu cafe
    public static final Color ACCENT_DARK     = new Color(160, 82, 30);
    public static final Color CONTENT_BG      = new Color(245, 246, 250);
    public static final Color CARD_BG         = Color.WHITE;
    public static final Color HEADER_BG       = new Color(255, 255, 255);
    public static final Color TEXT_PRIMARY    = new Color(30, 39, 55);
    public static final Color TEXT_SECONDARY  = new Color(110, 122, 143);
    public static final Color TEXT_WHITE      = Color.WHITE;
    public static final Color TABLE_HEADER_BG = new Color(52, 65, 90);
    public static final Color TABLE_ROW_ODD   = Color.WHITE;
    public static final Color TABLE_ROW_EVEN  = new Color(248, 249, 252);
    public static final Color TABLE_SELECT    = new Color(255, 237, 213);
    public static final Color SUCCESS         = new Color(39, 174, 96);
    public static final Color DANGER          = new Color(231, 76, 60);
    public static final Color WARNING         = new Color(243, 156, 18);
    public static final Color INFO            = new Color(52, 152, 219);
    public static final Color BORDER_COLOR    = new Color(220, 224, 235);
    public static final Color INPUT_BG        = new Color(250, 251, 253);

    // ── Font ─────────────────────────────────────────────────────────
    public static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD,  22);
    public static final Font FONT_HEADER  = new Font("Segoe UI", Font.BOLD,  15);
    public static final Font FONT_REGULAR = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL   = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_BOLD    = new Font("Segoe UI", Font.BOLD,  13);
    public static final Font FONT_SIDEBAR = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_NAV_TITLE = new Font("Segoe UI", Font.BOLD, 11);

    // ── Border ───────────────────────────────────────────────────────
    public static Border cardBorder() {
        return BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(16, 16, 16, 16));
    }

    public static Border inputBorder() {
        return BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(6, 10, 6, 10));
    }

    public static Border inputBorderFocus() {
        return BorderFactory.createCompoundBorder(
                new LineBorder(ACCENT, 2, true),
                new EmptyBorder(5, 9, 5, 9));
    }

    // ── Button Factory ───────────────────────────────────────────────
    public static JButton primaryButton(String text) {
        return styledBtn(text, ACCENT, TEXT_WHITE, ACCENT_DARK);
    }
    public static JButton successButton(String text) {
        return styledBtn(text, SUCCESS, TEXT_WHITE, new Color(30,140,75));
    }
    public static JButton dangerButton(String text) {
        return styledBtn(text, DANGER, TEXT_WHITE, new Color(185,55,45));
    }
    public static JButton infoButton(String text) {
        return styledBtn(text, INFO, TEXT_WHITE, new Color(35,125,185));
    }
    public static JButton outlineButton(String text) {
        JButton b = new JButton(text);
        b.setFont(FONT_BOLD); b.setFocusPainted(false); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBackground(Color.WHITE); b.setForeground(ACCENT);
        b.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(ACCENT,1,true), new EmptyBorder(7,18,7,18)));
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { b.setBackground(new Color(255,245,235)); }
            public void mouseExited(java.awt.event.MouseEvent e)  { b.setBackground(Color.WHITE); }
        });
        return b;
    }

    private static JButton styledBtn(String text, Color bg, Color fg, Color hoverBg) {
        JButton b = new JButton(text);
        b.setFont(FONT_BOLD); b.setFocusPainted(false); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBackground(bg); b.setForeground(fg); b.setOpaque(true); b.setBorderPainted(false);
        b.setBorder(new EmptyBorder(8, 18, 8, 18));
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { b.setBackground(hoverBg); }
            public void mouseExited(java.awt.event.MouseEvent e)  { b.setBackground(bg); }
        });
        return b;
    }

    // ── TextField ────────────────────────────────────────────────────
    public static JTextField styledField(int cols) {
        JTextField f = new JTextField(cols);
        f.setFont(FONT_REGULAR); f.setBackground(INPUT_BG);
        f.setBorder(inputBorder());
        f.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) { f.setBorder(inputBorderFocus()); }
            public void focusLost(java.awt.event.FocusEvent e)   { f.setBorder(inputBorder()); }
        });
        return f;
    }

    public static JPasswordField styledPassword(int cols) {
        JPasswordField f = new JPasswordField(cols);
        f.setFont(FONT_REGULAR); f.setBackground(INPUT_BG); f.setBorder(inputBorder());
        return f;
    }

    public static JComboBox<String> styledCombo(String[] items) {
        JComboBox<String> c = new JComboBox<>(items);
        c.setFont(FONT_REGULAR); c.setBackground(INPUT_BG); return c;
    }

    // ── Table ────────────────────────────────────────────────────────
    public static void styleTable(JTable table) {
        table.setFont(FONT_REGULAR);
        table.setRowHeight(34);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(235, 238, 245));
        table.setSelectionBackground(TABLE_SELECT);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFocusable(false);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setBackground(TABLE_HEADER_BG);
        header.setForeground(TEXT_WHITE);
        header.setPreferredSize(new Dimension(0, 40));
        header.setBorder(BorderFactory.createEmptyBorder());

        // ================== FIX HEADER ==================
        // Thêm renderer để tránh lỗi header bị ẩn / chỉ hiện khi hover
        header.setOpaque(true);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {

                JLabel lbl = new JLabel(value == null ? "" : value.toString());
                lbl.setOpaque(true);
                lbl.setBackground(TABLE_HEADER_BG);
                lbl.setForeground(TEXT_WHITE);
                lbl.setFont(FONT_BOLD);
                lbl.setBorder(new EmptyBorder(8, 10, 8, 10));
                return lbl;
            }
        });
        // ==============================================

        // Alternate row colors (GIỮ NGUYÊN)
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                                                           boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                setFont(FONT_REGULAR);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                if (sel) {
                    setBackground(TABLE_SELECT);
                    setForeground(TEXT_PRIMARY);
                } else {
                    setBackground(row % 2 == 0 ? TABLE_ROW_ODD : TABLE_ROW_EVEN);
                    setForeground(TEXT_PRIMARY);
                }
                return this;
            }
        });
    }
    // ── Label ────────────────────────────────────────────────────────
    public static JLabel titleLabel(String text) {
        JLabel l = new JLabel(text); l.setFont(FONT_TITLE); l.setForeground(TEXT_PRIMARY); return l;
    }
    public static JLabel headerLabel(String text) {
        JLabel l = new JLabel(text); l.setFont(FONT_HEADER); l.setForeground(TEXT_PRIMARY); return l;
    }
    public static JLabel regularLabel(String text) {
        JLabel l = new JLabel(text); l.setFont(FONT_REGULAR); l.setForeground(TEXT_PRIMARY); return l;
    }
    public static JLabel secondaryLabel(String text) {
        JLabel l = new JLabel(text); l.setFont(FONT_SMALL); l.setForeground(TEXT_SECONDARY); return l;
    }

    // ── Stat Card ────────────────────────────────────────────────────
    public static JPanel statCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(18, 20, 18, 20)));

        // Color strip top
        JPanel strip = new JPanel();
        strip.setBackground(color);
        strip.setPreferredSize(new Dimension(0, 4));

        JLabel valLabel = new JLabel(value);
        valLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        valLabel.setForeground(color);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(FONT_SMALL);
        titleLabel.setForeground(TEXT_SECONDARY);

        JPanel content = new JPanel(new GridLayout(2, 1, 0, 4));
        content.setBackground(CARD_BG);
        content.setBorder(new EmptyBorder(8, 0, 0, 0));
        content.add(valLabel);
        content.add(titleLabel);

        card.add(strip, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    // ── Section Panel ────────────────────────────────────────────────
    public static JPanel sectionPanel(String title) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(CARD_BG);
        p.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(0, 0, 0, 0)));
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(252, 253, 255));
        header.setBorder(new EmptyBorder(12, 16, 12, 16));
        JLabel lbl = new JLabel(title);
        lbl.setFont(FONT_HEADER); lbl.setForeground(TEXT_PRIMARY);
        header.add(lbl, BorderLayout.WEST);
        header.add(new JSeparator(), BorderLayout.SOUTH);
        p.add(header, BorderLayout.NORTH);
        return p;
    }
}
