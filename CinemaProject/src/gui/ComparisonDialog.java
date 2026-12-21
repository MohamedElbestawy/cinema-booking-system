package gui;

import javax.swing.*;
import java.awt.*;

/** شاشة صغيرة بتقارن الهياكل الأربعة في الإضافة والحذف والبحث. */
public class ComparisonDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private static final String[] TITLES = {"Structure", "Insert", "Delete", "Search"};
    private static final String[][] ROWS = {
            {"2D Array", "O(1)", "O(1)", "O(n)"},
            {"Linked List", "O(n)", "O(n)", "O(n)"},
            {"Queue", "O(1)", "O(1)", "O(n)"},
            {"Stack", "O(1)", "O(1)", "O(n)"}
    };

    private static final Color[] ACCENTS = {
            UiTheme.ACCENT, UiTheme.ACCENT, UiTheme.ACCENT, UiTheme.ACCENT
    };

    public ComparisonDialog(Frame owner) {
        super(owner, "Compare the four structures", true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JComponent table = new Table();
        table.setPreferredSize(new Dimension(520, 262));
        add(table);
        pack();
        setLocationRelativeTo(owner);
    }

    /** الجدول مرسوم بالكود عشان يبقى بنفس ستايل البرنامج. */
    private static final class Table extends JComponent {

        private static final long serialVersionUID = 1L;

        Table() {
            setBackground(UiTheme.CARD_BOTTOM);
            setOpaque(true);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();
            g2.setColor(getBackground());
            g2.fillRect(0, 0, width, height);

            int pad = 14;
            int colW = (width - pad * 2) / TITLES.length;
            int rowH = 38;
            int top = pad + 34;

            g2.setFont(UiTheme.bold(13));
            g2.setColor(UiTheme.TEXT);
            g2.drawString("Insert / Delete / Search", pad, pad + 12);

            g2.setFont(UiTheme.bold(10.5f));
            g2.setColor(UiTheme.TEXT_MUTED);
            for (int c = 0; c < TITLES.length; c++) {
                g2.drawString(TITLES[c].toUpperCase(java.util.Locale.ROOT),
                        pad + c * colW + 10, top - 8);
            }

            for (int r = 0; r < ROWS.length; r++) {
                int y = top + r * rowH;
                g2.setColor(new Color(255, 255, 255, r % 2 == 0 ? 12 : 5));
                g2.fillRoundRect(pad, y, width - pad * 2, rowH - 6, 8, 8);

                for (int c = 0; c < TITLES.length; c++) {
                    int x = pad + c * colW + 10;
                    int baseline = y + (rowH - 6) / 2 + 4;
                    if (c == 0) {
                        g2.setColor(ACCENTS[r]);
                        g2.fillRoundRect(x, y + 8, 3, rowH - 22, 2, 2);
                        g2.setFont(UiTheme.bold(12));
                        g2.setColor(UiTheme.TEXT);
                        g2.drawString(ROWS[r][c], x + 10, baseline);
                    } else {
                        g2.setFont(UiTheme.bold(12));
                        g2.setColor("O(1)".equals(ROWS[r][c]) ? UiTheme.OK
                                : UiTheme.WARN);
                        g2.drawString(ROWS[r][c], x + 6, baseline);
                    }
                }
            }

            g2.setFont(UiTheme.font(10f));
            g2.setColor(UiTheme.TEXT_DIM);
            g2.drawString("Array: O(1) by index.  Queue and Stack are not built for search, so O(n).",
                    pad, height - 12);
            g2.dispose();
        }
    }
}
