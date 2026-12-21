package core;

/**
 * سيناريو جاهز للعرض التقديمي على الكونسول.
 */

import java.util.List;

public class Demo {
    public static void main(String[] args) {
        CinemaHall hall = new CinemaHall(5, 8, 30, 30);

        System.out.println("=== 1. Empty hall (special case: empty structure) ===");
        System.out.print(hall.getSeatMap().toText());
        System.out.println("Free: " + hall.freeCount() + "    Booked: " + hall.bookedCount());

        System.out.println();
        System.out.println("=== 2. Booking seats (2D array + linked list) ===");
        print(hall.bookSeat("Sara Ibrahim", 0, 0));

        System.out.println();
        System.out.println("=== 3. Special cases (seat already booked / invalid seat) ===");
        print(hall.bookSeat("Ali Hassan", 0, 0));
        print(hall.bookSeat("Ali Hassan", 99, 99));

        System.out.println();
        System.out.println("=== 4. Filling the hall ===");
        String[] names = {"Mona Samir", "Karim Fathy", "Nour Adel", "Hassan Ali",
                "Yasmin Tarek", "Omar Khaled", "Dina Mahmoud", "Ahmed Sobhy",
                "Rania Fouad", "Tamer Nabil", "Salma Hosny", "Mostafa Adel",
                "Aya Gamal", "Khaled Rami", "Heba Saeed", "Mahmoud Fathy",
                "Reem Ashraf", "Bassem Nabil", "Hala Zaki", "Sherif Amin",
                "Nada Youssef", "Amr Gamal", "Doaa Hany", "Ibrahim Saad",
                "Marwa Ali", "Fady Naguib", "Ghada Sami", "Hany Mostafa",
                "Inas Farid", "Joseph Sameh", "Kholoud Adel", "Laila Hatem",
                "Maged Fouad", "Nabil Rushdy", "Ola Kamal", "Peter Hany",
                "Ramy Tarek", "Soha Ezz", "Tarek Saleh"};
        int index = 0;
        for (int r = 0; r < hall.getRows(); r++) {
            for (int c = 0; c < hall.getCols(); c++) {
                if (hall.isSeatFree(r, c) && index < names.length) {
                    hall.bookSeat(names[index], r, c);
                    index++;
                }
            }
        }
        System.out.println("Free: " + hall.freeCount() + "    Booked: " + hall.bookedCount());
        System.out.println("Hall is full: " + hall.isFull());

        System.out.println();
        System.out.println("=== 5. Hall is full, customers wait in the queue ===");
        print(hall.bookSeat("Farida Samy", 0, 0));
        print(hall.bookSeat("Youssef Emad", 0, 0));
        System.out.println("Waiting queue:");
        hall.getWaitingQueue().display();

        System.out.println();
        System.out.println("=== 6. Cancel a booking (stack push + queue dequeue) ===");
        print(hall.cancelBooking(2, 3));

        System.out.println();
        System.out.println("=== 7. Restore the last cancellation (special case: seat taken) ===");
        print(hall.restoreLastCancellation());

        System.out.println();
        System.out.println("=== 8. Search by name (linked list walk) ===");
        print(hall.searchBooking("Sara Ibrahim"));
        print(hall.searchBooking("Nobody Here"));

        System.out.println();
        System.out.println("=== 9. Final state ===");
        System.out.print(hall.getSeatMap().toText());
        System.out.println("Free: " + hall.freeCount() + "    Booked: " + hall.bookedCount()
                + "    Waiting: " + hall.getWaitingQueue().size());
    }

    private static void print(OperationResult result) {
        List<String> steps = result.getSteps();
        for (int i = 0; i < steps.size(); i++) {
            System.out.println("   " + (i + 1) + ". " + steps.get(i));
        }
        System.out.println("   -> " + result.getMessage());
    }
}
