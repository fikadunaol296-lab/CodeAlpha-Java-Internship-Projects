import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/** Core business logic: rooms, availability, booking and cancellation. */
public class Hotel {
    private final List<Room> rooms = new ArrayList<>();
    private final List<Booking> bookings = new ArrayList<>();

    public Hotel() {
        for (int n = 101; n <= 105; n++) rooms.add(new Room(n, RoomCategory.STANDARD));
        for (int n = 201; n <= 204; n++) rooms.add(new Room(n, RoomCategory.DELUXE));
        for (int n = 301; n <= 302; n++) rooms.add(new Room(n, RoomCategory.SUITE));
    }

    public List<Room> getRooms() {
        return rooms;
    }

    public List<Booking> getBookings() {
        return bookings;
    }

    public Room getRoom(int number) {
        for (Room r : rooms) {
            if (r.getNumber() == number) return r;
        }
        return null;
    }

    public boolean isAvailable(Room room, LocalDate in, LocalDate out) {
        validateDateRange(in, out);
        if (room == null || getRoom(room.getNumber()) == null) return false;
        for (Booking b : bookings) {
            if (b.getRoomNumber() == room.getNumber() && b.overlaps(in, out)) return false;
        }
        return true;
    }

    /** Rooms free for the whole stay; category may be null for all categories. */
    public List<Room> search(LocalDate in, LocalDate out, RoomCategory category) {
        validateDateRange(in, out);
        List<Room> result = new ArrayList<>();
        for (Room r : rooms) {
            if ((category == null || r.getCategory() == category) && isAvailable(r, in, out)) {
                result.add(r);
            }
        }
        return result;
    }

    public double quote(Room room, LocalDate in, LocalDate out) {
        validateDateRange(in, out);
        if (room == null || getRoom(room.getNumber()) == null) {
            throw new IllegalArgumentException("Choose a room from this hotel.");
        }
        return room.getPricePerNight() * ChronoUnit.DAYS.between(in, out);
    }

    public String nextBookingId() {
        int max = 0;
        for (Booking b : bookings) {
            try {
                String id = b.getId();
                if (id != null && id.matches("HB\\d+")) {
                    max = Math.max(max, Integer.parseInt(id.substring(2)));
                }
            } catch (NumberFormatException ignored) {
                // skip malformed ids
            }
        }
        return String.format("HB%04d", max + 1);
    }

    /**
     * Adds bookings read from a save file after checking them: every room must exist, guest counts
     * must fit the room, and no two active bookings may overlap on the same room.
     * Nothing is added if any booking is invalid.
     */
    public void loadBookings(List<Booking> loaded) {
        List<Booking> accepted = new ArrayList<>(bookings);
        for (Booking b : loaded) {
            Room room = getRoom(b.getRoomNumber());
            if (room == null) {
                throw new IllegalArgumentException("Booking " + b.getId() + " uses unknown room " + b.getRoomNumber() + ".");
            }
            if (!b.getCheckOut().isAfter(b.getCheckIn())) {
                throw new IllegalArgumentException("Booking " + b.getId() + " has check-out before check-in.");
            }
            if (b.getGuestCount() > room.getCategory().getCapacity()) {
                throw new IllegalArgumentException("Booking " + b.getId() + " has too many guests for room " + b.getRoomNumber() + ".");
            }
            if (b.isActive()) {
                for (Booking other : accepted) {
                    if (other.getRoomNumber() == b.getRoomNumber() && other.overlaps(b.getCheckIn(), b.getCheckOut())) {
                        throw new IllegalArgumentException("Bookings " + other.getId() + " and " + b.getId()
                                + " overlap on room " + b.getRoomNumber() + ".");
                    }
                }
            }
            accepted.add(b);
        }
        bookings.clear();
        bookings.addAll(accepted);
    }

    public Booking book(String guest, Room room, int guestCount, LocalDate in, LocalDate out,
                        PaymentMethod method, String paymentRef) {
        validateDateRange(in, out);
        if (guest == null || guest.isBlank()) throw new IllegalArgumentException("Guest name is required.");
        if (room == null || getRoom(room.getNumber()) == null) throw new IllegalArgumentException("Choose a room from this hotel.");
        int capacity = room.getCategory().getCapacity();
        if (guestCount < 1 || guestCount > capacity) {
            throw new IllegalArgumentException("Guest count must be between 1 and " + capacity + " for this room.");
        }
        if (method == null) throw new IllegalArgumentException("Choose a payment method.");
        if (paymentRef == null || paymentRef.isBlank()) throw new IllegalArgumentException("Payment reference is required.");
        if (!isAvailable(room, in, out)) throw new IllegalStateException("Room " + room.getNumber() + " is no longer available.");
        Booking b = new Booking(nextBookingId(), guest, room.getNumber(), guestCount, in, out,
                quote(room, in, out), method, paymentRef, Booking.Status.CONFIRMED, 0);
        bookings.add(b);
        return b;
    }

    private static void validateDateRange(LocalDate in, LocalDate out) {
        if (in == null || out == null || !out.isAfter(in)) {
            throw new IllegalArgumentException("Check-out must be after check-in.");
        }
    }

    public Booking findBooking(String id) {
        for (Booking b : bookings) {
            if (b.getId().equalsIgnoreCase(id)) return b;
        }
        return null;
    }

    public List<Booking> findByGuest(String name) {
        List<Booking> result = new ArrayList<>();
        for (Booking b : bookings) {
            if (b.getGuestName().equalsIgnoreCase(name)) result.add(b);
        }
        return result;
    }

    /** Refund percentage if cancelled today: 100% with 2+ days notice, otherwise 50%. */
    public double refundRate(Booking b, LocalDate today) {
        if (b.getPaymentMethod() == PaymentMethod.PAY_AT_HOTEL) return 0;
        return ChronoUnit.DAYS.between(today, b.getCheckIn()) >= 2 ? 1.0 : 0.5;
    }

    public Booking cancel(String id, LocalDate today) {
        Booking b = findBooking(id);
        if (b == null) throw new IllegalArgumentException("No booking with id " + id + ".");
        if (!b.isActive()) throw new IllegalStateException("Booking " + b.getId() + " is already cancelled.");
        if (!today.isBefore(b.getCheckIn())) {
            throw new IllegalStateException("Bookings cannot be cancelled on or after the check-in date.");
        }
        b.cancel(Math.round(b.getTotalAmount() * refundRate(b, today) * 100.0) / 100.0);
        return b;
    }
}
