import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

/** Dependency-free checks for reservations, payments and booking files. */
public class HotelTest {
    public static void main(String[] args) throws Exception {
        Hotel hotel = new Hotel();
        LocalDate checkIn = LocalDate.of(2030, 1, 10);
        LocalDate checkOut = LocalDate.of(2030, 1, 12);
        Room room = hotel.getRoom(101);
        check(hotel.getRooms().size() == 11, "hotel should contain eleven rooms");
        check(hotel.search(checkIn, checkOut, RoomCategory.STANDARD).size() == 5,
                "all standard rooms should start available");
        near(160, hotel.quote(room, checkIn, checkOut), "two-night room quote");

        Booking cardBooking = hotel.book("Ada", room, 2, checkIn, checkOut,
                PaymentMethod.CARD, "CARD-TEST");
        check(!hotel.isAvailable(room, checkIn.plusDays(1), checkOut.plusDays(1)),
                "overlapping stay should be unavailable");
        check(hotel.isAvailable(room, checkOut, checkOut.plusDays(1)),
                "checkout day should be available to the next guest");
        expectIllegalArgument(() -> hotel.book("Too Many", room, 3, checkIn, checkOut,
                PaymentMethod.PAY_AT_HOTEL, "PAY-AT-HOTEL"), "room capacity should be enforced");
        expectIllegalArgument(() -> hotel.book("No Method", room, 1, checkIn, checkOut,
                null, "ref"), "payment method is required");

        hotel.cancel(cardBooking.getId(), LocalDate.of(2030, 1, 7));
        near(160, cardBooking.getRefundAmount(), "full refund with two days notice");
        expectIllegalState(() -> hotel.cancel(cardBooking.getId(), LocalDate.of(2030, 1, 7)),
                "already cancelled booking should not cancel twice");

        Booking partial = hotel.book("Grace", room, 1, checkIn, checkOut,
                PaymentMethod.MOBILE_MONEY, "MM-TEST");
        hotel.cancel(partial.getId(), LocalDate.of(2030, 1, 9));
        near(80, partial.getRefundAmount(), "half refund with one day notice");

        Booking payAtHotel = hotel.book("Lin", room, 1, checkIn, checkOut,
                PaymentMethod.PAY_AT_HOTEL, "PAY-AT-HOTEL");
        hotel.cancel(payAtHotel.getId(), LocalDate.of(2030, 1, 9));
        near(0, payAtHotel.getRefundAmount(), "pay-at-hotel booking has no refund");

        Booking cannotCancel = hotel.book("Check In", room, 1, checkIn, checkOut,
                PaymentMethod.PAY_AT_HOTEL, "PAY-AT-HOTEL");
        expectIllegalState(() -> hotel.cancel(cannotCancel.getId(), checkIn),
                "cancellation on or after check-in should be rejected");

        var expiry = java.time.YearMonth.now().plusMonths(12);
        String expiryText = String.format("%02d/%02d", expiry.getMonthValue(), expiry.getYear() % 100);
        check(PaymentProcessor.payByCard(10, "4111 1111 1111 1111", expiryText, "123").success(),
                "valid simulated card should pass");
        check(!PaymentProcessor.payByCard(10, "4111 1111 1111 1112", expiryText, "123").success(),
                "invalid card checksum should fail");
        check(PaymentProcessor.payByMobileMoney(10, "+254700000000").success(),
                "valid mobile money number should pass");
        check(!PaymentProcessor.payByMobileMoney(10, "abc").success(),
                "invalid mobile money number should fail");

        Path directory = Files.createTempDirectory("hotel-test-");
        try {
            BookingStore store = new BookingStore(directory.resolve("bookings.txt"));
            store.save(hotel.getBookings());
            var loaded = store.load();
            check(loaded.size() == 4, "all bookings should round-trip");
            check(loaded.get(0).getGuestCount() == 2, "guest count should round-trip");

            Files.writeString(directory.resolve("legacy.txt"), "HB0009|Legacy|101|2030-01-01|2030-01-02|80.0|PAY_AT_HOTEL|PAY-AT-HOTEL|CONFIRMED|0.0\n");
            var legacy = new BookingStore(directory.resolve("legacy.txt")).load();
            check(legacy.size() == 1 && legacy.get(0).getGuestCount() == 1,
                    "legacy booking without guest count should default to one");
        } finally {
            try (var paths = Files.walk(directory)) {
                paths.sorted((a, b) -> b.compareTo(a)).forEach(path -> {
                    try { Files.deleteIfExists(path); }
                    catch (Exception e) { throw new RuntimeException(e); }
                });
            }
        }
        System.out.println("HotelTest: all checks passed");
    }

    private static void near(double expected, double actual, String label) {
        check(Math.abs(expected - actual) < 0.0001, label + " expected " + expected + " but got " + actual);
    }

    private static void expectIllegalArgument(Runnable action, String message) {
        try { action.run(); }
        catch (IllegalArgumentException expected) { return; }
        throw new AssertionError(message);
    }

    private static void expectIllegalState(Runnable action, String message) {
        try { action.run(); }
        catch (IllegalStateException expected) { return; }
        throw new AssertionError(message);
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
