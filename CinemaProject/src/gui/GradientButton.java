package gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** زرار بحواف مدورة وتدرج لوني وظل خفيف. */
public class GradientButton extends JButton {

    private static final long serialVersionUID = 1L;

    private static final int ARC = 10;

    private final Color topColor;
    private final Color bottomColor;
    private boolean hover;

    public GradientButton(String text, Color topColor, Color bottomColor) {
        super(text);
        this.topColor = topColor;
        this.bottomColor = bottomColor;

        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setForeground(Color.WHITE);
        setFont(UiTheme.bold(11.5f));
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(10, 32));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int margin = 2;
        int bodyWidth = getWidth() - margin * 2;
        int bodyHeight = getHeight() - margin * 2 - 2;

        g2.setColor(new Color(0, 0, 0, 55));
        g2.fillRoundRect(margin, margin + 2, bodyWidth, bodyHeight, ARC, ARC);

        boolean pressed = getModel().isPressed();
        Color top = pressed ? topColor.darker() : (hover ? topColor.brighter() : topColor);
        Color bottom = pressed ? bottomColor.darker() : (hover ? bottomColor.brighter() : bottomColor);

        g2.setPaint(new GradientPaint(0, margin, top, 0, margin + bodyHeight, bottom));
        g2.fillRoundRect(margin, margin, bodyWidth, bodyHeight, ARC, ARC);

        g2.setPaint(new GradientPaint(0, margin, new Color(255, 255, 255, 70),
                0, margin + bodyHeight * 0.5f, new Color(255, 255, 255, 0)));
        g2.fillRoundRect(margin + 1, margin + 1, bodyWidth - 2,
                (int) (bodyHeight * 0.5), ARC, ARC);

        g2.setColor(new Color(0, 0, 0, 45));
        g2.drawRoundRect(margin, margin, bodyWidth, bodyHeight, ARC, ARC);

        String text = getText();
        g2.setFont(getFont());
        FontMetrics metrics = g2.getFontMetrics();
        int textX = margin + (bodyWidth - metrics.stringWidth(text)) / 2;
        int textY = margin + (bodyHeight - metrics.getHeight()) / 2 + metrics.getAscent();

        g2.setColor(new Color(0, 0, 0, 70));
        g2.drawString(text, textX, textY + 1);
        g2.setColor(getForeground());
        g2.drawString(text, textX, textY);

        g2.dispose();
    }
}
