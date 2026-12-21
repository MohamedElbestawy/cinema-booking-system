package core;

/**
 * هيكل البيانات 3: طابور دائري (FIFO) بأسماء المنتظرين.
 * front هو أول واحد في الطابور، و count عدد المنتظرين، والسعة ثابتة.
 */
public class SeatQueue {
    private final String[] names;
    private int front;
    private int count;

    public SeatQueue(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Queue capacity must be greater than zero.");
        }
        names = new String[capacity];
        front = 0;
        count = 0;
    }

    public boolean isEmpty() {
        return count == 0;
    }

    public boolean isFull() {
        return count == names.length;
    }

    public int size() {
        return count;
    }

    public int capacity() {
        return names.length;
    }

    public int frontIndex() {
        return front;
    }

    public int rearIndex() {
        return isEmpty() ? -1 : (front + count - 1) % names.length;
    }

    public boolean enqueue(String customerName) {
        if (isFull()) {
            return false;
        }
        // الطابور دائري: لو rear عدّى آخر المصفوفة بيرجع لأول خانة
        int rear = (front + count) % names.length;
        names[rear] = customerName;
        count++;
        return true;
    }

    public String dequeue() {
        if (isEmpty()) {
            return null;
        }
        String name = names[front];
        names[front] = null;
        // front بيتقدّم خطوة، ولو وصل للآخر بيلف لأول خانة
        front = (front + 1) % names.length;
        count--;
        return name;
    }

    public String peek() {
        if (isEmpty()) {
            return null;
        }
        return names[front];
    }

    public boolean contains(String customerName) {
        for (int i = 0; i < count; i++) {
            String name = names[(front + i) % names.length];
            if (name != null && name.equalsIgnoreCase(customerName)) {
                return true;
            }
        }
        return false;
    }

    public int positionOf(String customerName) {
        for (int i = 0; i < count; i++) {
            String name = names[(front + i) % names.length];
            if (name != null && name.equalsIgnoreCase(customerName)) {
                return i + 1;
            }
        }
        return -1;
    }

    public boolean remove(String customerName) {
        int position = positionOf(customerName);
        if (position < 0) {
            return false;
        }
        String[] keep = toArray();
        clear();
        for (int i = 0; i < keep.length; i++) {
            if (i != position - 1) {
                enqueue(keep[i]);
            }
        }
        return true;
    }

    public void clear() {
        for (int i = 0; i < names.length; i++) {
            names[i] = null;
        }
        front = 0;
        count = 0;
    }

    public String[] toArray() {
        String[] out = new String[count];
        for (int i = 0; i < count; i++) {
            out[i] = names[(front + i) % names.length];
        }
        return out;
    }

    public void display() {
        if (isEmpty()) {
            System.out.println("  The waiting queue is empty.");
            return;
        }
        for (int i = 0; i < count; i++) {
            int index = (front + i) % names.length;
            System.out.printf("  %2d. %s%n", i + 1, names[index]);
        }
    }
}
