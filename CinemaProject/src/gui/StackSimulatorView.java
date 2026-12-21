package gui;

import core.CancelledBooking;
import core.CancelledStack;
import core.CinemaHall;
import javax.swing.*;
import java.awt.*;

/**
 * محاكاة المكدس: كل العناصر ظاهرة من فوق لتحت، TOP على آخر واحد اتلغى،
 * وتحتها آخر قيمة اتشالت. لو العناصر أكتر من المكان اللوحة بتتسكرول.
 */
public class StackSimulatorView extends JComponent {

    private static final long serialVersionUID = 1L;

    private static final Color TOP_COLOR = UiTheme.ACCENT;
    private static final Color POP_COLOR = UiTheme.OK;

    private static final int BOX_H = 24;
    private static final int GAP = 3;
    private static final int TOP_PAD = 6;

    private final CinemaHall hall;
    private final JLabel sizeLabel = new JLabel();
    private final JLabel poppedLabel = new JLabel();

    public StackSimulatorView(CinemaHall hall) {
        this.hall = hall;
        setOpaque(false);
        sizeLabel.setFont(UiTheme.font(9f));
        sizeLabel.setForeground(UiTheme.TEXT_DIM);
        poppedLabel.setFont(UiTheme.bold(9f));
        poppedLabel.setForeground(POP_COLOR);
        updateFooter();
    }

    /** سطر ثابت تحت اللوحة: المقاس وآخر قيمة طلعت. */
    public JComponent footer() {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.add(sizeLabel, BorderLayout.WEST);
        row.add(poppedLabel, BorderLayout.EAST);
        return row;
    }

    /** بيتنده بعد أي عملية عشان الأرقام تفضل صح. */
    public void updateFooter() {
        CancelledStack stack = hall.getCancelledStack();
        sizeLabel.setText("top = " + (stack.size() - 1) + "    size = " + stack.size()
                + " / " + stack.capacity());
    }

    /** بتتنده بعد أي pop عشان السطر يوضّح القيمة اللي طلعت. */
    public void setLastPopped(String text) {
        poppedLabel.setText(text == null ? "" : text);
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        int lines = Math.max(1, hall.getCancelledStack().size());
        return new Dimension(220, TOP_PAD + lines * BOX_H + (lines - 1) * GAP + TOP_PAD);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        CancelledStack stack = hall.getCancelledStack();
        int size = stack.size();
        int width = getWidth();
        int height = getHeight();
        int pad = 6;

        if (size == 0) {
            Diagram3D.centerText(g2, "empty stack", width, height);
            g2.dispose();
            return;
        }

        int left = pad + 30;
        int boxW = Math.max(40, width - left - pad - 12);

        for (int i = 0; i < size; i++) {
            int y = TOP_PAD + i * (BOX_H + GAP);
            CancelledBooking record = stack.peekAt(i + 1);
            Diagram3D.box(g2, left, y, boxW, BOX_H, UiTheme.NODE, 3);

            g2.setFont(UiTheme.bold(10f));
            FontMetrics nameMetrics = g2.getFontMetrics();
            g2.setColor(UiTheme.TEXT);
            String name = record == null ? "?" : record.getCustomerName();
            g2.drawString(UiTheme.fit(name, nameMetrics, boxW - 44), left + 5,
                    y + BOX_H / 2 + nameMetrics.getAscent() / 2 - 1);

            if (record != null) {
                String seat = (record.getRow() + 1) + "-" + (record.getCol() + 1);
                g2.setFont(UiTheme.font(9f));
                FontMetrics seatMetrics = g2.getFontMetrics();
                g2.setColor(UiTheme.TEXT_MUTED);
                g2.drawString(seat, left + boxW - seatMetrics.stringWidth(seat) - 5,
                        y + BOX_H / 2 + seatMetrics.getAscent() / 2 - 1);
            }
        }

        // TOP على أول صندوق
        int topY = TOP_PAD + BOX_H / 2;
        g2.setFont(UiTheme.bold(8.5f));
        FontMetrics metrics = g2.getFontMetrics();
        g2.setColor(TOP_COLOR);
        g2.drawString("TOP", pad, topY - 2);
        Diagram3D.arrow(g2, pad + metrics.stringWidth("TOP") + 2, topY, left - 2, topY, TOP_COLOR);
        g2.dispose();
    }
}
