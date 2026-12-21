package core;

/**
 * هيكل البيانات 1: المصفوفة الثنائية الأبعاد seats[row][col].
 * كل خانة 0 (فاضي) أو 1 (محجوز)، والوصول لأي كرسي O(1).
 */
public class ArraySeatMap {
    public static final int FREE = 0;
    public static final int BOOKED = 1;

    private final int rows;
    private final int cols;
    private final int[][] seats;

    public ArraySeatMap(int rows, int cols) {
        if (rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException("Rows and columns must be greater than zero.");
        }
        this.rows = rows;
        this.cols = cols;
        this.seats = new int[rows][cols];
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public int getTotalSeats() {
        return rows * cols;
    }

    public boolean isValid(int row, int col) {
        return row >= 0 && row < rows && col >= 0 && col < cols;
    }

    public boolean isFree(int row, int col) {
        return isValid(row, col) && seats[row][col] == FREE;
    }

    public boolean isBooked(int row, int col) {
        return isValid(row, col) && seats[row][col] == BOOKED;
    }

    public int getStatus(int row, int col) {
        return isValid(row, col) ? seats[row][col] : -1;
    }

    public boolean markBooked(int row, int col) {
        if (!isFree(row, col)) {
            return false;
        }
        // الحجز كله هنا: الخانة بتتحول من 0 لـ 1
        seats[row][col] = BOOKED;
        return true;
    }

    public boolean markFree(int row, int col) {
        if (!isBooked(row, col)) {
            return false;
        }
        seats[row][col] = FREE;
        return true;
    }

    public int[] findFirstFree() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (seats[r][c] == FREE) {
                    return new int[] { r, c };
                }
            }
        }
        return null;
    }

    public int freeInRow(int row) {
        if (row < 0 || row >= rows) {
            return -1;
        }
        int free = 0;
        for (int c = 0; c < cols; c++) {
            if (seats[row][c] == FREE) {
                free++;
            }
        }
        return free;
    }

    public int freeCount() {
        int free = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (seats[r][c] == FREE) {
                    free++;
                }
            }
        }
        return free;
    }

    public int bookedCount() {
        return getTotalSeats() - freeCount();
    }

    public boolean isFull() {
        return freeCount() == 0;
    }

    public boolean isEmpty() {
        return freeCount() == getTotalSeats();
    }

    public int occupancyPercent() {
        return (int) Math.round(bookedCount() * 100.0 / getTotalSeats());
    }

    public void reset() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                seats[r][c] = FREE;
            }
        }
    }

    public String toText() {
        StringBuilder text = new StringBuilder();
        text.append("      ");
        for (int c = 0; c < cols; c++) {
            text.append(String.format("%3d ", c + 1));
        }
        text.append("\n");

        for (int r = 0; r < rows; r++) {
            text.append(String.format("%3d  ", r + 1));
            for (int c = 0; c < cols; c++) {
                text.append(seats[r][c] == FREE ? " [ ]" : " [X]");
            }
            text.append("\n");
        }
        return text.toString();
    }
}
