package gui;

import core.CinemaHall;
import javax.swing.*;
import java.awt.*;

/**
 * محاكاة المصفوفة الثنائية الأبعاد: seats[row][col] كلها ظاهرة،
 * كل خانة فيها 0 (فاضي) أو 1 (محجوز).
 */
public class ArraySimulatorView extends JComponent {

    private static final long serialVersionUID = 1L;

    private final CinemaHall hall;

    public ArraySimulatorView(CinemaHall hall) {
        this.hall = hall;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int rows = hall.getRows();
        int cols = hall.getCols();
        int width = getWidth();
        int height = getHeight();
        if (rows == 0 || cols == 0) {
            g2.dispose();
            return;
        }

        int leftGutter = 15;
        int topGutter = 14;
        int pad = 4;

        // الخانات بتاخد عرض وارتفاع اللوحة، بحد أقصى عشان مايكبروش أوي
        double cellW = Math.min(64, (width - leftGutter - pad) / (double) cols);
        double cellH = Math.min(44, (height - topGutter - pad) / (double) rows);
        double base = Math.min(cellW, cellH);
        double gap = Math.max(2, base * 0.10);

        Font cellFont = UiTheme.bold((float) UiTheme.clamp(base * 0.55, 8, 18));
        Font headFont = UiTheme.bold((float) UiTheme.clamp(base * 0.36, 7, 12));

        double gridW = cellW * cols;
        double gridH = cellH * rows;
        double left = leftGutter + Math.max(0, (width - leftGutter - pad - gridW) / 2.0);
        double top = topGutter + Math.max(0, (height - topGutter - pad - gridH) / 2.0);

        // أرقام الأعمدة فوق
        g2.setFont(headFont);
        g2.setColor(UiTheme.TEXT_DIM);
        FontMetrics headMetrics = g2.getFontMetrics();
        for (int c = 0; c < cols; c++) {
            String text = String.valueOf(c + 1);
            g2.drawString(text,
                    (int) (left + cellW * c + (cellW - headMetrics.stringWidth(text)) / 2),
                    (int) (top - 3));
        }

        for (int r = 0; r < rows; r++) {
            // حروف الصفوف على الشمال
            String letter = String.valueOf((char) ('A' + r));
            g2.setFont(headFont);
            g2.setColor(UiTheme.TEXT_DIM);
            g2.drawString(letter, (int) (left - headMetrics.stringWidth(letter) - 4),
                    (int) (top + cellH * r + cellH / 2 + headMetrics.getAscent() / 2.0 - 1));

            for (int c = 0; c < cols; c++) {
                boolean free = hall.isSeatFree(r, c);
                int x = (int) Math.round(left + cellW * c + gap / 2);
                int y = (int) Math.round(top + cellH * r + gap / 2);
                int w = (int) Math.round(cellW - gap);
                int h = (int) Math.round(cellH - gap);

                Diagram3D.box(g2, x, y, w, h, free ? UiTheme.CELL_ZERO : UiTheme.CELL_ONE, 2);

                g2.setFont(cellFont);
                FontMetrics metrics = g2.getFontMetrics();
                String value = free ? "0" : "1";
                g2.setColor(free ? UiTheme.CELL_ZERO_TEXT : UiTheme.CELL_ONE_TEXT);
                g2.drawString(value, x + (w - metrics.stringWidth(value)) / 2,
                        y + (h - metrics.getHeight()) / 2 + metrics.getAscent() - 1);
            }
        }
        g2.dispose();
    }
}
