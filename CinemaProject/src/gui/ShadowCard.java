package gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * لوحة داكنة بحواف مدورة وظل ناعم، بنستخدمها لكل مربع في النافذة.
 * ده كلاس رسم فقط.
 */
public class ShadowCard extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final int INSET = 4;
    private static final int ARC = 16;

    public ShadowCard(int padding) {
        setOpaque(false);
        setAlignmentX(Component.LEFT_ALIGNMENT);
        setBorder(new EmptyBorder(INSET + padding, INSET + padding,
                INSET + padding, INSET + padding));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        int bodyWidth = width - INSET * 2;
        int bodyHeight = height - INSET * 2;

        // ظل ناعم تحت اللوحة
        for (int step = 5; step >= 1; step--) {
            g2.setColor(new Color(0, 0, 0, 9 + step));
            g2.fillRoundRect(INSET - step, INSET - step + 4,
                    bodyWidth + step * 2, bodyHeight + step * 2, ARC + 4, ARC + 4);
        }

        g2.setPaint(new GradientPaint(0, INSET, UiTheme.CARD_TOP, 0, height - INSET,
                UiTheme.CARD_BOTTOM));
        g2.fillRoundRect(INSET, INSET, bodyWidth, bodyHeight, ARC, ARC);

        // حد رفيع + لمعة خفيفة على الحافة العلوية
        g2.setColor(UiTheme.CARD_BORDER);
        g2.drawRoundRect(INSET, INSET, bodyWidth - 1, bodyHeight - 1, ARC, ARC);
        g2.setColor(new Color(255, 255, 255, 9));
        g2.drawRoundRect(INSET + 1, INSET + 1, bodyWidth - 3, bodyHeight - 3, ARC - 1, ARC - 1);

        g2.dispose();
        super.paintComponent(g);
    }
}
