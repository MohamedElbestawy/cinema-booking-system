package core;

/**
 * سجل إلغاء واحد: اسم العميل ومكان الكرسي.
 */
public class CancelledBooking {
    private String customerName;
    private int row;
    private int col;

    public CancelledBooking(String customerName, int row, int col) {
        this.customerName = customerName;
        this.row = row;
        this.col = col;
    }

    public String getCustomerName() { return customerName; }
    public int getRow() { return row; }
    public int getCol() { return col; }
}
