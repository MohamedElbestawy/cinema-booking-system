package core;

/**
 * هيكل البيانات 4: مكدس (LIFO) لآخر الحجوزات الملغية.
 * top هو آخر عنصر اتلغى، وهو اللي بيترجّع أول واحد.
 */
public class CancelledStack {
    private final CancelledBooking[] items;
    private int top;

    public CancelledStack(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Stack capacity must be greater than zero.");
        }
        items = new CancelledBooking[capacity];
        top = -1;
    }

    public boolean isEmpty() {
        return top == -1;
    }

    public boolean isFull() {
        return top == items.length - 1;
    }

    public int size() {
        return top + 1;
    }

    public int capacity() {
        return items.length;
    }

    public boolean push(CancelledBooking record) {
        if (isFull()) {
            return false;
        }
        // top بيزيد الأول، فآخر حاجة دخلت هي اللي على القمة
        top++;
        items[top] = record;
        return true;
    }

    public CancelledBooking pop() {
        if (isEmpty()) {
            return null;
        }
        CancelledBooking record = items[top];
        items[top] = null;
        top--;
        return record;
    }

    public CancelledBooking peek() {
        if (isEmpty()) {
            return null;
        }
        return items[top];
    }

    public CancelledBooking peekAt(int depthFromTop) {
        int index = top - (depthFromTop - 1);
        if (index < 0 || index > top) {
            return null;
        }
        return items[index];
    }

    public void clear() {
        for (int i = 0; i < items.length; i++) {
            items[i] = null;
        }
        top = -1;
    }

    public String[] toRows() {
        String[] rows = new String[size()];
        for (int i = 0; i < rows.length; i++) {
            CancelledBooking record = items[top - i];
            rows[i] = (i + 1) + ". " + record.getCustomerName() + "  ->  seat "
                    + (record.getRow() + 1) + "-" + (record.getCol() + 1);
        }
        return rows;
    }
}
