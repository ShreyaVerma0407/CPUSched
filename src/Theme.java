import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Central place for the app's dark color palette and small factory
 * methods for consistently-styled components. Keeping this separate
 * from SchedulerGUI keeps styling concerns out of the layout/logic code.
 */
public final class Theme {

    // ---- Palette ----
    public static final Color BG            = new Color(0x0F1115); // app background
    public static final Color CARD_BG       = new Color(0x1A1D24); // card / panel background
    public static final Color CARD_BORDER   = new Color(0x2A2E38);
    public static final Color HEADER_BG     = new Color(0x171A21);

    public static final Color TEXT_PRIMARY   = new Color(0xF1F3F8);
    public static final Color TEXT_SECONDARY = new Color(0x9AA3B2);
    public static final Color TEXT_MUTED     = new Color(0x6B7280);

    public static final Color ACCENT_INDIGO = new Color(0x6C7CFF);
    public static final Color ACCENT_GREEN  = new Color(0x2ED573);
    public static final Color ACCENT_RED    = new Color(0xFF5C7A);
    public static final Color ACCENT_AMBER  = new Color(0xFFB454);
    public static final Color ACCENT_CYAN   = new Color(0x3FD0E0);

    public static final Color FIELD_BG      = new Color(0x11141A);
    public static final Color FIELD_BORDER  = new Color(0x353A46);
    public static final Color ROW_ALT       = new Color(0x1F232C);
    public static final Color TABLE_GRID    = new Color(0x2A2E38);
    public static final Color IDLE_COLOR    = new Color(0x2A2E38);

    // Vibrant, high-contrast palette for Gantt chart / process blocks — pops on dark bg
    public static final Color[] PROCESS_PALETTE = {
        new Color(0x6C7CFF), // indigo
        new Color(0x2ED573), // green
        new Color(0xFFB454), // amber
        new Color(0xFF5C7A), // rose
        new Color(0x3FD0E0), // cyan
        new Color(0xC792EA), // violet
        new Color(0xFF8A5C), // orange
        new Color(0x62D6C4), // teal
        new Color(0xF6D860), // yellow
        new Color(0x82AAFF), // sky blue
    };

    public static final Font FONT_TITLE   = new Font("SansSerif", Font.BOLD, 24);
    public static final Font FONT_SUBTLE  = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_HEADING = new Font("SansSerif", Font.BOLD, 15);
    public static final Font FONT_LABEL   = new Font("SansSerif", Font.PLAIN, 11);
    public static final Font FONT_BODY    = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_MONO    = new Font("Monospaced", Font.PLAIN, 13);

    private Theme() { }

    /** A rounded-corner card container with the standard dark card styling. */
    public static RoundedPanel card(String heading) {
        RoundedPanel card = new RoundedPanel(16, CARD_BG, CARD_BORDER);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        if (heading != null) {
            JLabel label = new JLabel(heading);
            label.setFont(FONT_HEADING);
            label.setForeground(TEXT_PRIMARY);
            label.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.add(label);
            card.add(Box.createVerticalStrut(12));
        }
        return card;
    }

    /** A pill-shaped, flat, hover-friendly button in a given accent color. */
    public static RoundedButton button(String text, Color accent, Color fg) {
        return new RoundedButton(text, accent, fg);
    }

    public static JTextField textField(int columns) {
        JTextField field = new JTextField(columns);
        styleField(field);
        return field;
    }

    public static void styleField(JTextField field) {
        field.setBackground(FIELD_BG);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(TEXT_PRIMARY);
        field.setFont(FONT_BODY);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(FIELD_BORDER, 1, true),
            new EmptyBorder(6, 10, 6, 10)));
    }

    public static JComboBox<String> comboBox(String[] items) {
        JComboBox<String> box = new JComboBox<>(items);
        box.setBackground(FIELD_BG);
        box.setForeground(TEXT_PRIMARY);
        box.setFont(FONT_BODY);
        box.setFocusable(false);
        box.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(FIELD_BORDER, 1, true),
            new EmptyBorder(4, 8, 4, 8)));
        box.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                            boolean isSelected, boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                c.setBackground(isSelected ? ACCENT_INDIGO.darker() : CARD_BG);
                c.setForeground(TEXT_PRIMARY);
                setBorder(new EmptyBorder(6, 10, 6, 10));
                return c;
            }
        });
        return box;
    }

    public static JLabel mutedLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_LABEL);
        l.setForeground(TEXT_SECONDARY);
        return l;
    }
}
