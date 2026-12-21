package core;

/**
 * اختبارات كل حالات الهياكل الأربعة، وبيطبع PASS أو FAIL لكل حالة.
 */
public class AllCasesTest {
    private static int total = 0;
    private static int passed = 0;
    private static final StringBuilder LOG = new StringBuilder();

    public static void main(String[] args) {
        System.out.println(runReport());
    }

    public static String runReport() {
        total = 0;
        passed = 0;
        LOG.setLength(0);

        section("1. 2D ARRAY   (ArraySeatMap)");
        testArray();

        section("2. LINKED LIST   (BookingList)");
        testList();

        section("3. QUEUE   (SeatQueue)");
        testQueue();

        section("4. STACK   (CancelledStack)");
        testStack();

        section("5. ALL OPERATIONS TOGETHER   (CinemaHall)");
        testHall();

        LOG.append("\n==================================================\n");
        LOG.append("TOTAL CASES : ").append(total).append("\n");
        LOG.append("PASSED      : ").append(passed).append("\n");
        LOG.append("FAILED      : ").append(total - passed).append("\n");
        LOG.append("RESULT      : ")
           .append(total == passed ? "ALL CASES PASSED" : "SOME CASES FAILED")
           .append("\n==================================================\n");
        return LOG.toString();
    }

    private static void testArray() {
        ArraySeatMap map = new ArraySeatMap(3, 4);

        check("new map: total seats = 12", map.getTotalSeats() == 12);
        check("new map: every seat is free", map.freeCount() == 12);
        check("new map: isEmpty = true", map.isEmpty());
        check("new map: isFull = false", !map.isFull());

        check("isValid(1,1) = true", map.isValid(0, 0));
        check("isValid(last seat) = true", map.isValid(2, 3));
        check("isValid(-1,0) = false", !map.isValid(-1, 0));
        check("isValid(row outside) = false", !map.isValid(3, 0));
        check("isValid(column outside) = false", !map.isValid(0, 4));

        check("isFree(free seat) = true", map.isFree(0, 0));
        check("isFree(outside the array) = false", !map.isFree(-1, -1));
        check("isBooked(free seat) = false", !map.isBooked(0, 0));
        check("getStatus(outside the array) = -1", map.getStatus(9, 9) == -1);
        check("freeInRow(valid row) = 4", map.freeInRow(0) == 4);
        check("freeInRow(outside the array) = -1", map.freeInRow(-1) == -1);

        check("markBooked(free seat) = true", map.markBooked(0, 0));
        check("after markBooked: isBooked = true", map.isBooked(0, 0));
        check("after markBooked: isFree = false", !map.isFree(0, 0));
        check("markBooked(already booked) = false", !map.markBooked(0, 0));
        check("markBooked(outside the array) = false", !map.markBooked(5, 5));

        check("markFree(booked seat) = true", map.markFree(0, 0));
        check("markFree(already free) = false", !map.markFree(0, 0));
        check("markFree(outside the array) = false", !map.markFree(5, 5));

        int[] first = map.findFirstFree();
        check("findFirstFree on an empty map = seat 1-1", first != null && first[0] == 0 && first[1] == 0);

        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 4; c++) {
                map.markBooked(r, c);
            }
        }
        check("full map: isFull = true", map.isFull());
        check("full map: freeCount = 0", map.freeCount() == 0);
        check("full map: bookedCount = 12", map.bookedCount() == 12);
        check("full map: occupancy = 100%", map.occupancyPercent() == 100);
        check("full map: findFirstFree = null", map.findFirstFree() == null);
        check("full map: isEmpty = false", !map.isEmpty());

        map.reset();
        check("reset: every seat free again", map.freeCount() == 12);
        check("reset: isEmpty = true", map.isEmpty());
    }

    private static void testList() {
        BookingList list = new BookingList();

        check("new list: isEmpty = true", list.isEmpty());
        check("new list: size = 0", list.size() == 0);
        check("new list: getHead = null", list.getHead() == null);
        check("search on an empty list = null", list.searchByName("Ali") == null);
        check("removeBySeat on an empty list = false", !list.removeBySeat(0, 0));
        check("getAt(0) on an empty list = null", list.getAt(0) == null);

        list.add("Ali", 0, 0);
        check("add into an empty list: size = 1", list.size() == 1);
        check("add into an empty list: head is Ali", "Ali".equals(list.getHead().getCustomerName()));

        list.add("Sara", 0, 1);
        check("add at the end: size = 2", list.size() == 2);
        check("add at the end: tail is Sara", "Sara".equals(list.getAt(1).getCustomerName()));
        check("add at the end: head did not move", "Ali".equals(list.getHead().getCustomerName()));

        list.addFirst("Mona", 1, 0);
        check("addFirst: head is now Mona", "Mona".equals(list.getHead().getCustomerName()));
        check("addFirst: size = 3", list.size() == 3);
        check("addFirst: the old head is now second", "Ali".equals(list.getAt(1).getCustomerName()));

        check("searchByName: found", list.searchByName("Sara") != null);
        check("searchByName: ignores upper and lower case", list.searchByName("sara") != null);
        check("searchByName: not found = null", list.searchByName("Nobody") == null);
        check("searchBySeat: found", list.searchBySeat(0, 1) != null);
        check("searchBySeat: not found = null", list.searchBySeat(2, 2) == null);

        list.add("Ali", 1, 1);
        check("the same name twice: countByName = 2", list.countByName("Ali") == 2);
        check("the same name twice: searchAllByName = 2", list.searchAllByName("Ali").size() == 2);
        check("countByName: unknown name = 0", list.countByName("Nobody") == 0);

        check("getAt(-1) = null", list.getAt(-1) == null);
        check("getAt(size) = null", list.getAt(list.size()) == null);

        int before = list.size();
        check("removeBySeat on the first node = true", list.removeBySeat(1, 0));
        check("removeBySeat on the first node: size went down", list.size() == before - 1);
        check("removeBySeat on the first node: head moved", !"Mona".equals(list.getHead().getCustomerName()));

        check("removeBySeat on the last node = true", list.removeBySeat(1, 1));
        check("removeBySeat: seat not in the list = false", !list.removeBySeat(4, 4));

        check("removeByName: removes every match", list.removeByName("Ali") == 1);
        check("removeByName: unknown name = 0", list.removeByName("Nobody") == 0);

        check("toRows returns one row per node", list.toRows().length == list.size());

        list.clear();
        check("clear: isEmpty = true", list.isEmpty());
        check("clear: size = 0", list.size() == 0);
        check("clear: toRows is empty", list.toRows().length == 0);
    }

    private static void testQueue() {
        SeatQueue queue = new SeatQueue(3);

        check("new queue: isEmpty = true", queue.isEmpty());
        check("new queue: size = 0", queue.size() == 0);
        check("dequeue on an empty queue = null", queue.dequeue() == null);
        check("peek on an empty queue = null", queue.peek() == null);
        check("positionOf on an empty queue = -1", queue.positionOf("Ali") == -1);
        check("contains on an empty queue = false", !queue.contains("Ali"));

        check("enqueue 1st = true", queue.enqueue("Ali"));
        check("enqueue 2nd = true", queue.enqueue("Sara"));
        check("enqueue 3rd = true", queue.enqueue("Mona"));
        check("queue with items: size = 3", queue.size() == 3);
        check("queue full: isFull = true", queue.isFull());
        check("enqueue when full = false", !queue.enqueue("Extra"));
        check("enqueue when full: size did not change", queue.size() == 3);

        check("peek = the first one in (Ali)", "Ali".equals(queue.peek()));
        check("contains Ali = true", queue.contains("Ali"));
        check("contains unknown = false", !queue.contains("Nobody"));
        check("positionOf Ali = 1", queue.positionOf("Ali") == 1);
        check("positionOf Mona = 3", queue.positionOf("Mona") == 3);
        check("toArray keeps the order", "Ali".equals(queue.toArray()[0])
                && "Mona".equals(queue.toArray()[2]));

        check("dequeue returns the first one in (FIFO)", "Ali".equals(queue.dequeue()));
        check("after dequeue: size = 2", queue.size() == 2);
        check("after dequeue: frontIndex moved to 1", queue.frontIndex() == 1);

        queue.enqueue("Hany");
        check("circular queue: the rear wrapped to index 0", queue.rearIndex() == 0);
        check("circular queue: order is still FIFO", "Sara".equals(queue.toArray()[0])
                && "Hany".equals(queue.toArray()[2]));

        check("remove from the middle = true", queue.remove("Mona"));
        check("remove unknown name = false", !queue.remove("Nobody"));
        check("after remove: size = 2", queue.size() == 2);

        queue.clear();
        check("clear: isEmpty = true", queue.isEmpty());
        check("clear: frontIndex back to 0", queue.frontIndex() == 0);
        check("clear: rearIndex = -1", queue.rearIndex() == -1);
    }

    private static void testStack() {
        CancelledStack stack = new CancelledStack(3);

        check("new stack: isEmpty = true", stack.isEmpty());
        check("new stack: size = 0", stack.size() == 0);
        check("pop on an empty stack = null", stack.pop() == null);
        check("peek on an empty stack = null", stack.peek() == null);
        check("peekAt on an empty stack = null", stack.peekAt(1) == null);

        check("push 1st = true", stack.push(new CancelledBooking("Ali", 0, 0)));
        check("push 2nd = true", stack.push(new CancelledBooking("Sara", 0, 1)));
        check("push 3rd = true", stack.push(new CancelledBooking("Mona", 1, 0)));
        check("stack with items: size = 3", stack.size() == 3);
        check("stack full: isFull = true", stack.isFull());
        check("push when full = false", !stack.push(new CancelledBooking("Extra", 2, 2)));
        check("push when full: size did not change", stack.size() == 3);

        check("peek = the last one pushed (LIFO)", "Mona".equals(stack.peek().getCustomerName()));
        check("peekAt(2) = the one under the top", "Sara".equals(stack.peekAt(2).getCustomerName()));
        check("peekAt(9) = null", stack.peekAt(9) == null);
        check("toRows: first row is the top of the stack", stack.toRows()[0].contains("Mona"));

        check("pop returns the last one pushed (LIFO)", "Mona".equals(stack.pop().getCustomerName()));
        check("after pop: size = 2", stack.size() == 2);
        check("after pop: peek = Sara", "Sara".equals(stack.peek().getCustomerName()));

        stack.clear();
        check("clear: isEmpty = true", stack.isEmpty());
        check("clear: size = 0", stack.size() == 0);
    }

    private static void testHall() {
        CinemaHall hall = new CinemaHall(2, 2, 2, 2);

        check("book with an empty name = error", !hall.bookSeat("", 0, 0).isSuccess());
        check("book with a name of spaces = error", !hall.bookSeat("   ", 0, 0).isSuccess());
        check("book a seat outside the array = error", !hall.bookSeat("Ali", 5, 5).isSuccess());
        check("book a seat outside the array: nothing changed", hall.bookedCount() == 0);

        check("book a free seat = ok", hall.bookSeat("Ali", 0, 0).isSuccess());
        check("after booking: 1 booked and 3 free", hall.bookedCount() == 1 && hall.freeCount() == 3);
        check("after booking: the list has 1 node", hall.getBookings().size() == 1);
        check("book the same seat again = error", !hall.bookSeat("Sara", 0, 0).isSuccess());

        check("bookFirstFreeSeat = ok", hall.bookFirstFreeSeat("Sara").isSuccess());
        check("bookFirstFreeSeat took seat 1-2", hall.getBookings().searchBySeat(0, 1) != null);
        check("bookFirstFreeSeat with an empty name = error", !hall.bookFirstFreeSeat("").isSuccess());

        check("search with an empty name = error", !hall.searchBooking("").isSuccess());
        check("search an unknown name = error", !hall.searchBooking("Nobody").isSuccess());
        check("search a booked name = ok", hall.searchBooking("Ali").isSuccess());
        check("search is case insensitive", hall.searchBooking("ali").isSuccess());

        check("cancel a free seat = error", !hall.cancelBooking(1, 1).isSuccess());
        check("cancel a seat outside the array = error", !hall.cancelBooking(9, 9).isSuccess());
        check("restore with an empty stack = error", !hall.restoreLastCancellation().isSuccess());

        CinemaHall full = new CinemaHall(2, 2, 2, 2);
        full.bookSeat("Ali", 0, 0);
        full.bookSeat("Sara", 0, 1);
        full.bookSeat("Mona", 1, 0);
        full.bookSeat("Hany", 1, 1);
        check("hall full: isFull = true", full.isFull());
        check("hall full: findFirstFree = null", full.getSeatMap().findFirstFree() == null);

        check("book when full: the customer goes to the queue",
                full.bookSeat("Farida", 0, 0).isSuccess());
        check("book when full: queue size = 1", full.getWaitingQueue().size() == 1);
        check("book when full: queue holds Farida", "Farida".equals(full.getWaitingQueue().peek()));
        check("book when full: no seat was taken", full.bookedCount() == 4);

        full.bookSeat("Youssef", 0, 0);
        check("book when full: queue size = 2", full.getWaitingQueue().size() == 2);
        check("book when the queue is full too = error", !full.bookSeat("Nour", 0, 0).isSuccess());
        check("book when the queue is full: nothing was added", full.getWaitingQueue().size() == 2);

        check("addToWaitingQueue: duplicate name = error",
                !full.addToWaitingQueue("Farida").isSuccess());
        check("addToWaitingQueue: empty name = error", !full.addToWaitingQueue("").isSuccess());

        check("cancel a booked seat = ok", full.cancelBooking(0, 0).isSuccess());
        check("cancel: the stack depth = 1", full.getCancelledStack().size() == 1);
        check("cancel: the queue went down to 1", full.getWaitingQueue().size() == 1);
        check("cancel: Farida took the freed seat automatically",
                "Farida".equals(full.getBookings().searchBySeat(0, 0).getCustomerName()));
        check("cancel: the freed seat is booked again", !full.isSeatFree(0, 0));

        CinemaHall restore = new CinemaHall(2, 2, 2, 2);
        restore.bookSeat("Ali", 0, 0);
        restore.cancelBooking(0, 0);
        check("restore with a free seat = ok", restore.restoreLastCancellation().isSuccess());
        check("restore: the seat is booked again", !restore.isSeatFree(0, 0));
        check("restore: the node is back in the list", restore.getBookings().searchBySeat(0, 0) != null);
        check("restore: the stack is empty again", restore.getCancelledStack().isEmpty());

        restore.cancelBooking(0, 0);
        restore.bookSeat("Sara", 0, 0);
        check("restore when somebody else took the seat = error",
                !restore.restoreLastCancellation().isSuccess());
        check("restore failed: the record stays on the stack",
                restore.getCancelledStack().size() == 1);

        CinemaHall byName = new CinemaHall(3, 3, 3, 3);
        byName.bookSeat("Ali", 0, 0);
        byName.bookSeat("Ali", 0, 1);
        byName.bookSeat("Sara", 0, 2);
        check("cancelByName: unknown name = error", !byName.cancelByName("Nobody").isSuccess());
        check("cancelByName: empty name = error", !byName.cancelByName("").isSuccess());
        check("cancelByName: two seats = ok", byName.cancelByName("Ali").isSuccess());
        check("cancelByName: both Ali bookings removed", byName.getBookings().countByName("Ali") == 0);
        check("cancelByName: Sara is still booked", byName.getBookings().size() == 1);
        check("cancelByName: both went on the stack", byName.getCancelledStack().size() == 2);

        CinemaHall queueHall = new CinemaHall(2, 2, 3, 3);
        check("seatFirstInQueue with an empty queue = error",
                !queueHall.seatFirstInQueue().isSuccess());
        queueHall.addToWaitingQueue("Omar");
        check("seatFirstInQueue = ok", queueHall.seatFirstInQueue().isSuccess());
        check("seatFirstInQueue: the queue is empty again", queueHall.getWaitingQueue().isEmpty());
        check("seatFirstInQueue: Omar took seat 1-1",
                "Omar".equals(queueHall.getBookings().searchBySeat(0, 0).getCustomerName()));

        queueHall.bookSeat("A", 0, 1);
        queueHall.bookSeat("B", 1, 0);
        queueHall.bookSeat("C", 1, 1);
        queueHall.addToWaitingQueue("Nada");
        check("seatFirstInQueue when the hall is full = error",
                !queueHall.seatFirstInQueue().isSuccess());
        check("seatFirstInQueue when full: Nada is still waiting",
                "Nada".equals(queueHall.getWaitingQueue().peek()));

        CinemaHall clean = new CinemaHall(2, 2, 2, 2);
        clean.bookSeat("Ali", 0, 0);
        clean.addToWaitingQueue("Sara");
        clean.cancelBooking(0, 0);
        check("reset = ok", clean.resetHall().isSuccess());
        check("reset: the array is empty", clean.freeCount() == 4);
        check("reset: the list is empty", clean.getBookings().isEmpty());
        check("reset: the queue is empty", clean.getWaitingQueue().isEmpty());
        check("reset: the stack is empty", clean.getCancelledStack().isEmpty());
    }

    private static void section(String title) {
        LOG.append("\n--- ").append(title).append(" ---\n");
    }

    private static void check(String label, boolean ok) {
        total++;
        if (ok) {
            passed++;
        }
        LOG.append(ok ? "  PASS   " : "  FAIL   ").append(label).append("\n");
    }
}
