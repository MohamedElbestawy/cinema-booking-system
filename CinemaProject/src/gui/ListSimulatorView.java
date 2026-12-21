package gui;

import core.BookingNode;
import core.CinemaHall;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.util.ArrayList;
import java.util.List;

/**
 * محاكاة القائمة المرتبطة: العقد بترتيبها وأسهم بينها،
 * والسطر بيكمل اللي بعده بسهم واضح. لو مفيش مكان بتتسكرول.
 */
public class ListSimulatorView extends JComponent {

    private static final long serialVersionUID = 1L;

    private static final int NODE_H = 26;
    private static final int GAP_Y = 18;   // مكان السهم اللي بيلف للسطر اللي بعده
    private static final int GAP_X = 22;
    private static final int HEAD = 22;
    private static final int PAD = 6;
    private static final int NULL_W = 30;  // مكان كلمة null في آخر العقد
    private static final int STUB = 12;    // طول الخرطوش اللي بيخرج من آخر عقدة
    private static final int MAX_PER_LINE = 4;

    private final CinemaHall hall;
    private int lastWidth = -1;

    public ListSimulatorView(CinemaHall hall) {
        this.hall = hall;
        setOpaque(false);
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                if (getWidth() != lastWidth) {
                    lastWidth = getWidth();
                    revalidate();
                }
            }
        });
    }

    private List<BookingNode> nodes() {
        List<BookingNode> list = new ArrayList<BookingNode>();
        for (BookingNode node = hall.getBookings().getHead(); node != null; node = node.getNext()) {
            list.add(node);
        }
        return list;
    }

    private static String seatOf(BookingNode node) {
        return (node.getRow() + 1) + "-" + (node.getCol() + 1);
    }

    /** أوسع عقدة محتاجة كام عشان الاسم يبان كامل. */
    private int neededWidth() {
        FontMetrics nameFm = getFontMetrics(UiTheme.bold(10.5f));
        FontMetrics seatFm = getFontMetrics(UiTheme.font(9.5f));
        int need = 0;
        for (BookingNode node = hall.getBookings().getHead(); node != null; node = node.getNext()) {
            int w = nameFm.stringWidth(node.getCustomerName())
                    + seatFm.stringWidth(seatOf(node)) + 22;
            if (w > need) {
                need = w;
            }
        }
        return need;
    }

    /** كام عقدة في السطر: بس القد اللي يخلي الاسم كامل. */
    private int perLine(int width, int count) {
        if (count <= 0) {
            return 1;
        }
        int availW = width - PAD * 2 - NULL_W;
        int need = neededWidth();
        int per = Math.min(count, MAX_PER_LINE);
        while (per > 1 && (availW - (per - 1) * GAP_X) / per < need) {
            per--;
        }
        return Math.max(1, per);
    }

    private int nodeWidth(int width, int per) {
        int availW = width - PAD * 2 - NULL_W;
        int w = (availW - (per - 1) * GAP_X) / per;
        if (w > 200) {
            w = 200;
        }
        return Math.max(60, w);
    }

    /** ارتفاع كل العقد مع بعض، عشان السكرول يعرف هو محتاج قد إيه. */
    @Override
    public Dimension getPreferredSize() {
        int width = getWidth() > 0 ? getWidth() : 260;
        int count = nodes().size();
        int per = perLine(width, count);
        int lines = Math.max(1, (count + per - 1) / per);
        int h = PAD * 2 + HEAD + lines * NODE_H + (lines - 1) * GAP_Y;
        return new Dimension(260, h);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        List<BookingNode> nodes = nodes();
        if (nodes.isEmpty()) {
            Diagram3D.centerText(g2, "head = null   (empty list)", getWidth(), getHeight());
            g2.dispose();
            return;
        }

        int count = nodes.size();
        int per = perLine(getWidth(), count);
        int nodeW = nodeWidth(getWidth(), per);
        int lines = (count + per - 1) / per;

        int top = PAD + HEAD;
        int firstX = PAD;

        // head: مرة واحدة، فوق أول عقدة
        g2.setFont(UiTheme.bold(9.5f));
        FontMetrics headMetrics = g2.getFontMetrics();
        g2.setColor(UiTheme.ACCENT);
        int headX = firstX + (nodeW - headMetrics.stringWidth("head")) / 2;
        g2.drawString("head", headX, top - 8);
        Diagram3D.arrow(g2, firstX + nodeW / 2.0, top - 6, firstX + nodeW / 2.0, top - 1,
                UiTheme.ACCENT);

        for (int i = 0; i < count; i++) {
            int line = i / per;
            int slot = i % per;
            int x = firstX + slot * (nodeW + GAP_X);
            int y = top + line * (NODE_H + GAP_Y);

            BookingNode node = nodes.get(i);
            Diagram3D.box(g2, x, y, nodeW, NODE_H, UiTheme.NODE, 3);

            // رقم الكرسي على اليمين، والاسم على الشمال
            String seat = seatOf(node);
            g2.setFont(UiTheme.font(9.5f));
            FontMetrics seatMetrics = g2.getFontMetrics();
            int seatW = seatMetrics.stringWidth(seat);
            g2.setColor(new Color(0xC6DAFF));
            g2.drawString(seat, x + nodeW - seatW - 6,
                    y + NODE_H / 2 + seatMetrics.getAscent() / 2 - 1);

            g2.setFont(UiTheme.bold(10.5f));
            FontMetrics nameMetrics = g2.getFontMetrics();
            String name = UiTheme.fit(node.getCustomerName(), nameMetrics, nodeW - seatW - 16);
            g2.setColor(UiTheme.TEXT);
            g2.drawString(name, x + 6, y + NODE_H / 2 + nameMetrics.getAscent() / 2 - 1);

            double ax = x + nodeW;
            double ay = y + NODE_H / 2.0;
            if (i == count - 1) {
                // آخر عقدة: السهم بيروح لـ null
                Diagram3D.arrow(g2, ax + 1, ay, ax + GAP_X - 8, ay, UiTheme.ACCENT);
                g2.setFont(UiTheme.font(9f));
                FontMetrics nullMetrics = g2.getFontMetrics();
                g2.setColor(UiTheme.TEXT_DIM);
                g2.drawString("null", (float) (ax + GAP_X - 6),
                        (float) (ay + nullMetrics.getAscent() / 2.0 - 1));
            } else if (slot < per - 1) {
                Diagram3D.arrow(g2, ax + 1, ay, x + nodeW + GAP_X - 3, ay, UiTheme.ACCENT);
            } else {
                wrapArrow(g2, ax, ay, y, firstX + nodeW / 2.0);
            }
        }
        g2.dispose();
    }

    /**
     * آخر عقدة في السطر: خرطوش بيخرج منها، ينزل، يرجع شمال،
     * وينزل بسهم جوه أول عقدة في السطر اللي بعده.
     */
    private void wrapArrow(Graphics2D g2, double ax, double ay, double y, double entryX) {
        double stubX = ax + STUB;
        double midY = y + NODE_H + GAP_Y / 2.0;
        double entryY = y + NODE_H + GAP_Y;

        g2.setColor(UiTheme.ACCENT);
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Line2D.Double(ax, ay, stubX, ay));
        g2.draw(new Line2D.Double(stubX, ay, stubX, midY));
        g2.draw(new Line2D.Double(stubX, midY, entryX, midY));
        g2.fill(new Ellipse2D.Double(ax - 2.5, ay - 2.5, 5, 5));
        Diagram3D.arrow(g2, entryX, midY, entryX, entryY - 1, UiTheme.ACCENT);
    }
}
