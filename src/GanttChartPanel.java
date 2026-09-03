import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Draws a color-coded Gantt chart from a list of {@link ExecutionSegment}s.
 * Works for both non-preemptive algorithms (one segment per process) and
 * preemptive ones (several segments per process, e.g. Round Robin).
 * Each process gets a stable color the first time it appears, shown in
 * an on-screen legend.
 */
public class GanttChartPanel extends JPanel {

    private static final int MARGIN_LEFT = 20;
    private static final int MARGIN_RIGHT = 20;
    private static final int BAR_Y = 34;
    private static final int BAR_HEIGHT = 56;

    private List<ExecutionSegment> segments;
    private final Map<String, Color> pidColors = new LinkedHashMap<>();

    public GanttChartPanel() {
        setOpaque(false);
    }

    public void setSegments(List<ExecutionSegment> segments) {
        this.segments = segments;
        pidColors.clear();
        if (segments != null) {
            int i = 0;
            for (ExecutionSegment s : segments) {
                if (!pidColors.containsKey(s.getPid())) {
                    pidColors.put(s.getPid(), Theme.PROCESS_PALETTE[i % Theme.PROCESS_PALETTE.length]);
                    i++;
                }
            }
        }
        revalidate();
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        int legendRows = pidColors.isEmpty() ? 1 : (pidColors.size() + 5) / 6;
        return new Dimension(800, BAR_Y + BAR_HEIGHT + 40 + legendRows * 22 + 10);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (segments == null || segments.isEmpty()) {
            g2.setColor(Theme.TEXT_MUTED);
            g2.setFont(Theme.FONT_BODY);
            g2.drawString("Run a scheduling algorithm to see the Gantt chart here.", MARGIN_LEFT, 40);
            return;
        }

        int totalTime = segments.get(segments.size() - 1).getEnd();
        int chartWidth = Math.max(getWidth() - MARGIN_LEFT - MARGIN_RIGHT, 200);
        double scale = chartWidth / (double) Math.max(totalTime, 1);

        int x = MARGIN_LEFT;
        int y = BAR_Y;
        int cursor = 0;

        g2.setFont(Theme.FONT_BODY.deriveFont(Font.BOLD, 12f));

        for (ExecutionSegment seg : segments) {
            // idle gap before this segment
            if (seg.getStart() > cursor) {
                int idleWidth = (int) Math.round((seg.getStart() - cursor) * scale);
                g2.setColor(Theme.IDLE_COLOR);
                g2.fillRoundRect(x, y, idleWidth, BAR_HEIGHT, 8, 8);
                x += idleWidth;
                cursor = seg.getStart();
            }

            int width = Math.max((int) Math.round(seg.getDuration() * scale), 3);
            Color color = pidColors.get(seg.getPid());

            g2.setColor(color);
            g2.fillRoundRect(x, y, width, BAR_HEIGHT, 10, 10);

            // Subtle glow border
            g2.setColor(color.brighter());
            g2.drawRoundRect(x, y, width, BAR_HEIGHT, 10, 10);

            // Label, only if there's room
            FontMetrics fm = g2.getFontMetrics();
            String label = seg.getPid();
            int labelWidth = fm.stringWidth(label);
            if (width > labelWidth + 6) {
                g2.setColor(Color.BLACK);
                int labelX = x + (width - labelWidth) / 2;
                g2.drawString(label, labelX, y + BAR_HEIGHT / 2 + fm.getAscent() / 2 - 2);
            }

            // Time tick below segment start
            g2.setColor(Theme.TEXT_SECONDARY);
            g2.setFont(Theme.FONT_LABEL);
            g2.drawString(String.valueOf(seg.getStart()), x, y + BAR_HEIGHT + 16);
            g2.setFont(Theme.FONT_BODY.deriveFont(Font.BOLD, 12f));

            x += width;
            cursor = seg.getEnd();
        }

        g2.setColor(Theme.TEXT_SECONDARY);
        g2.setFont(Theme.FONT_LABEL);
        g2.drawString(String.valueOf(cursor), x, y + BAR_HEIGHT + 16);

        drawLegend(g2, y + BAR_HEIGHT + 34);
    }

    private void drawLegend(Graphics2D g2, int startY) {
        int x = MARGIN_LEFT;
        int y = startY;
        int swatch = 12;
        g2.setFont(Theme.FONT_LABEL);
        FontMetrics fm = g2.getFontMetrics();

        for (Map.Entry<String, Color> entry : pidColors.entrySet()) {
            String label = entry.getKey();
            int entryWidth = swatch + 6 + fm.stringWidth(label) + 22;

            if (x + entryWidth > getWidth() - MARGIN_RIGHT) {
                x = MARGIN_LEFT;
                y += 22;
            }

            g2.setColor(entry.getValue());
            g2.fillRoundRect(x, y - swatch + 2, swatch, swatch, 4, 4);
            g2.setColor(Theme.TEXT_SECONDARY);
            g2.drawString(label, x + swatch + 6, y + 2);

            x += entryWidth;
        }
    }
}
