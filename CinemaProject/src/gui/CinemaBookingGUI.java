package gui;

import core.BookingNode;
import core.CancelledBooking;
import core.CinemaHall;
import core.OperationResult;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.text.BadLocationException;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.Arrays;

/**
 * واجهة النظام: القاعة في النص، لوحات التحكم على اليمين، لوحة المحاكاة في أقصى
 * اليمين، وخطوات آخر عملية تحت. النافذة عرض فقط، وكل القواعد في core.CinemaHall.
 *
 * التشغيل:  java -cp out gui.CinemaBookingGUI          (قاعة فاضية)
 *           java -cp out gui.CinemaBookingGUI --demo   (قاعة متملية للعرض)
 */
public class CinemaBookingGUI extends JFrame {

    private static final long serialVersionUID = 1L;

    private final CinemaHall hall;
    private final CinemaHallPanel hallPanel;
    private final StructureSimulator simulator;

    private final JTextField nameField = new JTextField();
    private final DefaultListModel<String> bookingModel = new DefaultListModel<>();
    private final DefaultListModel<String> queueModel = new DefaultListModel<>();
    private final StatChip freeChip = new StatChip("Free", UiTheme.FREE);
    private final StatChip bookedChip = new StatChip("Booked", UiTheme.TAKEN);
    private final StatChip waitingChip = new StatChip("Waiting", UiTheme.ACCENT);

    private final JTextPane stepsPane = new JTextPane();
    private final StyledDocument stepsDoc = stepsPane.getStyledDocument();

    private JScrollPane controlsScroll;
    private JScrollPane simulatorScroll;
    private ShadowCard stepsCard;
    private JComponent headerPanel;
    private JComponent stepsPanel;
    private JComponent bodyWrap;
    private int sidePad = -1;
    private JComponent statsRow;
    private ShadowCard customerCard;
    private ShadowCard queueCard;
    private ShadowCard bookingsCard;
    private ShadowCard actionsCard;
    private int cardHeights;

    public CinemaBookingGUI(CinemaHall hall, boolean seedDemo) {
        this.hall = hall;
        this.hallPanel = new CinemaHallPanel(hall);
        this.simulator = new StructureSimulator(hall);

        setTitle("Cinema Booking System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 680));

        JPanel root = new JPanel(new BorderLayout(0, 12)) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, UiTheme.BG_TOP, 0, getHeight(),
                        UiTheme.BG_BOTTOM));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        root.setBorder(new EmptyBorder(10, 12, 10, 12));
        setContentPane(root);

        headerPanel = buildHeader();
        stepsPanel = buildStepsPanel();

        // المحتوى نفسه ليه أقصى عرض، والباقي بيبقى فراغ على الجناب
        bodyWrap = new JPanel(new BorderLayout());
        bodyWrap.setOpaque(false);
        bodyWrap.add(buildBody(), BorderLayout.CENTER);

        root.add(headerPanel, BorderLayout.NORTH);
        root.add(bodyWrap, BorderLayout.CENTER);
        root.add(stepsPanel, BorderLayout.SOUTH);

        refresh();
        show(OperationResult.ok("READY",
                "Type a customer name, then click a green seat to book it.",
                Arrays.asList(
                        "Red velvet seat = free   (seats[r][c] = 0)",
                        "Dark seat with x = booked   (seats[r][c] = 1)",
                        "Click a booked seat to cancel that booking.")));

        if (seedDemo) {
            seed();
        }

        // بنفتح على 1440x940، وأصغر لو الشاشة أصغر
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(Math.max(1000, Math.min(1440, screen.width - 80)),
                Math.max(680, Math.min(940, screen.height - 80)));
        setLocationRelativeTo(null);
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                updateProportions();
            }
        });
        updateProportions();
    }

    // ---------- بناء الواجهة ----------

    private JComponent buildHeader() {
        JPanel panel = new JPanel(new BorderLayout(16, 0));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(2, 4, 2, 4));

        JLabel title = new JLabel("Cinema Booking System");
        title.setFont(UiTheme.bold(23));
        title.setForeground(UiTheme.ACCENT);

        JLabel sub = new JLabel("Hall 1    \u00b7    " + hall.getRows() + " rows x "
                + hall.getCols() + " seats    \u00b7    2D Array  +  Linked List  +  Queue  +  Stack");
        sub.setFont(UiTheme.font(12));
        sub.setForeground(UiTheme.TEXT_MUTED);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);
        text.add(title);
        text.add(Box.createVerticalStrut(3));
        text.add(sub);
        panel.add(text, BorderLayout.CENTER);

        GradientButton resetButton = new GradientButton("Reset hall",
                new Color(0x3C4A5C), new Color(0x2A3543));
        resetButton.setPreferredSize(new Dimension(112, 32));
        resetButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                show(hall.resetHall());
            }
        });

        GradientButton compareButton = new GradientButton("Compare",
                new Color(0x3C4A5C), new Color(0x2A3543));
        compareButton.setPreferredSize(new Dimension(104, 32));
        compareButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new ComparisonDialog(CinemaBookingGUI.this).setVisible(true);
            }
        });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        buttons.setOpaque(false);
        buttons.add(compareButton);
        buttons.add(resetButton);
        panel.add(buttons, BorderLayout.EAST);
        // فراغ بنفس عرض الزراير، عشان العنوان يفضل في نص الشاشة بالظبط
        panel.add(Box.createHorizontalStrut(buttons.getPreferredSize().width),
                BorderLayout.WEST);
        return panel;
    }

    private JComponent buildBody() {
        JPanel body = new JPanel(new GridBagLayout());
        body.setOpaque(false);

        ShadowCard hallCard = new ShadowCard(2);
        hallCard.setLayout(new BorderLayout());
        hallPanel.setSeatListener(new CinemaHallPanel.SeatListener() {
            public void onSeatClicked(int row, int col) {
                CinemaBookingGUI.this.onSeatClicked(row, col);
            }
        });
        hallCard.add(hallPanel, BorderLayout.CENTER);

        controlsScroll = scroll(buildControls());
        simulatorScroll = scroll(simulator);

        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;

        c.gridx = 0;
        c.weightx = 1;
        c.insets = new Insets(0, 0, 0, 12);
        body.add(hallCard, c);

        c.gridx = 1;
        c.weightx = 0;
        body.add(controlsScroll, c);

        c.gridx = 2;
        c.insets = new Insets(0, 0, 0, 0);
        body.add(simulatorScroll, c);
        return body;
    }

    private JComponent buildControls() {
        JPanel column = new JPanel();
        column.setOpaque(false);
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));

        customerCard = (ShadowCard) buildCustomerCard();
        queueCard = (ShadowCard) buildListCard("Waiting queue", "FIFO", UiTheme.ACCENT,
                queueModel, 96, 78, 220, 11.5f);
        bookingsCard = (ShadowCard) buildListCard("Booking records", "linked list", UiTheme.ACCENT,
                bookingModel, 110, 84, 420, 11.0f);
        actionsCard = (ShadowCard) buildActionsCard();

        column.add(customerCard);
        column.add(Box.createVerticalStrut(8));
        column.add(queueCard);
        column.add(Box.createVerticalStrut(8));
        column.add(bookingsCard);
        column.add(Box.createVerticalStrut(8));
        column.add(actionsCard);
        return column;
    }

    private JComponent buildCustomerCard() {
        ShadowCard card = new ShadowCard(10);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));
        card.setPreferredSize(new Dimension(200, 140));
        card.setMinimumSize(new Dimension(180, 140));

        nameField.setFont(UiTheme.font(13));
        nameField.setBackground(UiTheme.FIELD_BG);
        nameField.setForeground(UiTheme.TEXT);
        nameField.setCaretColor(UiTheme.ACCENT);
        nameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        nameField.setBorder(new CompoundBorder(
                new LineBorder(new Color(0x2A3949), 1, true),
                new EmptyBorder(4, 9, 4, 9)));

        JLabel hint = new JLabel("Type a name, then click a free seat.");
        hint.setFont(UiTheme.font(10.5f));
        hint.setForeground(UiTheme.TEXT_DIM);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);

        GradientButton searchButton = new GradientButton("Search",
                new Color(0x3C4A5C), new Color(0x2A3543));
        searchButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                show(withSeatIndex(hall.searchBooking(nameField.getText()),
                        nameField.getText()));
            }
        });

        GradientButton freeButton = new GradientButton("Free seat",
                new Color(0x3C4A5C), new Color(0x2A3543));
        freeButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                show(hall.bookFirstFreeSeat(nameField.getText()));
            }
        });

        card.add(UiTheme.cardHeader("Customer", null, UiTheme.ACCENT));
        card.add(Box.createVerticalStrut(6));
        card.add(nameField);
        card.add(Box.createVerticalStrut(4));
        card.add(hint);
        card.add(Box.createVerticalStrut(7));
        card.add(row(tagged(searchButton, "O(n)"), tagged(freeButton, "O(n)")));
        return card;
    }

    private JComponent buildListCard(String title, String hint, Color accent,
            DefaultListModel<String> model, int preferredHeight, int minHeight, int maxHeight,
            float fontSize) {
        ShadowCard card = new ShadowCard(10);
        card.setLayout(new BorderLayout(0, 6));
        card.add(UiTheme.cardHeader(title, hint, accent), BorderLayout.NORTH);
        card.add(listScroll(model, fontSize), BorderLayout.CENTER);

        card.setPreferredSize(new Dimension(200, preferredHeight));
        card.setMinimumSize(new Dimension(180, minHeight));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, maxHeight));
        return card;
    }

    /** زرار وجنبه شارة صغيرة بتكلفة العملية. */
    private final java.util.List<JComponent> costTags = new java.util.ArrayList<JComponent>();

    private JComponent tagged(JComponent button, String cost) {
        JPanel line = new JPanel();
        line.setOpaque(false);
        line.setLayout(new BoxLayout(line, BoxLayout.X_AXIS));
        line.setAlignmentX(Component.LEFT_ALIGNMENT);
        line.add(button);
        line.add(Box.createHorizontalStrut(6));
        JComponent tag = new CostTag(cost);
        costTags.add(tag);
        line.add(tag);
        return line;
    }

    private JComponent buildActionsCard() {
        ShadowCard card = new ShadowCard(10);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 166));
        card.setPreferredSize(new Dimension(200, 166));
        card.setMinimumSize(new Dimension(180, 124));

        GradientButton restoreButton = new GradientButton("Restore last cancellation",
                new Color(0xD9A441), new Color(0xA97C22));
        restoreButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                CancelledBooking next = hall.getCancelledStack().peek();
                OperationResult result = hall.restoreLastCancellation();
                if (result.isSuccess() && next != null) {
                    simulator.showPopped("popped: " + next.getCustomerName()
                            + " (" + (next.getRow() + 1) + "-" + (next.getCol() + 1) + ")");
                }
                show(result);
            }
        });

        GradientButton queueButton = new GradientButton("Add to queue",
                new Color(0x3C4A5C), new Color(0x2A3543));
        queueButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                show(hall.addToWaitingQueue(nameField.getText()));
            }
        });

        GradientButton seatButton = new GradientButton("Seat first",
                new Color(0x3C4A5C), new Color(0x2A3543));
        seatButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                show(hall.seatFirstInQueue());
            }
        });

        JPanel stats = new JPanel(new GridLayout(1, 3, 6, 0));
        statsRow = stats;
        stats.setOpaque(false);
        stats.setAlignmentX(Component.LEFT_ALIGNMENT);
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        stats.add(freeChip);
        stats.add(bookedChip);
        stats.add(waitingChip);

        card.add(UiTheme.cardHeader("Operations", null, UiTheme.ACCENT));
        card.add(Box.createVerticalStrut(7));
        card.add(tagged(restoreButton, "O(1)"));
        card.add(Box.createVerticalStrut(6));
        card.add(row(tagged(queueButton, "O(1)"), tagged(seatButton, "O(n)")));
        card.add(Box.createVerticalStrut(8));
        card.add(stats);
        return card;
    }

    private JComponent buildStepsPanel() {
        stepsCard = new ShadowCard(8);
        stepsCard.setLayout(new BorderLayout(0, 5));

        stepsPane.setEditable(false);
        stepsPane.setBackground(UiTheme.FIELD_BG);
        stepsPane.setForeground(UiTheme.TEXT);
        stepsPane.setBorder(new EmptyBorder(5, 11, 5, 11));

        JScrollPane scroll = scroll(stepsPane);
        scroll.setBorder(new LineBorder(new Color(0x1E2937), 1, true));
        scroll.getViewport().setBackground(UiTheme.FIELD_BG);

        stepsCard.add(UiTheme.cardHeader("Steps inside the data structures",
                "array  \u00b7  list  \u00b7  queue  \u00b7  stack", UiTheme.ACCENT),
                BorderLayout.NORTH);
        stepsCard.add(scroll, BorderLayout.CENTER);
        return stepsCard;
    }

    /** صف من زرارين متساويين. */
    private JComponent row(JComponent left, JComponent right) {
        JPanel row = new JPanel(new GridLayout(1, 2, 7, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        row.setPreferredSize(new Dimension(200, 32));
        row.add(left);
        row.add(right);
        return row;
    }

    private JComponent listScroll(DefaultListModel<String> model, float fontSize) {
        JList<String> list = new JList<>(model);
        list.setFont(UiTheme.font(fontSize));
        list.setFixedCellHeight(21);
        list.setBackground(UiTheme.FIELD_BG);
        list.setForeground(new Color(0xD5DEEA));
        list.setSelectionBackground(new Color(0x2C4A7C));
        list.setSelectionForeground(Color.WHITE);

        JScrollPane scroll = scroll(list);
        scroll.setBorder(new LineBorder(new Color(0x1E2937), 1, true));
        scroll.getViewport().setBackground(UiTheme.FIELD_BG);
        return scroll;
    }

    private JScrollPane scroll(JComponent view) {
        JScrollPane scroll = new JScrollPane(view);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scroll.getVerticalScrollBar().setUI(new DarkScrollBarUI());
        scroll.getVerticalScrollBar().setUnitIncrement(20);
        scroll.setPreferredSize(new Dimension(280, 10));
        return scroll;
    }

    /**
     * عرض الأعمدة وارتفاع لوحة الخطوات نسبة من مقاس النافذة،
     * عشان الشكل يفضل متوازن من 1024x700 لحد الشاشة الكاملة.
     */
    private void updateProportions() {
        int width = getWidth();
        int height = getHeight();
        if (width <= 0 || height <= 0) {
            return;
        }

        // أقصى عرض للمحتوى، عشان الشكل مايكبرش أوي على الشاشة الكبيرة
        int contentWidth = Math.min(width, 2400);
        int pad = Math.max(0, (width - contentWidth) / 2);
        if (pad != sidePad) {
            sidePad = pad;
            headerPanel.setBorder(new EmptyBorder(2, 4 + pad, 2, 4 + pad));
            stepsPanel.setBorder(new EmptyBorder(0, pad, 0, pad));
            bodyWrap.setBorder(new EmptyBorder(0, pad, 0, pad));
            revalidate();
        }

        boolean showTags = width >= 1400;
        for (JComponent tag : costTags) {
            if (tag.isVisible() != showTags) {
                tag.setVisible(showTags);
            }
        }

        int controlsWidth = (int) UiTheme.clamp(contentWidth * 0.18, 250, 330);
        int simulatorWidth = (int) UiTheme.clamp(contentWidth * 0.35, 380, 700);
        int stepsHeight = (int) UiTheme.clamp(height * 0.20, 112, 200);

        boolean compact = height < 800;

        // ارتفاع الكروت بيتبع ارتفاع النافذة، عشان العمود يدخل من غير سكرول
        int customerHeight = (int) UiTheme.clamp(height * 0.155, 132, 152);
        int queueHeight = (int) UiTheme.clamp(height * 0.11, 78, 108);
        int bookingsHeight = (int) UiTheme.clamp(height * 0.125, 96, 124);
        int actionsHeight = (int) UiTheme.clamp(height * 0.19, 132, 178);
        int heightsKey = customerHeight * 31 + queueHeight * 17 + bookingsHeight * 7
                + actionsHeight;
        boolean heightsChanged = heightsKey != cardHeights;
        cardHeights = heightsKey;

        boolean changed = heightsChanged
                || controlsScroll.getPreferredSize().width != controlsWidth
                || simulatorScroll.getPreferredSize().width != simulatorWidth
                || stepsCard.getPreferredSize().height != stepsHeight;

        if (statsRow != null && statsRow.isVisible() == compact) {
            statsRow.setVisible(!compact);
            changed = true;
        }

        if (heightsChanged && customerCard != null) {
            customerCard.setPreferredSize(new Dimension(200, customerHeight));
            queueCard.setPreferredSize(new Dimension(200, queueHeight));
            bookingsCard.setPreferredSize(new Dimension(200, bookingsHeight));
            actionsCard.setPreferredSize(new Dimension(200, actionsHeight));
        }

        if (changed) {
            controlsScroll.setPreferredSize(new Dimension(controlsWidth, 10));
            simulatorScroll.setPreferredSize(new Dimension(simulatorWidth, 10));
            stepsCard.setPreferredSize(new Dimension(10, stepsHeight));
            revalidate();
        }
    }

    // ---------- العمليات ----------

    /** ضغطة كرسي: فاضي = حجز بالاسم، محجوز = سؤال قبل الإلغاء. */
    private void onSeatClicked(int row, int col) {
        if (hall.isSeatFree(row, col)) {
            show(hall.bookSeat(nameField.getText(), row, col));
        } else {
            int answer = JOptionPane.showConfirmDialog(this,
                    "Cancel the booking on seat " + (row + 1) + "-" + (col + 1) + "?",
                    "Cancel booking", JOptionPane.YES_NO_OPTION);
            if (answer == JOptionPane.YES_OPTION) {
                show(hall.cancelBooking(row, col));
            }
        }
    }

    /** بيعرض نتيجة العملية في لوحة الخطوات، وبعدها بيحدّث كل الشاشة. */
    private void show(OperationResult result) {
        try {
            stepsDoc.remove(0, stepsDoc.getLength());
            append(result.getTitle(), UiTheme.ACCENT, true);
            append("\n", UiTheme.TEXT, false);

            int number = 1;
            for (String step : result.getSteps()) {
                append(number + ".   " + step + "\n", new Color(0xC9D3E0), false);
                number++;
            }

            append(result.getMessage(),
                    result.isSuccess() ? UiTheme.OK : new Color(0xD9705F), true);
            stepsPane.setCaretPosition(0);
        } catch (BadLocationException ignored) {
            // اللوحة بنكتب فيها من هنا بس
        }
        refresh();
    }

    private void append(String text, Color color, boolean bold) throws BadLocationException {
        SimpleAttributeSet attributes = new SimpleAttributeSet();
        StyleConstants.setForeground(attributes, color);
        StyleConstants.setBold(attributes, bold);
        StyleConstants.setFontFamily(attributes, UiTheme.mono(12f).getFamily());
        StyleConstants.setFontSize(attributes, 12);
        stepsDoc.insertString(stepsDoc.getLength(), text, attributes);
    }

    /** مكان الكرسي في المصفوفة، زي seats[0][0]. */
    private String seatIndex(int row, int col) {
        return "seats[" + row + "][" + col + "]";
    }

    /** بيحط مكان الكرسي في رسالة البحث. */
    private OperationResult withSeatIndex(OperationResult result, String name) {
        BookingNode found = hall.getBookings().searchByName(name == null ? "" : name.trim());
        if (!result.isSuccess() || found == null) {
            return result;
        }
        String text = result.getMessage();
        String end = text.endsWith(".") ? "." : "";
        if (end.length() > 0) {
            text = text.substring(0, text.length() - 1);
        }
        return OperationResult.ok(result.getTitle(),
                text + " (" + seatIndex(found.getRow(), found.getCol()) + ")" + end,
                result.getSteps());
    }

    /** بيقرا الحالة من الهياكل ويحدّث القوائم والعدّادات والمحاكاة. */
    private void refresh() {
        hallPanel.repaint();

        bookingModel.clear();
        BookingNode node = hall.getBookings().getHead();
        int index = 1;
        while (node != null) {
            bookingModel.addElement(index + ". " + node.getCustomerName()
                    + "  seat " + (node.getRow() + 1) + "-" + (node.getCol() + 1)
                    + "  " + seatIndex(node.getRow(), node.getCol()));
            node = node.getNext();
            index++;
        }

        queueModel.clear();
        String[] waiting = hall.getWaitingQueue().toArray();
        for (int i = 0; i < waiting.length; i++) {
            queueModel.addElement((i + 1) + ".   " + waiting[i]);
        }

        freeChip.setValue(hall.freeCount());
        bookedChip.setValue(hall.bookedCount());
        waitingChip.setValue(waiting.length);
        simulator.refresh();
    }

    /** بيملا القاعة ببيانات جاهزة (وضع --demo). */
    private void seed() {
        String[] names = {"Sara Ibrahim", "Mona Samir", "Karim Fathy", "Nour Adel",
                "Hassan Ali", "Yasmin Tarek", "Omar Khaled", "Dina Mahmoud",
                "Ahmed Sobhy", "Rania Fouad", "Tamer Nabil", "Salma Hosny",
                "Mostafa Adel", "Aya Gamal", "Khaled Rami", "Heba Saeed"};
        int[][] places = {
                {0, 0}, {0, 1}, {0, 2}, {0, 4}, {0, 6}, {0, 7},
                {1, 0}, {1, 1}, {1, 2}, {1, 5}, {1, 6},
                {2, 0}, {2, 1}, {2, 3}, {2, 4}, {2, 6}
        };
        for (int i = 0; i < places.length; i++) {
            hall.bookSeat(names[i], places[i][0], places[i][1]);
        }
        hall.cancelBooking(2, 3);
        hall.cancelBooking(1, 6);
        show(hall.cancelBooking(0, 7));
        hall.addToWaitingQueue("Farida Samy");
        hall.addToWaitingQueue("Youssef Emad");
        refresh();
    }

    /** شارة صغيرة بتكلفة العملية: O(1) أو O(n). */
    private static final class CostTag extends JComponent {

        private static final long serialVersionUID = 1L;

        private final String cost;

        CostTag(String cost) {
            this.cost = cost;
            setPreferredSize(new Dimension(34, 32));
            setMaximumSize(new Dimension(34, 32));
            setMinimumSize(new Dimension(34, 32));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            boolean constant = cost.startsWith("O(1");
            Color tint = constant ? UiTheme.OK : UiTheme.WARN;
            g2.setColor(new Color(tint.getRed(), tint.getGreen(), tint.getBlue(), 30));
            g2.fillRoundRect(0, (getHeight() - 17) / 2, getWidth(), 17, 9, 9);
            g2.setColor(tint);
            g2.drawRoundRect(0, (getHeight() - 17) / 2, getWidth() - 1, 17, 9, 9);

            g2.setFont(UiTheme.bold(9f));
            FontMetrics metrics = g2.getFontMetrics();
            g2.drawString(cost, (getWidth() - metrics.stringWidth(cost)) / 2,
                    (getHeight() - 17) / 2 + 12);
            g2.dispose();
        }
    }

    /** عدّاد صغير: اسم الرقم فوق، والرقم تحته. */
    private static final class StatChip extends JComponent {
        private static final long serialVersionUID = 1L;

        private final String label;
        private final Color color;
        private String value = "0";

        StatChip(String label, Color color) {
            this.label = label;
            this.color = color;
            setPreferredSize(new Dimension(60, 44));
        }

        void setValue(int number) {
            String text = String.valueOf(number);
            if (!text.equals(value)) {
                value = text;
                repaint();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            g2.setColor(new Color(0x0D141C));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
            g2.setColor(new Color(0x22303F));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);

            g2.setFont(UiTheme.bold(8.5f));
            FontMetrics labelMetrics = g2.getFontMetrics();
            g2.setColor(UiTheme.TEXT_DIM);
            g2.drawString(label.toUpperCase(), 7, 12);

            g2.setFont(UiTheme.bold(16));
            g2.setColor(color);
            g2.drawString(value, 7, getHeight() - 8);

            g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 90));
            g2.fillRect(0, getHeight() - 3, 12, 2);
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        final boolean demo = args.length > 0 && args[0].equalsIgnoreCase("--demo");
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                CinemaHall hall = new CinemaHall(5, 8, 30, 30);
                new CinemaBookingGUI(hall, demo).setVisible(true);
            }
        });
    }
}
