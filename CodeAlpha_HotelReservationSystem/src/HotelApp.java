import java.io.IOException;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/** Console interface for the Hotel Reservation System. */
public class HotelApp {
    private static final Scanner in = new Scanner(System.in);
    private static final Hotel hotel = new Hotel();
    private static final BookingStore store = new BookingStore(Paths.get("bookings.txt"));

    public static void main(String[] args) {
        try {
            hotel.loadBookings(store.load());
        } catch (IOException | RuntimeException e) {
            System.out.println("Could not read saved bookings: " + e.getMessage());
            java.nio.file.Path saveFile = Paths.get("bookings.txt");
            java.nio.file.Path backup = saveFile.resolveSibling(saveFile.getFileName() + ".bak");
            try {
                java.nio.file.Files.move(saveFile, backup, StandardCopyOption.REPLACE_EXISTING);
                System.out.println("Preserved the unreadable file as " + backup + ". Starting without saved bookings.");
            } catch (IOException backupError) {
                System.out.println("Could not preserve the saved bookings: " + backupError.getMessage());
                System.out.println("Stopping so the unreadable file is not overwritten.");
                return;
            }
        }
        System.out.println("=== Hotel Reservation System ===");

        boolean running = true;
        while (running) {
            printMenu();
            if (!in.hasNextLine()) {
                System.out.println("\nInput ended. Goodbye!");
                break;
            }
            switch (in.nextLine().trim()) {
                case "1" -> showCategories();
                case "2" -> searchRooms();
                case "3" -> makeBooking();
                case "4" -> viewBooking();
                case "5" -> myBookings();
                case "6" -> cancelBooking();
                case "7" -> allBookings();
                case "8" -> {
                    System.out.println("Thank you for choosing us. Goodbye!");
                    running = false;
                }
                default -> System.out.println("Invalid option, try again.");
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n1. View room categories and rates");
        System.out.println("2. Search available rooms");
        System.out.println("3. Book a room");
        System.out.println("4. View booking details");
        System.out.println("5. View my bookings");
        System.out.println("6. Cancel a booking");
        System.out.println("7. All bookings (staff)");
        System.out.println("8. Exit");
        System.out.print("Choose: ");
    }

    // ---------------- Rooms ----------------

    private static void showCategories() {
        System.out.println("\n---------------------- ROOM CATEGORIES ----------------------");
        System.out.printf("%-10s %10s %8s  %s%n", "Category", "Per night", "Guests", "Description");
        for (RoomCategory c : RoomCategory.values()) {
            System.out.printf("%-10s %9.2f$ %8d  %s%n", c.getLabel(), c.getPricePerNight(), c.getCapacity(), c.getDescription());
        }
    }

    private static void searchRooms() {
        LocalDate[] dates = readDateRange();
        if (dates == null) return;
        RoomCategory category = readCategoryOrAll();
        List<Room> free = hotel.search(dates[0], dates[1], category);
        printAvailable(free, dates[0], dates[1]);
    }

    private static void printAvailable(List<Room> free, LocalDate checkIn, LocalDate checkOut) {
        if (free.isEmpty()) {
            System.out.println("No rooms available for those dates.");
            return;
        }
        System.out.printf("%n%-6s %-10s %10s %12s%n", "Room", "Category", "Per night", "Stay total");
        for (Room r : free) {
            System.out.printf("%-6d %-10s %9.2f$ %11.2f$%n", r.getNumber(), r.getCategory().getLabel(),
                    r.getPricePerNight(), hotel.quote(r, checkIn, checkOut));
        }
    }

    // ---------------- Booking ----------------

    private static void makeBooking() {
        LocalDate[] dates = readDateRange();
        if (dates == null) return;
        RoomCategory category = readCategoryOrAll();
        List<Room> free = hotel.search(dates[0], dates[1], category);
        printAvailable(free, dates[0], dates[1]);
        if (free.isEmpty()) return;

        System.out.print("Room number to book: ");
        if (!in.hasNextLine()) return;
        Room room = null;
        try {
            int n = Integer.parseInt(in.nextLine().trim());
            for (Room r : free) {
                if (r.getNumber() == n) room = r;
            }
        } catch (NumberFormatException ignored) {
            // handled below
        }
        if (room == null) {
            System.out.println("Please choose a room from the available list.");
            return;
        }

        System.out.print("Guest name: ");
        if (!in.hasNextLine()) return;
        String guest = in.nextLine().replace("|", " ").trim();
        if (guest.isEmpty()) {
            System.out.println("Guest name is required.");
            return;
        }

        int guestCount;
        System.out.print("Number of guests: ");
        if (!in.hasNextLine()) return;
        try {
            guestCount = Integer.parseInt(in.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Please enter a whole number.");
            return;
        }
        int capacity = room.getCategory().getCapacity();
        if (guestCount < 1 || guestCount > capacity) {
            System.out.println("This room allows 1 to " + capacity + " guest(s).");
            return;
        }

        double total = hotel.quote(room, dates[0], dates[1]);
        System.out.printf("Total for %d night(s): $%.2f%n", java.time.temporal.ChronoUnit.DAYS.between(dates[0], dates[1]), total);

        PaymentMethod method = readPaymentMethod();
        if (method == null) return;
        PaymentProcessor.Result payment = collectPayment(method, total);
        System.out.println(payment.message());
        if (!payment.success()) {
            System.out.println("Booking was NOT made.");
            return;
        }

        try {
            Booking b = hotel.book(guest, room, guestCount, dates[0], dates[1], method, payment.reference());
            save();
            System.out.println("\nBooking confirmed!");
            printBooking(b);
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Booking failed: " + e.getMessage());
        }
    }

    private static PaymentMethod readPaymentMethod() {
        System.out.println("Payment method: 1) Card  2) Mobile money  3) Pay at the hotel");
        System.out.print("Choose: ");
        if (!in.hasNextLine()) return null;
        return switch (in.nextLine().trim()) {
            case "1" -> PaymentMethod.CARD;
            case "2" -> PaymentMethod.MOBILE_MONEY;
            case "3" -> PaymentMethod.PAY_AT_HOTEL;
            default -> {
                System.out.println("Invalid payment choice.");
                yield null;
            }
        };
    }

    private static PaymentProcessor.Result collectPayment(PaymentMethod method, double total) {
        switch (method) {
            case CARD -> {
                System.out.print("Card number: ");
                if (!in.hasNextLine()) return new PaymentProcessor.Result(false, null, "Payment cancelled: input ended.");
                String number = in.nextLine().trim();
                System.out.print("Expiry (MM/YY): ");
                if (!in.hasNextLine()) return new PaymentProcessor.Result(false, null, "Payment cancelled: input ended.");
                String expiry = in.nextLine().trim();
                System.out.print("CVV: ");
                if (!in.hasNextLine()) return new PaymentProcessor.Result(false, null, "Payment cancelled: input ended.");
                String cvv = in.nextLine().trim();
                return PaymentProcessor.payByCard(total, number, expiry, cvv);
            }
            case MOBILE_MONEY -> {
                System.out.print("Mobile money phone number: ");
                if (!in.hasNextLine()) return new PaymentProcessor.Result(false, null, "Payment cancelled: input ended.");
                return PaymentProcessor.payByMobileMoney(total, in.nextLine().trim());
            }
            default -> {
                return PaymentProcessor.payAtHotel();
            }
        }
    }

    // ---------------- Viewing ----------------

    private static void viewBooking() {
        System.out.print("Booking id (e.g. HB0001): ");
        if (!in.hasNextLine()) return;
        Booking b = hotel.findBooking(in.nextLine().trim());
        if (b == null) {
            System.out.println("Booking not found.");
            return;
        }
        printBooking(b);
    }

    private static void myBookings() {
        System.out.print("Guest name: ");
        if (!in.hasNextLine()) return;
        List<Booking> list = hotel.findByGuest(in.nextLine().trim());
        if (list.isEmpty()) {
            System.out.println("No bookings found for that name.");
            return;
        }
        printBookingTable(list);
    }

    private static void allBookings() {
        if (hotel.getBookings().isEmpty()) {
            System.out.println("No bookings yet.");
            return;
        }
        printBookingTable(hotel.getBookings());
    }

    private static void printBookingTable(List<Booking> list) {
        System.out.printf("%n%-7s %-14s %-5s %6s %-11s %-11s %9s %-10s%n",
                "ID", "Guest", "Room", "Guests", "Check-in", "Check-out", "Total", "Status");
        for (Booking b : list) {
            System.out.printf("%-7s %-14s %-5d %6d %-11s %-11s %8.2f$ %-10s%n", b.getId(), b.getGuestName(),
                    b.getRoomNumber(), b.getGuestCount(), b.getCheckIn(), b.getCheckOut(), b.getTotalAmount(), b.getStatus());
        }
    }

    private static void printBooking(Booking b) {
        Room room = hotel.getRoom(b.getRoomNumber());
        System.out.println("-------------- BOOKING DETAILS --------------");
        System.out.println("Booking ID:    " + b.getId());
        System.out.println("Status:        " + b.getStatus());
        System.out.println("Guest:         " + b.getGuestName());
        System.out.println("Room:          " + b.getRoomNumber() + " (" + room.getCategory().getLabel() + ")");
        System.out.println("Guests:        " + b.getGuestCount());
        System.out.println("Check-in:      " + b.getCheckIn());
        System.out.println("Check-out:     " + b.getCheckOut() + " (" + b.getNights() + " night(s))");
        System.out.printf("Total:         $%.2f%n", b.getTotalAmount());
        System.out.println("Payment:       " + b.getPaymentMethod().getLabel() + " [" + b.getPaymentReference() + "]");
        if (b.getStatus() == Booking.Status.CANCELLED) {
            System.out.printf("Refunded:      $%.2f%n", b.getRefundAmount());
        }
        System.out.println("---------------------------------------------");
    }

    // ---------------- Cancellation ----------------

    private static void cancelBooking() {
        System.out.print("Booking id to cancel: ");
        if (!in.hasNextLine()) return;
        String id = in.nextLine().trim();
        Booking b = hotel.findBooking(id);
        if (b == null) {
            System.out.println("Booking not found.");
            return;
        }
        if (b.isActive()) {
            double rate = hotel.refundRate(b, LocalDate.now());
            System.out.printf("Cancelling now gives a %.0f%% refund (full refund needs 2+ days notice).%n", rate * 100);
            System.out.print("Confirm cancel? (y/n): ");
            if (!in.hasNextLine()) return;
            if (!in.nextLine().trim().equalsIgnoreCase("y")) {
                System.out.println("Cancellation aborted.");
                return;
            }
        }
        try {
            Booking cancelled = hotel.cancel(id, LocalDate.now());
            save();
            System.out.println("Booking " + cancelled.getId() + " cancelled.");
            if (cancelled.getRefundAmount() > 0) {
                System.out.printf("Refund of $%.2f issued [%s].%n", cancelled.getRefundAmount(), PaymentProcessor.refundReference());
            } else {
                System.out.println("No refund applies.");
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Cannot cancel: " + e.getMessage());
        }
    }

    // ---------------- Input helpers ----------------

    /** Reads check-in/check-out dates; returns null (after a message) if invalid. */
    private static LocalDate[] readDateRange() {
        try {
            System.out.print("Check-in date (yyyy-MM-dd): ");
            if (!in.hasNextLine()) return null;
            LocalDate checkIn = LocalDate.parse(in.nextLine().trim());
            System.out.print("Check-out date (yyyy-MM-dd): ");
            if (!in.hasNextLine()) return null;
            LocalDate checkOut = LocalDate.parse(in.nextLine().trim());
            if (checkIn.isBefore(LocalDate.now())) {
                System.out.println("Check-in cannot be in the past.");
                return null;
            }
            if (!checkOut.isAfter(checkIn)) {
                System.out.println("Check-out must be after check-in.");
                return null;
            }
            return new LocalDate[] {checkIn, checkOut};
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date. Use the format yyyy-MM-dd, e.g. 2026-12-24.");
            return null;
        }
    }

    private static RoomCategory readCategoryOrAll() {
        while (true) {
            System.out.print("Category: 1) Standard  2) Deluxe  3) Suite  (Enter = all): ");
            if (!in.hasNextLine()) return null;
            switch (in.nextLine().trim()) {
                case "" -> { return null; }
                case "1" -> { return RoomCategory.STANDARD; }
                case "2" -> { return RoomCategory.DELUXE; }
                case "3" -> { return RoomCategory.SUITE; }
                default -> System.out.println("Invalid category. Enter 1, 2, 3 or leave blank for all.");
            }
        }
    }


    private static void save() {
        try {
            store.save(hotel.getBookings());
        } catch (IOException e) {
            System.out.println("Warning: could not save bookings: " + e.getMessage());
        }
    }
}
