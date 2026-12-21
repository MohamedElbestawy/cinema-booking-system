package gui;

import java.awt.*;
import java.awt.geom.Path2D;

/**
 * أدوات رسم الصناديق اللي ليها عمق (وش + جنب + ظل) والأسهم،
 * عشان أشكال المحاكاة تطلع زي رسومات المحاضرات مش مربعات مسطحة.
 */
public final class Diagram3D {

    public static final int DEPTH = 4;

    private Diagram3D() {
    }

    /** صندوق بعمق 4 بكسل. */
    public static void box(Graphics2D g2, int x, int y, int w, int h, Color fill) {
        box(g2, x, y, w, h, fill, DEPTH);
    }

    /** صندوق بعمق متغيّر: بنرسم الجوانب الأول وبعدين الوش الأمامي فوقهم. */
    public static void box(Graphics2D g2, int x, int y, int w, int h, Color fill, int depth) {
        if (w <= 0 || h <= 0) {
            return;
        }
        g2.setColor(new Color(0, 0, 0, 70));
        g2.fillRoundRect(x + 2, y + h - 1, w + depth, 5, 5, 5);

        Polygon right = new Polygon(
                new int[] {x + w, x + w + depth, x + w + depth, x + w},
                new int[] {y, y + depth, y + h + depth, y + h}, 4);
        g2.setColor(fill.darker().darker());
        g2.fillPolygon(right);

        Polygon bottom = new Polygon(
                new int[] {x, x + depth, x + w + depth, x + w},
                new int[] {y + h, y + h + depth, y + h + depth, y + h}, 4);
        g2.setColor(fill.darker());
        g2.fillPolygon(bottom);

        g2.setPaint(new GradientPaint(0, y, fill.brighter(), 0, y + h, fill));
        g2.fillRect(x, y, w, h);

        g2.setColor(new Color(255, 255, 255, 26));
        g2.fillRect(x + 1, y + 1, w - 2, Math.max(2, h / 3));

        g2.setColor(fill.brighter());
        g2.drawRect(x, y, w - 1, h - 1);
    }

    /** كلمة في نص المساحة، زي "empty queue". */
    public static void centerText(Graphics2D g2, String text, int width, int height) {
        g2.setFont(UiTheme.font(11));
        FontMetrics metrics = g2.getFontMetrics();
        g2.setColor(UiTheme.TEXT_DIM);
        g2.drawString(text, (width - metrics.stringWidth(text)) / 2,
                height / 2 + metrics.getAscent() / 2);
    }

    /** سهم من نقطة لنقطة، برأس مثلث في الآخر. */
    public static void arrow(Graphics2D g2, double x1, double y1, double x2, double y2,
            Color color) {
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new java.awt.geom.Line2D.Double(x1, y1, x2, y2));
        arrowHead(g2, x1, y1, x2, y2, color);
    }

    /** رأس سهم بس، لما نكون بنرسم خط متكسّر بنفسنا. */
    public static void arrowHead(Graphics2D g2, double x1, double y1, double x2, double y2,
            Color color) {
        double angle = Math.atan2(y2 - y1, x2 - x1);
        double length = 6.5;
        double spread = 0.45;
        Path2D head = new Path2D.Double();
        head.moveTo(x2, y2);
        head.lineTo(x2 - length * Math.cos(angle - spread), y2 - length * Math.sin(angle - spread));
        head.lineTo(x2 - length * Math.cos(angle + spread), y2 - length * Math.sin(angle + spread));
        head.closePath();
        g2.setColor(color);
        g2.fill(head);
    }
}
