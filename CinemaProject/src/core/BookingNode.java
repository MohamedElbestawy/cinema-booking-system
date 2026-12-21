package core;

/**
 * عقدة واحدة في القائمة المرتبطة: اسم العميل، ومكان الكرسي، ومؤشر next.
 */
public class BookingNode {
    private String customerName;
    private int row;
    private int col;
    private BookingNode next;

    public BookingNode(String customerName, int row, int col) {
        this.customerName = customerName;
        this.row = row;
        this.col = col;
        this.next = null;
    }

    public String getCustomerName() { return customerName; }
    public int getRow() { return row; }
    public int getCol() { return col; }
    public BookingNode getNext() { return next; }

    public void setNext(BookingNode next) { this.next = next; }
}
