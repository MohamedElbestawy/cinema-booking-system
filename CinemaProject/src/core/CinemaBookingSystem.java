package core;

/**
 * نسخة الكونسول: قائمة اختيارات بسيطة، وكل المنطق جوه CinemaHall.
 */

import java.util.List;
import java.util.Scanner;

public class CinemaBookingSystem {
    private static final int ROWS = 5;
    private static final int COLS = 8;
    private static final int QUEUE_CAPACITY = 30;
    private static final int STACK_CAPACITY = 30;

    public static void main(String[] args) {
        CinemaHall hall = new CinemaHall(ROWS, COLS, QUEUE_CAPACITY, STACK_CAPACITY);
        Scanner input = new Scanner(System.in);
        int choice = -1;

        while (choice != 0) {
            printMenu();
            choice = readInt(input, "> ");

            switch (choice) {
                case 1:
                    showSeats(hall);
                    break;
                case 2:
                    bookSeat(hall, input);
                    break;
                case 3:
                    bookFirstFreeSeat(hall, input);
                    break;
                case 4:
                    cancelBooking(hall, input);
                    break;
                case 5:
                    show(hall.cancelByName(readLine(input, "Customer name: ")));
                    break;
                case 6:
                    show(hall.searchBooking(readLine(input, "Customer name: ")));
                    break;
                case 7:
                    showWaitingQueue(hall);
                    break;
                case 8:
                    show(hall.seatFirstInQueue());
                    break;
                case 9:
                    show(hall.restoreLastCancellation());
                    break;
                case 10:
                    showStatistics(hall);
                    break;
                case 11:
                    System.out.println();
                    System.out.println(AllCasesTest.runReport());
                    break;
                case 0:
                    System.out.println("Goodbye.");
                    break;
                default:
                    System.out.println("Invalid choice, please try again.");
            }
        }
        input.close();
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("===== CINEMA BOOKING SYSTEM =====");
        System.out.println(" 1. Show seats");
        System.out.println(" 2. Book a seat");
        System.out.println(" 3. Book the first free seat");
        System.out.println(" 4. Cancel booking (by seat)");
        System.out.println(" 5. Cancel booking (by name)");
        System.out.println(" 6. Search booking by name");
        System.out.println(" 7. Show waiting queue");
        System.out.println(" 8. Seat the first customer in the queue");
        System.out.println(" 9. Restore last cancellation");
        System.out.println("10. Show statistics");
        System.out.println("11. Run all cases test");
        System.out.println(" 0. Exit");
    }

    private static void showSeats(CinemaHall hall) {
        System.out.println();
        System.out.print(hall.getSeatMap().toText());
        System.out.println();
        System.out.println("Free: " + hall.freeCount() + "    Booked: " + hall.bookedCount());
        System.out.println();
        System.out.println("Bookings:");
        hall.getBookings().display();
    }

    private static void bookSeat(CinemaHall hall, Scanner input) {
        String name = readLine(input, "Customer name: ");
        int row = readInt(input, "Row (1-" + hall.getRows() + "): ") - 1;
        int col = readInt(input, "Column (1-" + hall.getCols() + "): ") - 1;
        show(hall.bookSeat(name, row, col));
    }

    private static void bookFirstFreeSeat(CinemaHall hall, Scanner input) {
        String name = readLine(input, "Customer name: ");
        show(hall.bookFirstFreeSeat(name));
    }

    private static void cancelBooking(CinemaHall hall, Scanner input) {
        int row = readInt(input, "Row (1-" + hall.getRows() + "): ") - 1;
        int col = readInt(input, "Column (1-" + hall.getCols() + "): ") - 1;
        show(hall.cancelBooking(row, col));
    }

    private static void showWaitingQueue(CinemaHall hall) {
        System.out.println();
        System.out.println("Waiting queue (" + hall.getWaitingQueue().size()
                + " of " + hall.getWaitingQueue().capacity() + "):");
        hall.getWaitingQueue().display();
    }

    private static void showStatistics(CinemaHall hall) {
        System.out.println();
        System.out.println(hall.statistics());
        System.out.println();
        System.out.println("Cancelled stack (newest first):");
        String[] rows = hall.getCancelledStack().toRows();
        if (rows.length == 0) {
            System.out.println("  The stack is empty.");
        } else {
            for (String row : rows) {
                System.out.println("  " + row);
            }
        }
    }

    private static void show(OperationResult result) {
        List<String> steps = result.getSteps();
        if (!steps.isEmpty()) {
            System.out.println();
            for (int i = 0; i < steps.size(); i++) {
                System.out.println("   " + (i + 1) + ". " + steps.get(i));
            }
        }
        System.out.println(result.getMessage());
    }

    private static String readLine(Scanner input, String prompt) {
        System.out.print(prompt);
        if (!input.hasNextLine()) {
            return "";
        }
        return input.nextLine().trim();
    }

    private static int readInt(Scanner input, String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!input.hasNextLine()) {
                return 0;
            }
            String line = input.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }
}
