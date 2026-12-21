package gui;

import javax.swing.*;
import java.awt.*;
import java.awt.font.TextAttribute;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * ألوان الواجهة وخطوطها في مكان واحد، عشان كل اللوحات تطلع بنفس الشكل.
 * مفيش أي منطق هنا، مجرد أدوات عرض.
 */
public final class UiTheme {

    public static final Color BG_TOP      = new Color(0x1C2531);
    public static final Color BG_BOTTOM   = new Color(0x26313F);
    public static final Color CARD_TOP    = new Color(0x28333F);
    public static final Color CARD_BOTTOM = new Color(0x222D3A);
    public static final Color CARD_BORDER = new Color(0x3B4B60);
    public static final Color FIELD_BG    = new Color(0x1D2735);

    public static final Color TEXT       = new Color(0xEDF3FA);
    public static final Color TEXT_MUTED = new Color(0xA6B5C7);
    public static final Color TEXT_DIM   = new Color(0x7C8DA1);

    // لون واحد للتأكيد: ذهبي هادي
    public static final Color ACCENT = new Color(0xC1953F);

    // ومعنى واحد لكل لون في كل الشاشة
    public static final Color FREE  = ACCENT;                // كرسي فاضي
    public static final Color TAKEN = new Color(0x3A4452);   // كرسي محجوز / 1
    public static final Color NODE  = new Color(0x33445A);   // عنصر متخزن في أي هيكل
    public static final Color OK    = new Color(0x4FA97A);   // نجاح / O(1)
    public static final Color WARN  = new Color(0xF0B45A);   // O(n) في تاجات التعقيد

    // ألوان خلايا الـ 2D array: 1 بنفس ذهبي الأسهم، و 0 رمادي
    public static final Color CELL_ONE      = ACCENT;
    public static final Color CELL_ZERO     = new Color(0x4A5665);
    public static final Color CELL_ONE_TEXT  = new Color(0x2B2114);
    public static final Color CELL_ZERO_TEXT = new Color(0xEFF4FA);

    private static final String FAMILY;
    private static final String MONO_FAMILY;

    static {
        Set<String> names = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        FAMILY = first(names, "Segoe UI", "Inter", "SF Pro Text", "Helvetica Neue",
                "Cantarell", "Carlito", "DejaVu Sans", "SansSerif");
        MONO_FAMILY = first(names, "Cascadia Mono", "Consolas", "JetBrains Mono",
                "Menlo", "DejaVu Sans Mono", "Monospaced");
    }

    private UiTheme() {
    }

    private static String first(Set<String> names, String... candidates) {
        for (String name : candidates) {
            if (names.contains(name)) {
                return name;
            }
        }
        return "SansSerif";
    }

    // كل الخطوط بتكبر مع بعضها من هنا
    private static final float SCALE = 1.12f;

    public static Font font(float size) {
        return new Font(FAMILY, Font.PLAIN, 12).deriveFont(size * SCALE);
    }

    public static Font bold(float size) {
        return new Font(FAMILY, Font.BOLD, 12).deriveFont(size * SCALE);
    }

    public static Font mono(float size) {
        return new Font(MONO_FAMILY, Font.PLAIN, 12).deriveFont(size * SCALE);
    }

    /** خط عريض بمسافات بين الحروف، بنستخدمه في عناوين اللوحات الصغيرة. */
    public static Font tracked(float size) {
        Font base = bold(size);
        return base.deriveFont(Map.of(TextAttribute.TRACKING, 0.12f));
    }

    public static double clamp(double value, double low, double high) {
        return Math.max(low, Math.min(high, value));
    }

    /** بتقصّر النص وحطّ (...) لو مش داخل في العرض المتاح. */
    public static String fit(String text, FontMetrics metrics, int width) {
        if (metrics.stringWidth(text) <= width) {
            return text;
        }
        String dots = "...";
        int keep = text.length();
        while (keep > 0 && metrics.stringWidth(text.substring(0, keep) + dots) > width) {
            keep--;
        }
        return keep <= 0 ? "" : text.substring(0, keep).trim() + dots;
    }

    /** عنوان لوحة: شريط لون صغير + اسم اللوحة + ملاحظة على اليمين (اختياري). */
    public static JComponent cardHeader(String title, String hint, Color accent) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);
        left.add(new AccentBar(accent));
        left.add(Box.createHorizontalStrut(7));

        JLabel label = new JLabel(title.toUpperCase(Locale.ROOT));
        label.setFont(tracked(11f));
        label.setForeground(TEXT_MUTED);
        left.add(label);
        row.add(left, BorderLayout.WEST);

        if (hint != null) {
            JLabel note = new JLabel(hint);
            note.setFont(font(10.5f));
            note.setForeground(TEXT_DIM);
            row.add(note, BorderLayout.EAST);
        }
        return row;
    }

    /** الشريط اللوني الصغير اللي جنب عنوان اللوحة. */
    private static final class AccentBar extends JComponent {
        private static final long serialVersionUID = 1L;
        private final Color color;

        AccentBar(Color color) {
            this.color = color;
            setPreferredSize(new Dimension(3, 12));
            setMaximumSize(new Dimension(3, 12));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillRoundRect(0, 0, 3, getHeight(), 3, 3);
            g2.dispose();
        }
    }
}
