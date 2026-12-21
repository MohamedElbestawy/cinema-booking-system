package gui;

import core.CinemaHall;
import core.SeatQueue;
import javax.swing.*;
import java.awt.*;

/**
 * محاكاة الطابور: الأسماء بالترتيب، FRONT على أول واحد و REAR على آخر واحد.
 * لو الأسماء أكتر من المكان اللوحة بتتسكرول.
 */
public class QueueSimulatorView extends JComponent {

    private static final long serialVersionUID = 1L;

    private static final Color FRONT_COLOR = UiTheme.ACCENT;
    private static final Color REAR_COLOR = UiTheme.ACCENT;

    private static final int CARD_W = 92;
    private static final int CARD_H = 30;
    private static final int GAP = 8;
    private static final int HEADER = 18;
    private static final int ROW_H = CARD_H + 18;

    private final CinemaHall hall;

    public QueueSimulatorView(CinemaHall hall) {
        this.hall = hall;
        setOpaque(false);
    }

    private int perRow(int width) {
        return Math.max(1, (width - 12 + GAP) / (CARD_W + GAP));
    }

    @Override
    public Dimension getPreferredSize() {
        int count = hall.getWaitingQueue().size();
        int width = Math.max(getWidth(), 220);
        int rows = Math.max(1, (count + perRow(width) - 1) / perRow(width));
        return new Dimension(220, HEADER + rows * ROW_H + 8);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        SeatQueue queue = hall.getWaitingQueue();
        String[] items = queue.toArray();
        int count = items.length;
        int width = getWidth();
        int height = getHeight();
        int pad = 6;

        g2.setFont(UiTheme.font(9f));
        g2.setColor(UiTheme.TEXT_DIM);
        g2.drawString("front = " + queue.frontIndex() + "    rear = " + queue.rearIndex()
                + "    count = " + count + " / " + queue.capacity(), pad, 11);

        if (count == 0) {
            Diagram3D.centerText(g2, "empty queue", width, height);
            g2.dispose();
            return;
        }

        int perRow = perRow(width);
        int top = HEADER + 10;

        for (int i = 0; i < count; i++) {
            int row = i / perRow;
            int slot = i % perRow;
            int x = pad + slot * (CARD_W + GAP);
            int y = top + row * ROW_H;

            Diagram3D.box(g2, x, y, CARD_W, CARD_H, UiTheme.NODE, 3);

            g2.setFont(UiTheme.bold(9.5f));
            FontMetrics metrics = g2.getFontMetrics();
            g2.setColor(UiTheme.TEXT);
            g2.drawString(UiTheme.fit(items[i], metrics, CARD_W - 10), x + 5,
                    y + CARD_H / 2 + metrics.getAscent() / 2 - 1);

            // رقم الخانة في الطابور الدائري
            g2.setFont(UiTheme.font(8f));
            FontMetrics indexMetrics = g2.getFontMetrics();
            String index = String.valueOf((queue.frontIndex() + i) % queue.capacity());
            g2.setColor(UiTheme.TEXT_DIM);
            g2.drawString(index, x + (CARD_W - indexMetrics.stringWidth(index)) / 2, y + CARD_H + 12);
        }

        if (count == 1) {
            marker(g2, "FRONT = REAR", FRONT_COLOR, pad + CARD_W / 2, top - 5);
        } else {
            int lastX = pad + ((count - 1) % perRow) * (CARD_W + GAP);
            marker(g2, "FRONT", FRONT_COLOR, pad + CARD_W / 2, top - 5);
            marker(g2, "REAR", REAR_COLOR, lastX + CARD_W / 2, top - 5);
        }
        g2.dispose();
    }

    /** لافتة صغيرة فوق الصندوق. */
    private void marker(Graphics2D g2, String text, Color color, int centerX, int baseline) {
        g2.setFont(UiTheme.bold(8.5f));
        FontMetrics metrics = g2.getFontMetrics();
        g2.setColor(color);
        g2.drawString(text, centerX - metrics.stringWidth(text) / 2, baseline);
    }
}
