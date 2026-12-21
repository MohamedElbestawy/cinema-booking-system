package gui;

import core.CinemaHall;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/**
 * رسم القاعة: صالة سينما معتمة بشاشة منوّرة، جدران بمشاعل، ممر في النص،
 * وكراسي مخمل دهبي. الحجم بيتحسب من مقاس اللوحة كل مرة.
 * القواعد كلها في CinemaHall، والكلاس ده بيرسم وبيبلّغ عن الضغطات بس.
 */
public class CinemaHallPanel extends JComponent {

    private static final long serialVersionUID = 1L;

    /** بيتنادى عليه لما المستخدم يضغط على كرسي. */
    public interface SeatListener {
        void onSeatClicked(int row, int col);
    }

    private static final Color SEAT_LIGHT = new Color(0xF5CB78);
    private static final Color SEAT_MID   = UiTheme.ACCENT;
    private static final Color SEAT_DARK  = new Color(0x8A6722);
    private static final Color BOOKED_SEAT  = UiTheme.TAKEN;
    private static final Color HOVER_GOLD   = new Color(0xFFE3A8);
    private static final Color LABEL        = new Color(0x8A7C82);

    private final CinemaHall hall;
    private SeatListener listener;

    private int[][] seatX;
    private int[][] seatY;
    private int[][] seatW;
    private int[][] seatH;
    private int[][] labelY;
    private int[] rowLetterX;
    private int[] rowLetterY;
    private int[] colNumberX;
    private int colNumberY;
    private int legendY;
    private int seatLabelSize = 10;
    private int gridTop;
    private int gridBottom;
    private int aisleCenter;
    private int aisleTopWidth;
    private int aisleBottomWidth;
    private int lastWidth = -1;
    private int lastHeight = -1;
    private int lastRows = -1;
    private int lastCols = -1;

    private int hoverRow = -1;
    private int hoverCol = -1;

    public CinemaHallPanel(CinemaHall hall) {
        this.hall = hall;
        setOpaque(false);

        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int[] seat = seatAt(e.getX(), e.getY());
                int newRow = (seat == null) ? -1 : seat[0];
                int newCol = (seat == null) ? -1 : seat[1];
                if (newRow != hoverRow || newCol != hoverCol) {
                    hoverRow = newRow;
                    hoverCol = newCol;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hoverRow = -1;
                hoverCol = -1;
                repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                int[] seat = seatAt(e.getX(), e.getY());
                if (seat != null && listener != null) {
                    listener.onSeatClicked(seat[0], seat[1]);
                }
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    public void setSeatListener(SeatListener listener) {
        this.listener = listener;
    }

    // ---------- التخطيط ----------

    /** بيحسب مكان وحجم كل كرسي من مقاس اللوحة، مع ممر في النص. */
    private void layoutSeats() {
        int width = getWidth();
        int height = getHeight();
        int rows = hall.getRows();
        int cols = hall.getCols();
        if (width <= 0 || height <= 0 || rows <= 0 || cols <= 0) {
            return;
        }
        if (width == lastWidth && height == lastHeight && rows == lastRows && cols == lastCols) {
            return;
        }
        lastWidth = width;
        lastHeight = height;
        lastRows = rows;
        lastCols = cols;

        seatX = new int[rows][cols];
        seatY = new int[rows][cols];
        seatW = new int[rows][cols];
        seatH = new int[rows][cols];
        labelY = new int[rows][cols];
        rowLetterX = new int[rows];
        rowLetterY = new int[rows];
        colNumberX = new int[cols];

        double sidePad = UiTheme.clamp(width * 0.05, 18, 70);
        double screenH = UiTheme.clamp(height * 0.10, 28, 76);
        double screenGap = UiTheme.clamp(height * 0.022, 6, 18);
        double colNumH = UiTheme.clamp(height * 0.032, 16, 28);
        double legendH = UiTheme.clamp(height * 0.062, 26, 40);

        gridTop = (int) (screenH + screenGap + colNumH);
        gridBottom = (int) (height - legendH);
        double availH = Math.max(40, gridBottom - gridTop);
        double availW = Math.max(60, width - sidePad * 2);
        double cellH = availH / rows;

        double labelH = UiTheme.clamp(cellH * 0.17, 9, 15);
        double bendMax = Math.min(9, cellH * 0.08);
        double aisleW = UiTheme.clamp(availW * 0.062, 14, 62);

        double byWidth = (availW - aisleW) / (cols * 1.26);
        double byHeight = (cellH - labelH - 10 - bendMax * 2) / 1.08;
        double frontSeat = UiTheme.clamp(Math.min(byWidth, byHeight), 8, 148);
        seatLabelSize = (int) Math.round(UiTheme.clamp(frontSeat * 0.16, 8, 11));

        int half = cols / 2;
        for (int r = 0; r < rows; r++) {
            double depth = (rows == 1) ? 1.0 : (double) r / (rows - 1);
            double scale = 0.74 + 0.26 * depth;
            double rowSeatW = frontSeat * scale;
            double rowSeatH = rowSeatW * 1.08;
            double step = rowSeatW * 1.26;
            double aisle = aisleW * scale;
            double rowWidth = step * cols + aisle;
            double startX = (width - rowWidth) / 2.0;
            double cellTop = gridTop + r * cellH;
            double seatTop = cellTop + (cellH - rowSeatH - labelH) / 2.0 + bendMax * 0.5;

            rowLetterX[r] = (int) Math.round(startX - 12);
            rowLetterY[r] = (int) Math.round(seatTop + rowSeatH / 2.0);

            if (r == 0) {
                aisleTopWidth = (int) Math.round(aisle);
            }
            if (r == rows - 1) {
                aisleBottomWidth = (int) Math.round(aisle);
            }

            for (int c = 0; c < cols; c++) {
                double norm = (cols == 1) ? 0 : (2.0 * c / (cols - 1) - 1);
                double bend = bendMax * depth * norm * norm;
                double x = startX + step * c + (c >= half ? aisle : 0) + (step - rowSeatW) / 2;

                seatX[r][c] = (int) Math.round(x);
                seatY[r][c] = (int) Math.round(seatTop + bend);
                seatW[r][c] = (int) Math.round(rowSeatW);
                seatH[r][c] = (int) Math.round(rowSeatH);
                labelY[r][c] = seatY[r][c] + seatH[r][c] + (int) Math.round(labelH * 0.92);

                if (r == 0) {
                    colNumberX[c] = seatX[r][c] + seatW[r][c] / 2;
                }
            }
        }
        aisleCenter = width / 2;
        colNumberY = (int) Math.round(gridTop - screenGap * 0.45);
        legendY = (int) Math.round(height - legendH / 2.0 + 4);
    }

    /** بتحدد أنهي كرسي تحت الماوس، أو null لو مفيش كرسي. */
    private int[] seatAt(int x, int y) {
        if (seatX == null) {
            return null;
        }
        for (int r = 0; r < seatX.length; r++) {
            for (int c = 0; c < seatX[r].length; c++) {
                if (x >= seatX[r][c] && x <= seatX[r][c] + seatW[r][c]
                        && y >= seatY[r][c] && y <= labelY[r][c]) {
                    return new int[] {r, c};
                }
            }
        }
        return null;
    }

    // ---------- الرسم ----------

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        g2.clip(new RoundRectangle2D.Double(0, 0, width, height, 16, 16));

        layoutSeats();
        paintRoom(g2, width, height);
        if (seatX != null) {
            paintScreen(g2, width, height);
            paintAisle(g2);
            paintRowShadows(g2);
            paintColumnNumbers(g2);
            paintRowLetters(g2);
            for (int r = 0; r < hall.getRows(); r++) {
                for (int c = 0; c < hall.getCols(); c++) {
                    paintSeat(g2, r, c);
                }
            }
            paintLegend(g2, width);
        }
        g2.dispose();
    }

    /** الصالة نفسها: سقف، جدارين بمشاعل، وأرضية. */
    private void paintRoom(Graphics2D g2, int width, int height) {
        g2.setPaint(new GradientPaint(0, 0, new Color(0x120A0C), 0, height,
                new Color(0x070608)));
        g2.fillRect(0, 0, width, height);

        // أرضية القاعة
        g2.setPaint(new GradientPaint(0, (float) (height * 0.18), new Color(0x1A0C10),
                0, height, new Color(0x0A0709)));
        g2.fillRect(0, (int) (height * 0.18), width, height);

        // جدارين جانبيين بميل خفيف
        int wallW = (int) UiTheme.clamp(width * 0.055, 16, 74);
        for (int side = 0; side < 2; side++) {
            int x0 = side == 0 ? 0 : width - wallW;
            g2.setPaint(new GradientPaint(x0, 0, new Color(0x2A0E14),
                    x0 + (side == 0 ? wallW : -wallW), 0, new Color(0x0A0507)));
            g2.fillRect(x0, 0, wallW, height);
        }

        // نور الشاشة على الأرض
        g2.setPaint(new RadialGradientPaint(new Point(width / 2, (int) (height * 0.2)),
                (float) width * 0.55f, new float[] {0f, 1f},
                new Color[] {new Color(120, 190, 240, 26), new Color(0, 0, 0, 0)}));
        g2.fillRect(0, 0, width, height);

        // ظل في الأركان عشان الصالة تبان أعمق
        g2.setPaint(new RadialGradientPaint(new Point(width / 2, height / 2),
                (float) Math.max(width, height) * 0.75f, new float[] {0.55f, 1f},
                new Color[] {new Color(0, 0, 0, 0), new Color(0, 0, 0, 120)}));
        g2.fillRect(0, 0, width, height);

        // مشاعل على الجدارين
        int[] ys = {(int) (height * 0.30), (int) (height * 0.52), (int) (height * 0.74)};
        for (int y : ys) {
            paintSconce(g2, wallW / 2, y);
            paintSconce(g2, width - wallW / 2, y);
        }
    }

    /** مشعل صغير على الحيطة: توهّج دافي وشعلة. */
    private void paintSconce(Graphics2D g2, int cx, int cy) {
        int radius = 30;
        g2.setPaint(new RadialGradientPaint(new Point(cx, cy), radius,
                new float[] {0f, 0.45f, 1f},
                new Color[] {new Color(255, 190, 120, 120), new Color(255, 150, 70, 45),
                        new Color(255, 140, 60, 0)}));
        g2.fillOval(cx - radius, cy - radius, radius * 2, radius * 2);
        g2.setColor(new Color(0xFFD9A0));
        g2.fillRoundRect(cx - 2, cy - 6, 4, 12, 3, 3);
    }

    private void paintScreen(Graphics2D g2, int width, int height) {
        double margin = UiTheme.clamp(width * 0.20, 34, 430);
        double middle = width / 2.0;
        double screenH = UiTheme.clamp(height * 0.10, 28, 76);
        double top = UiTheme.clamp(height * 0.030, 9, 26);
        double band = screenH * 0.80;
        double sag = band * 0.14;
        double taper = (width - margin * 2) * 0.025;

        // توهّج الشاشة في القاعة
        g2.setPaint(new RadialGradientPaint(new Point((int) middle, (int) (top + band)),
                Math.max(width, height) * 0.60f, new float[] {0f, 0.45f, 1f},
                new Color[] {new Color(180, 218, 246, 60), new Color(90, 150, 200, 22),
                        new Color(0, 0, 0, 0)}));
        g2.fillRect(0, 0, width, height);

        // النور اللي نازل من الشاشة على القاعة
        g2.setPaint(new RadialGradientPaint(new Point((int) middle, (int) (top + band * 2)),
                Math.max(width, height) * 0.55f, new float[] {0f, 1f},
                new Color[] {new Color(205, 230, 250, 34), new Color(205, 230, 250, 0)}));
        g2.fillRect(0, 0, width, height);

        // هالة حوالين البرواز
        for (int i = 6; i >= 1; i--) {
            g2.setColor(new Color(175, 216, 248, 7));
            g2.setStroke(new BasicStroke(i * 3.5f));
            g2.draw(screenShape(margin + taper - i, width - margin - taper + i,
                    top - i * 0.4, sag, band + i));
        }

        // البرواز
        g2.setColor(new Color(0x0D080B));
        g2.fill(screenShape(margin + taper - 3, width - margin - taper + 3, top - 2, sag,
                band + 3));
        g2.setPaint(new GradientPaint(0, (float) (top - sag), new Color(0x3B2F36),
                0, (float) (top + band + sag), new Color(0x120C10)));
        g2.fill(screenShape(margin + taper, width - margin - taper, top, sag, band));

        // سطح الشاشة
        double in = Math.max(4, band * 0.13);
        Path2D surface = screenShape(margin + taper + in, width - margin - taper - in,
                top + in, sag, band - in * 2);
        g2.setPaint(new GradientPaint(0, (float) (top - sag + in), new Color(0xAEBECB),
                0, (float) (top + band + sag - in), new Color(0xE6F0F8)));
        g2.fill(surface);

        // لمعة المشروع في نص الشاشة
        g2.setPaint(new RadialGradientPaint(new Point((int) middle,
                (int) (top + band - in)), (float) ((width - margin * 2) * 0.55f),
                new float[] {0f, 1f}, new Color[] {new Color(255, 255, 255, 95),
                        new Color(255, 255, 255, 0)}));
        g2.fill(surface);

        // الشاشة غامقة شوية على الجناب
        Shape clip = g2.getClip();
        g2.clip(surface);
        g2.setPaint(new GradientPaint((float) (margin + taper), 0, new Color(20, 32, 45, 90),
                (float) (margin + taper + (width - margin * 2) * 0.30), 0,
                new Color(20, 32, 45, 0)));
        g2.fillRect((int) margin, 0, width, height);
        g2.setPaint(new GradientPaint((float) (width - margin - taper), 0,
                new Color(20, 32, 45, 90),
                (float) (width - margin - taper - (width - margin * 2) * 0.30), 0,
                new Color(20, 32, 45, 0)));
        g2.fillRect((int) margin, 0, width, height);
        g2.setClip(clip);
    }

    /** شكل الشاشة: ضيقة شوية من فوق ومنحنية، عشان تبان بعمق. */
    private Path2D screenShape(double left, double right, double top, double sag, double band) {
        double middle = (left + right) / 2.0;
        Path2D shape = new Path2D.Double();
        shape.moveTo(left, top + sag);
        shape.quadTo(middle, top - 3 * sag, right, top + sag);
        shape.lineTo(right, top + sag + band);
        shape.quadTo(middle, top + band - 3 * sag, left, top + sag + band);
        shape.closePath();
        return shape;
    }

    /** ممر في النص، بيتوسّع ناحية الكرسي، وعليه سجادة حمرا. */
    private void paintAisle(Graphics2D g2) {
        double topW = Math.max(6, aisleTopWidth);
        double bottomW = Math.max(6, aisleBottomWidth);
        Path2D aisle = new Path2D.Double();
        aisle.moveTo(aisleCenter - topW / 2, gridTop);
        aisle.lineTo(aisleCenter + topW / 2, gridTop);
        aisle.lineTo(aisleCenter + bottomW / 2, gridBottom);
        aisle.lineTo(aisleCenter - bottomW / 2, gridBottom);
        aisle.closePath();

        g2.setPaint(new GradientPaint(0, gridTop, new Color(0x33121A), 0, gridBottom,
                new Color(0x4C1B21)));
        g2.fill(aisle);

        // سجادة في النص أفتح شوية
        double runnerTop = topW * 0.44;
        double runnerBottom = bottomW * 0.44;
        Path2D runner = new Path2D.Double();
        runner.moveTo(aisleCenter - runnerTop, gridTop);
        runner.lineTo(aisleCenter + runnerTop, gridTop);
        runner.lineTo(aisleCenter + runnerBottom, gridBottom);
        runner.lineTo(aisleCenter - runnerBottom, gridBottom);
        runner.closePath();
        g2.setPaint(new GradientPaint(0, gridTop, new Color(255, 96, 96, 30), 0, gridBottom,
                new Color(255, 96, 96, 58)));
        g2.fill(runner);

        g2.setColor(new Color(190, 96, 92, 110));
        g2.draw(aisle);
    }

    /** ظل خفيف تحت كل صف يوصل الكراسي بالأرض. */
    private void paintRowShadows(Graphics2D g2) {
        int cols = hall.getCols();
        if (cols == 0) {
            return;
        }
        for (int r = 0; r < hall.getRows(); r++) {
            int left = seatX[r][0] - 8;
            int right = seatX[r][cols - 1] + seatW[r][cols - 1] + 8;
            int y = seatY[r][0] + seatH[r][0];
            g2.setPaint(new GradientPaint(0, y - 2, new Color(0, 0, 0, 80), 0, y + 12,
                    new Color(0, 0, 0, 0)));
            g2.fill(new RoundRectangle2D.Double(left, y - 2, right - left, 16, 9, 9));
        }
    }

    private void paintColumnNumbers(Graphics2D g2) {
        g2.setFont(UiTheme.bold((float) UiTheme.clamp(seatLabelSize + 1, 9, 12)));
        g2.setColor(LABEL);
        FontMetrics metrics = g2.getFontMetrics();
        for (int c = 0; c < hall.getCols(); c++) {
            String text = String.valueOf(c + 1);
            g2.drawString(text, colNumberX[c] - metrics.stringWidth(text) / 2,
                    colNumberY + metrics.getAscent() / 2);
        }
    }

    private void paintRowLetters(Graphics2D g2) {
        g2.setFont(UiTheme.bold((float) UiTheme.clamp(seatLabelSize + 2, 10, 13)));
        FontMetrics metrics = g2.getFontMetrics();
        g2.setColor(LABEL);
        for (int r = 0; r < hall.getRows(); r++) {
            String text = String.valueOf((char) ('A' + r));
            g2.drawString(text, rowLetterX[r] - metrics.stringWidth(text),
                    rowLetterY[r] + metrics.getAscent() / 2 - 2);
        }
    }

    /**
     * كرسي مخمل: ضهر ومقعد ومساند، وفوقه لمعة خفيفة.
     * الفاضي دهبي، والمحجوز غامق وعليه علامة، والماوس فوقه إطار أفتح.
     */
    private void paintSeat(Graphics2D g2, int r, int c) {
        int x = seatX[r][c];
        int y = seatY[r][c];
        int w = seatW[r][c];
        int h = seatH[r][c];

        boolean booked = !hall.isSeatFree(r, c);
        boolean hovered = (r == hoverRow && c == hoverCol);

        Color light = booked ? BOOKED_SEAT.brighter() : SEAT_LIGHT;
        Color mid = booked ? BOOKED_SEAT : SEAT_MID;
        Color dark = booked ? BOOKED_SEAT.darker() : SEAT_DARK;
        if (hovered) {
            light = light.brighter();
            mid = mid.brighter();
        }

        double armW = Math.max(3, w * 0.13);
        double backW = w - armW * 2;
        double backH = h * 0.58;
        double cushionY = y + h * 0.50;
        double cushionH = h * 0.46;
        double arcBack = backW * 0.55;
        double arcSeat = Math.min(7, w * 0.22);

        g2.setColor(new Color(0, 0, 0, 90));
        g2.fill(new RoundRectangle2D.Double(x + 1, y + h - 6, w - 2, 7, 8, 8));

        // مساند الإيدين
        g2.setPaint(new GradientPaint(0, (float) (y + h * 0.42), dark.brighter(),
                0, (float) (y + h * 0.96), dark.darker()));
        g2.fill(new RoundRectangle2D.Double(x, y + h * 0.42, armW + 2, h * 0.52, armW, armW));
        g2.fill(new RoundRectangle2D.Double(x + w - armW - 2, y + h * 0.42, armW + 2,
                h * 0.52, armW, armW));
        g2.setColor(new Color(255, 220, 200, 40));
        g2.fill(new RoundRectangle2D.Double(x + 1, y + h * 0.42 + 1, armW, 2.5, 2.5, 2.5));
        g2.fill(new RoundRectangle2D.Double(x + w - armW - 1, y + h * 0.42 + 1, armW, 2.5,
                2.5, 2.5));

        // الضهر
        g2.setPaint(new GradientPaint(0, y, light, 0, (float) (y + backH), dark));
        g2.fill(new RoundRectangle2D.Double(x + armW, y, backW, backH, arcBack, arcBack));
        if (!booked) {
            g2.setPaint(new GradientPaint(0, y + 1, new Color(255, 248, 214, 110),
                    0, (float) (y + backH * 0.5), new Color(255, 248, 214, 0)));
            g2.fill(new RoundRectangle2D.Double(x + armW + 1, y + 1, backW - 2, backH * 0.5,
                    arcBack, arcBack));
        }

        // المقعد
        g2.setPaint(new GradientPaint(0, (float) cushionY, light,
                0, (float) (cushionY + cushionH), dark));
        g2.fill(new RoundRectangle2D.Double(x + armW - 1, cushionY, backW + 2, cushionH,
                arcSeat, arcSeat));
        if (!booked) {
            g2.setPaint(new GradientPaint(0, (float) cushionY, new Color(255, 244, 200, 90),
                    0, (float) (cushionY + cushionH * 0.65), new Color(255, 244, 200, 0)));
            g2.fill(new RoundRectangle2D.Double(x + armW, cushionY + 1, backW, cushionH * 0.65,
                    arcSeat, arcSeat));
        }
        g2.setColor(new Color(0, 0, 0, 90));
        g2.fill(new RoundRectangle2D.Double(x + armW, cushionY + cushionH - 3.5, backW, 3.5,
                arcSeat, arcSeat));

        if (booked) {
            // علامة الحجز
            g2.setColor(new Color(0xB07A80));
            g2.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            double cx = x + w / 2.0;
            double cy = y + h * 0.46;
            double d = Math.max(3, w * 0.11);
            g2.draw(new java.awt.geom.Line2D.Double(cx - d, cy - d, cx + d, cy + d));
            g2.draw(new java.awt.geom.Line2D.Double(cx - d, cy + d, cx + d, cy - d));
        }

        if (hovered) {
            g2.setColor(new Color(255, 227, 168, 60));
            g2.fill(new RoundRectangle2D.Double(x - 2, y - 2, w + 4, h + 4, arcSeat + 3,
                    arcSeat + 3));
            g2.setColor(HOVER_GOLD);
            g2.setStroke(new BasicStroke(1.6f));
            g2.draw(new RoundRectangle2D.Double(x + 0.5, y + 0.5, w - 1, h - 1, arcSeat, arcSeat));
        }

        g2.setFont(UiTheme.font(seatLabelSize));
        FontMetrics metrics = g2.getFontMetrics();
        String text = (r + 1) + "-" + (c + 1);
        g2.setColor(hovered ? new Color(0xF2C56B) : new Color(0xA89398));
        g2.drawString(text, x + (w - metrics.stringWidth(text)) / 2, labelY[r][c]);
    }

    private void paintLegend(Graphics2D g2, int width) {
        g2.setFont(UiTheme.font(11.5f));
        FontMetrics metrics = g2.getFontMetrics();

        String[] labels = {"Available", "Hover", "Booked"};
        Color[] colors = {SEAT_MID, SEAT_LIGHT, BOOKED_SEAT};

        int total = 0;
        for (String label : labels) {
            total += 12 + 7 + metrics.stringWidth(label) + 20;
        }
        int x = (width - total) / 2 + 6;

        for (int i = 0; i < labels.length; i++) {
            g2.setColor(colors[i]);
            g2.fillRoundRect(x, legendY - 9, 11, 11, 4, 4);
            g2.setColor(LABEL);
            g2.drawString(labels[i], x + 18, legendY + 1);
            x += 12 + 7 + metrics.stringWidth(labels[i]) + 20;
        }
    }
}
