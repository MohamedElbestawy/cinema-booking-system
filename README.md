# Cinema Booking System

A cinema seat booking system in Java, with a console version and a Swing GUI. It was built as a Data Structures & Algorithms course project by a team of three students.

The code is in the [`CinemaProject`](CinemaProject) folder.

## What it does

- Draws the hall as a grid of seats and keeps the state of every seat.
- Books a seat for a customer by name, or books the first free seat.
- When the hall is full, the customer goes to a waiting list. When a booking is cancelled, the first person in the waiting list gets the seat.
- Cancels a booking and keeps the last cancellations, most recent first.
- The GUI shows the four data structures on the side and updates them after every operation, with a line under the seats that explains the steps of the last operation.
- The GUI has a Compare button that compares insert, delete and search on the four structures.

## Data structures used

| Structure | File | What it stores |
| --- | --- | --- |
| 2D array | `ArraySeatMap` | Seat state: 0 = free, 1 = booked |
| Linked list | `BookingList`, `BookingNode` | Booking records, in the order they were made |
| Queue (circular, FIFO) | `SeatQueue` | The waiting list |
| Stack (LIFO) | `CancelledStack`, `CancelledBooking` | The most recent cancellations |

`CinemaHall` is the class that uses the four structures together. Every operation returns an `OperationResult` with the steps that happened, so the GUI can print them.

## What I wrote

My part was the queue, the waiting list: `CinemaProject/src/core/SeatQueue.java`. It is a circular queue on a fixed-size array with a `front` index and a `count`, so enqueue and dequeue both work in O(1) without moving the other names. It also has `contains` and `positionOf`, so a customer cannot join the waiting list twice.

The other parts of the project (the seat map, the linked list, the stack, the console app and the GUI) were written by the other two members of the team.

## How to run

You need a JDK (Java 8 or newer). The GUI needs a desktop, so it will not run on a headless server.

```bash
cd CinemaProject
javac -encoding UTF-8 -d out src/core/*.java src/gui/*.java
```

Then run one of these:

```bash
java -cp out core.CinemaBookingSystem        # console version
java -cp out core.Demo                       # console demo, runs by itself
java -cp out core.AllCasesTest               # runs the test cases for all four structures
java -cp out gui.CinemaBookingGUI            # the GUI
java -cp out gui.CinemaBookingGUI --demo     # the GUI, with the hall already booked
```

The `-encoding UTF-8` flag is needed because the comments in the source are in Arabic. Without it `javac` fails on some machines.

## Note

The comments in the code, and the README inside `CinemaProject`, are in Arabic. This page is the English version.
