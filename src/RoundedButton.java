import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** A flat, pill-shaped button that highlights on hover — no default Swing chrome. */
public class RoundedButton extends JButton {
    private final Color base;
    private Color current;

    public RoundedButton(String text, Color base, Color fg) {
        super(text);
        this.base = base;
        this.current = base;
        setForeground(fg);
        setFont(Theme.FONT_BODY.deriveFont(Font.BOLD, 13f));
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));

        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { current = base.brighter(); repaint(); }
            @Override public void mouseExited(MouseEvent e) { current = base; repaint(); }
            @Override public void mousePressed(MouseEvent e) { current = base.darker(); repaint(); }
            @Override public void mouseReleased(MouseEvent e) { current = base.brighter(); repaint(); }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(isEnabled() ? current : current.darker().darker());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
        g2.dispose();
        super.paintComponent(g);
    }
}
