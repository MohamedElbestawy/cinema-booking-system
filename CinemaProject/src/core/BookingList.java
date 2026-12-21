package core;

/**
 * هيكل البيانات 2: القائمة المرتبطة المفردة لعقد الحجوزات.
 * الإضافة في آخر القائمة، والحذف والبحث بالمشي على العقد من الرأس (head).
 */

import java.util.ArrayList;
import java.util.List;

public class BookingList {
    private BookingNode head;
    private int size;

    public BookingList() {
        head = null;
        size = 0;
    }

    public boolean isEmpty() {
        return head == null;
    }

    public int size() {
        return size;
    }

    public BookingNode getHead() {
        return head;
    }

    public void add(String customerName, int row, int col) {
        BookingNode newNode = new BookingNode(customerName, row, col);

        if (head == null) {
            head = newNode;
        } else {
            // بنمشي لحد آخر عقدة ونوصّل الجديدة بعدها
            BookingNode current = head;
            while (current.getNext() != null) {
                current = current.getNext();
            }
            current.setNext(newNode);
        }
        size++;
    }

    public void addFirst(String customerName, int row, int col) {
        BookingNode newNode = new BookingNode(customerName, row, col);
        newNode.setNext(head);
        head = newNode;
        size++;
    }

    public BookingNode searchByName(String customerName) {
        BookingNode current = head;
        while (current != null) {
            if (current.getCustomerName().equalsIgnoreCase(customerName)) {
                return current;
            }
            current = current.getNext();
        }
        return null;
    }

    public BookingNode searchBySeat(int row, int col) {
        BookingNode current = head;
        while (current != null) {
            if (current.getRow() == row && current.getCol() == col) {
                return current;
            }
            current = current.getNext();
        }
        return null;
    }

    public List<BookingNode> searchAllByName(String customerName) {
        List<BookingNode> matches = new ArrayList<BookingNode>();
        BookingNode current = head;
        while (current != null) {
            if (current.getCustomerName().equalsIgnoreCase(customerName)) {
                matches.add(current);
            }
            current = current.getNext();
        }
        return matches;
    }

    public int countByName(String customerName) {
        return searchAllByName(customerName).size();
    }

    public BookingNode getAt(int index) {
        if (index < 0 || index >= size) {
            return null;
        }
        BookingNode current = head;
        for (int i = 0; i < index; i++) {
            current = current.getNext();
        }
        return current;
    }

    public boolean removeBySeat(int row, int col) {
        // previous بيفضل ورا current، عشان نوصّل اللي قبله باللي بعده
        BookingNode previous = null;
        BookingNode current = head;

        while (current != null) {
            if (current.getRow() == row && current.getCol() == col) {
                if (previous == null) {
                    head = current.getNext();
                } else {
                    previous.setNext(current.getNext());
                }
                current.setNext(null);
                size--;
                return true;
            }
            previous = current;
            current = current.getNext();
        }
        return false;
    }

    public int removeByName(String customerName) {
        int removed = 0;
        BookingNode previous = null;
        BookingNode current = head;

        while (current != null) {
            if (current.getCustomerName().equalsIgnoreCase(customerName)) {
                BookingNode next = current.getNext();
                if (previous == null) {
                    head = next;
                } else {
                    previous.setNext(next);
                }
                current.setNext(null);
                size--;
                removed++;
                current = next;
            } else {
                previous = current;
                current = current.getNext();
            }
        }
        return removed;
    }

    public void clear() {
        head = null;
        size = 0;
    }

    public void display() {
        if (isEmpty()) {
            System.out.println("  No bookings yet.");
            return;
        }
        BookingNode current = head;
        int index = 1;
        while (current != null) {
            System.out.printf("  %2d. %-16s -> row %d, col %d%n",
                    index, current.getCustomerName(),
                    current.getRow() + 1, current.getCol() + 1);
            current = current.getNext();
            index++;
        }
    }

    public String[] toRows() {
        String[] rows = new String[size];
        BookingNode current = head;
        int index = 0;
        while (current != null) {
            rows[index] = current.getCustomerName() + "  ->  seat "
                    + (current.getRow() + 1) + "-" + (current.getCol() + 1);
            current = current.getNext();
            index++;
        }
        return rows;
    }
}
