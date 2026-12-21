package gui;

import core.CinemaHall;
import javax.swing.*;
import java.awt.*;

/** لوحة المحاكاة: أربع لوحات صغيرة بتعرض حالة الهياكل الأربعة لحظة بلحظة. */
public class StructureSimulator extends JPanel {

    private static final long serialVersionUID = 1L;

    private final StackSimulatorView stackView;
    private final ListSimulatorView listView;
    private final QueueSimulatorView queueView;

    public StructureSimulator(CinemaHall hall) {
        setOpaque(false);
        setLayout(new GridBagLayout());

        stackView = new StackSimulatorView(hall);
        listView = new ListSimulatorView(hall);
        queueView = new QueueSimulatorView(hall);

        addCard("2D array", "0 = free   1 = booked", UiTheme.ACCENT,
                new ArraySimulatorView(hall), 1.0, 104, 0);
        addCard("Linked list", null, UiTheme.ACCENT, scrollable(listView), 1.6, 130, 1);
        addCard("Queue", "FIFO", UiTheme.ACCENT, scrollable(queueView), 0.5, 108, 2);
        addCard("Stack", "LIFO", UiTheme.ACCENT, scrollable(stackView), stackView.footer(),
                1.0, 96, 3);
    }

    private void addCard(String title, String hint, Color accent, JComponent view,
            double weight, int minHeight, int row) {
        addCard(title, hint, accent, view, null, weight, minHeight, row);
    }

    private void addCard(String title, String hint, Color accent, JComponent view,
            JComponent footer, double weight, int minHeight, int row) {
        ShadowCard card = new ShadowCard(7);
        card.setLayout(new BorderLayout(0, 6));
        card.add(UiTheme.cardHeader(title, hint, accent), BorderLayout.NORTH);
        card.add(view, BorderLayout.CENTER);
        if (footer != null) {
            card.add(footer, BorderLayout.SOUTH);
        }

        card.setMinimumSize(new Dimension(120, minHeight));
        card.setPreferredSize(new Dimension(200, minHeight));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = row;
        c.weightx = 1;
        c.weighty = weight;
        c.fill = GridBagConstraints.BOTH;
        c.insets = new Insets(0, 0, row == 3 ? 0 : 2, 0);
        add(card, c);
    }

    /** بعد أي عملية: نعيد الرسم عشان الأربعة أشكال تورّي الحالة الجديدة. */
    public void refresh() {
        listView.revalidate();
        queueView.revalidate();
        stackView.revalidate();
        stackView.updateFooter();
        repaint();
    }

    /** القائمة المرتبطة بتتسكرول لو العقد أكتر من المكان. */
    private JComponent scrollable(JComponent view) {
        JScrollPane scroll = new JScrollPane(view);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scroll.getVerticalScrollBar().setUI(new DarkScrollBarUI());
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        return scroll;
    }

    /** بتوضّح تحت المكدس القيمة اللي طلعت منه. */
    public void showPopped(String text) {
        stackView.setLastPopped(text);
    }
}
