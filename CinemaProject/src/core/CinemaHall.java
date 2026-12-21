package core;

/**
 * المنسّق: كل العمليات بتتم هنا على الهياكل الأربعة، وبيرجّع OperationResult بالخطوات.
 */

import java.util.ArrayList;
import java.util.List;

public class CinemaHall {
    private final ArraySeatMap seatMap;
    private final BookingList bookings;
    private final SeatQueue waitingQueue;
    private final CancelledStack cancelledStack;

    public CinemaHall(int rows, int cols, int queueCapacity, int stackCapacity) {
        this.seatMap = new ArraySeatMap(rows, cols);
        this.bookings = new BookingList();
        this.waitingQueue = new SeatQueue(queueCapacity);
        this.cancelledStack = new CancelledStack(stackCapacity);
    }

    public ArraySeatMap getSeatMap() { return seatMap; }
    public BookingList getBookings() { return bookings; }
    public SeatQueue getWaitingQueue() { return waitingQueue; }
    public CancelledStack getCancelledStack() { return cancelledStack; }

    public int getRows() { return seatMap.getRows(); }
    public int getCols() { return seatMap.getCols(); }
    public int freeCount() { return seatMap.freeCount(); }
    public int bookedCount() { return seatMap.bookedCount(); }
    public boolean isFull() { return seatMap.isFull(); }
    public boolean isSeatFree(int row, int col) { return seatMap.isFree(row, col); }

    public OperationResult bookSeat(String customerName, int row, int col) {
        String title = "BOOK SEAT";
        List<String> steps = new ArrayList<String>();

        String name = (customerName == null) ? "" : customerName.trim();
        if (name.isEmpty()) {
            return OperationResult.error(title, "Type the customer name first.",
                    single("No name was typed, so nothing changed."));
        }

        if (!seatMap.isValid(row, col)) {
            steps.add("Array: row " + (row + 1) + " / column " + (col + 1)
                    + " is outside the array.");
            return OperationResult.error(title,
                    "Invalid seat. Row must be 1-" + getRows()
                            + " and column must be 1-" + getCols() + ".", steps);
        }

        if (seatMap.isFull()) {
            steps.add("Array: no free cell is left, the hall is full.");
            steps.add("Queue: the customer is added to the waiting queue instead.");
            OperationResult queued = addToWaitingQueue(name);
            if (!queued.isSuccess()) {
                return OperationResult.error(title, queued.getMessage(),
                        merge(steps, queued.getSteps()));
            }
            return OperationResult.ok(title, queued.getMessage(), merge(steps, queued.getSteps()));
        }

        if (!seatMap.isFree(row, col)) {
            steps.add("Array: seats[" + row + "][" + col + "] = 1, row " + (row + 1)
                    + ", column " + (col + 1) + " is already booked.");
            return OperationResult.error(title,
                    "Seat " + (row + 1) + "-" + (col + 1) + " is already booked.", steps);
        }

        steps.add("Array: seats[" + row + "][" + col + "] = 0, row " + (row + 1)
                + ", column " + (col + 1) + " is free.");
        seatMap.markBooked(row, col);
        steps.add("Array: seats[" + row + "][" + col + "] = 1, marked as booked.");

        int before = bookings.size();
        bookings.add(name, row, col);
        steps.add("List: node \"" + name + "\" added at the end, size "
                + before + " -> " + bookings.size() + ".");

        return OperationResult.ok(title,
                name + " booked seat " + (row + 1) + "-" + (col + 1) + ".", steps);
    }

    public OperationResult bookFirstFreeSeat(String customerName) {
        String title = "BOOK FIRST FREE SEAT";
        List<String> steps = new ArrayList<String>();

        String name = (customerName == null) ? "" : customerName.trim();
        if (name.isEmpty()) {
            return OperationResult.error(title, "Type the customer name first.",
                    single("No name was typed, so nothing changed."));
        }

        int[] free = seatMap.findFirstFree();
        if (free == null) {
            steps.add("Array: scanned every cell, the hall is full.");
            steps.add("Queue: the customer is added to the waiting queue instead.");
            OperationResult queued = addToWaitingQueue(name);
            if (!queued.isSuccess()) {
                return OperationResult.error(title, queued.getMessage(),
                        merge(steps, queued.getSteps()));
            }
            return OperationResult.ok(title, queued.getMessage(), merge(steps, queued.getSteps()));
        }

        steps.add("Array: scanned the cells row by row and found seats[" + free[0] + "]["
                + free[1] + "] = 0.");
        return bookSeat(name, free[0], free[1]);
    }

    public OperationResult addToWaitingQueue(String customerName) {
        String title = "WAITING QUEUE";
        List<String> steps = new ArrayList<String>();

        String name = (customerName == null) ? "" : customerName.trim();
        if (name.isEmpty()) {
            return OperationResult.error(title, "Type the customer name first.",
                    single("No name was typed, so nothing changed."));
        }

        if (waitingQueue.contains(name)) {
            steps.add("Queue: \"" + name + "\" is already waiting at position "
                    + waitingQueue.positionOf(name) + ".");
            return OperationResult.error(title,
                    name + " is already in the waiting queue.", steps);
        }

        int before = waitingQueue.size();
        if (!waitingQueue.enqueue(name)) {
            steps.add("Queue: the array is full, the customer cannot be added.");
            return OperationResult.error(title, "The waiting queue is full.", steps);
        }
        steps.add("Queue: enqueue at the rear, size " + before + " -> " + waitingQueue.size() + ".");
        steps.add("Queue: " + name + " is at position " + waitingQueue.size()
                + " (array index " + waitingQueue.rearIndex() + ").");

        return OperationResult.ok(title,
                name + " was added to the waiting queue (position "
                        + waitingQueue.size() + ").", steps);
    }

    public OperationResult seatFirstInQueue() {
        String title = "SEAT FIRST IN QUEUE";
        List<String> steps = new ArrayList<String>();

        if (waitingQueue.isEmpty()) {
            steps.add("Queue: empty, nobody is waiting.");
            return OperationResult.error(title, "The waiting queue is empty.", steps);
        }

        int[] free = seatMap.findFirstFree();
        if (free == null) {
            steps.add("Array: no free cell is left, the hall is full.");
            steps.add("Queue: \"" + waitingQueue.peek() + "\" stays at the front.");
            return OperationResult.error(title,
                    "The hall is full, so " + waitingQueue.peek() + " keeps waiting.", steps);
        }

        String next = waitingQueue.dequeue();
        steps.add("Queue: dequeue \"" + next + "\" from the front, size is now "
                + waitingQueue.size() + ".");
        steps.add("Array: seats[" + free[0] + "][" + free[1] + "] = 0, row " + (free[0] + 1)
                + ", column " + (free[1] + 1) + " is the first free seat.");

        OperationResult booked = bookSeat(next, free[0], free[1]);
        return OperationResult.ok(title,
                next + " came off the waiting queue and took seat "
                        + (free[0] + 1) + "-" + (free[1] + 1) + ".",
                merge(steps, booked.getSteps()));
    }

    public OperationResult cancelBooking(int row, int col) {
        // الإلغاء بيمس المصفوفة والقائمة والمكدس، وبعدها بيقعد أول واحد في الطابور
        String title = "CANCEL BOOKING";
        List<String> steps = new ArrayList<String>();

        if (!seatMap.isValid(row, col)) {
            steps.add("Array: row " + (row + 1) + " / column " + (col + 1)
                    + " is outside the array.");
            return OperationResult.error(title, "Invalid seat.", steps);
        }

        if (seatMap.isFree(row, col)) {
            steps.add("Array: seats[" + row + "][" + col + "] = 0, nothing is booked on row "
                    + (row + 1) + ", column " + (col + 1) + ".");
            return OperationResult.error(title,
                    "Seat " + (row + 1) + "-" + (col + 1) + " is not booked.", steps);
        }

        BookingNode node = bookings.searchBySeat(row, col);
        String name = (node != null) ? node.getCustomerName() : "Unknown customer";
        steps.add("List: found node \"" + name + "\" on seat "
                + (row + 1) + "-" + (col + 1) + ".");

        bookings.removeBySeat(row, col);
        steps.add("List: node removed, size is now " + bookings.size() + ".");

        seatMap.markFree(row, col);
        steps.add("Array: seats[" + row + "][" + col + "] = 0, seat "
                + (row + 1) + "-" + (col + 1) + " is free again.");

        StringBuilder message = new StringBuilder();
        message.append("Booking of ").append(name).append(" on seat ")
               .append(row + 1).append("-").append(col + 1).append(" was cancelled.");

        if (cancelledStack.push(new CancelledBooking(name, row, col))) {
            steps.add("Stack: push \"" + name + "\", depth is now " + cancelledStack.size() + ".");
        } else {
            steps.add("Stack: full, this cancellation cannot be restored later.");
        }

        if (!waitingQueue.isEmpty()) {
            int queueBefore = waitingQueue.size();
            String next = waitingQueue.dequeue();
            steps.add("Queue: dequeue \"" + next + "\" from the front, size "
                    + queueBefore + " -> " + waitingQueue.size() + ".");

            seatMap.markBooked(row, col);
            steps.add("Array: seats[" + row + "][" + col + "] = 1 for " + next + ".");

            bookings.add(next, row, col);
            steps.add("List: node \"" + next + "\" added, size is now "
                    + bookings.size() + ".");

            message.append("\n").append(next)
                   .append(" was first in the waiting queue and took seat ")
                   .append(row + 1).append("-").append(col + 1).append(" automatically.");
        } else {
            steps.add("Queue: empty, so the seat stays free for the next booking.");
        }

        return OperationResult.ok(title, message.toString(), steps);
    }

    public OperationResult cancelByName(String customerName) {
        String title = "CANCEL BY NAME";
        List<String> steps = new ArrayList<String>();

        String name = (customerName == null) ? "" : customerName.trim();
        if (name.isEmpty()) {
            return OperationResult.error(title, "Type the customer name first.",
                    single("No name was typed, so nothing changed."));
        }

        List<BookingNode> matches = bookings.searchAllByName(name);
        if (matches.isEmpty()) {
            steps.add("List: walked every node, no node holds \"" + name + "\".");
            return OperationResult.error(title, "No booking found for \"" + name + "\".", steps);
        }

        steps.add("List: found " + matches.size() + " node(s) for \"" + name + "\".");

        List<int[]> seats = new ArrayList<int[]>();
        for (BookingNode node : matches) {
            seats.add(new int[] { node.getRow(), node.getCol() });
        }

        StringBuilder message = new StringBuilder();
        for (int i = 0; i < seats.size(); i++) {
            OperationResult one = cancelBooking(seats.get(i)[0], seats.get(i)[1]);
            steps.addAll(one.getSteps());
            if (i > 0) {
                message.append("\n");
            }
            message.append(one.getMessage());
        }
        return OperationResult.ok(title, message.toString(), steps);
    }

    public OperationResult restoreLastCancellation() {
        String title = "RESTORE CANCELLATION";
        List<String> steps = new ArrayList<String>();

        if (cancelledStack.isEmpty()) {
            steps.add("Stack: empty, nothing to restore.");
            return OperationResult.error(title, "There is no cancellation to restore.", steps);
        }

        CancelledBooking last = cancelledStack.peek();
        int row = last.getRow();
        int col = last.getCol();
        steps.add("Stack: peek gives \"" + last.getCustomerName() + "\" on seat "
                + (row + 1) + "-" + (col + 1) + ".");

        if (!seatMap.isFree(row, col)) {
            BookingNode holder = bookings.searchBySeat(row, col);
            String who = (holder != null) ? holder.getCustomerName() : "another customer";
            steps.add("Array: seats[" + row + "][" + col + "] = 1, seat "
                    + (row + 1) + "-" + (col + 1) + " was taken by " + who + ".");
            steps.add("Stack: the record stays on the stack, nothing changed.");
            return OperationResult.error(title,
                    "Cannot restore: seat " + (row + 1) + "-" + (col + 1)
                            + " is now booked by " + who + ".", steps);
        }

        cancelledStack.pop();
        steps.add("Stack: pop, depth is now " + cancelledStack.size() + ".");

        seatMap.markBooked(row, col);
        steps.add("Array: seats[" + row + "][" + col + "] = 1, seat "
                + (row + 1) + "-" + (col + 1) + " is booked again.");

        bookings.add(last.getCustomerName(), row, col);
        steps.add("List: node \"" + last.getCustomerName() + "\" added, size is now "
                + bookings.size() + ".");

        return OperationResult.ok(title,
                "Booking of " + last.getCustomerName() + " was restored on seat "
                        + (row + 1) + "-" + (col + 1) + ".", steps);
    }

    public OperationResult searchBooking(String customerName) {
        String title = "SEARCH BY NAME";
        List<String> steps = new ArrayList<String>();

        String name = (customerName == null) ? "" : customerName.trim();
        if (name.isEmpty()) {
            return OperationResult.error(title, "Type a name to search for.",
                    single("No name was typed."));
        }

        if (bookings.isEmpty()) {
            steps.add("List: head = null, the list is empty.");
            return OperationResult.error(title, "No booking found for \"" + name + "\".", steps);
        }

        int visited = 0;
        BookingNode current = bookings.getHead();
        BookingNode found = null;
        while (current != null) {
            visited++;
            if (current.getCustomerName().equalsIgnoreCase(name)) {
                found = current;
                break;
            }
            current = current.getNext();
        }

        if (found == null) {
            steps.add("List: walked " + visited + " node(s) and reached the end.");
            return OperationResult.error(title, "No booking found for \"" + name + "\".", steps);
        }

        int total = bookings.countByName(name);
        steps.add("List: walked " + visited + " node(s) and found the name.");
        steps.add("List: the node holds row " + (found.getRow() + 1)
                + ", column " + (found.getCol() + 1) + ".");

        String message = found.getCustomerName() + " is on seat "
                + (found.getRow() + 1) + "-" + (found.getCol() + 1) + ".";
        if (total > 1) {
            steps.add("List: the name holds " + total + " bookings in total.");
            message = message + " (" + total + " bookings under this name)";
        }
        return OperationResult.ok(title, message, steps);
    }

    public OperationResult resetHall() {
        String title = "RESET HALL";
        List<String> steps = new ArrayList<String>();
        steps.add("Array: every cell set back to 0, " + seatMap.getTotalSeats() + " seats freed.");
        steps.add("List: head = null, " + bookings.size() + " node(s) removed.");
        steps.add("Queue: front = 0, count = 0, " + waitingQueue.size() + " customer(s) removed.");
        steps.add("Stack: top = -1, " + cancelledStack.size() + " record(s) removed.");

        seatMap.reset();
        bookings.clear();
        waitingQueue.clear();
        cancelledStack.clear();

        return OperationResult.ok(title, "The hall is empty again.", steps);
    }

    public String statistics() {
        return "Total seats  : " + seatMap.getTotalSeats() + "\n"
                + "Booked seats : " + bookedCount() + "  (" + seatMap.occupancyPercent() + "%)\n"
                + "Free seats   : " + freeCount() + "\n"
                + "Waiting queue: " + waitingQueue.size() + " of " + waitingQueue.capacity() + "\n"
                + "Cancellations: " + cancelledStack.size() + " of " + cancelledStack.capacity() + "\n"
                + "Hall is full : " + (isFull() ? "yes" : "no");
    }

    private static List<String> single(String line) {
        List<String> steps = new ArrayList<String>();
        steps.add(line);
        return steps;
    }

    private static List<String> merge(List<String> first, List<String> second) {
        List<String> all = new ArrayList<String>(first);
        all.addAll(second);
        return all;
    }
}
