import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Persists bookings to a pipe-separated text file. */
public class BookingStore {
    private final Path file;

    public BookingStore(Path file) {
        this.file = file;
    }

    public List<Booking> load() throws IOException {
        List<Booking> result = new ArrayList<>();
        if (!Files.exists(file)) return result;
        for (String line : Files.readAllLines(file)) {
            if (line.isBlank()) continue;
            String[] p = line.split("\\|", -1);
            if (p.length != 10 && p.length != 11) {
                throw new IllegalArgumentException("Malformed booking record: " + line);
            }
            int guestCount = p.length == 11 ? Integer.parseInt(p[10]) : 1;
            result.add(new Booking(p[0], p[1], Integer.parseInt(p[2]), guestCount,
                    LocalDate.parse(p[3]), LocalDate.parse(p[4]), Double.parseDouble(p[5]),
                    PaymentMethod.valueOf(p[6]), p[7], Booking.Status.valueOf(p[8]), Double.parseDouble(p[9])));
        }
        return result;
    }

    public void save(List<Booking> bookings) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Booking b : bookings) {
            lines.add(String.join("|",
                    b.getId(), b.getGuestName().replace("|", " "), String.valueOf(b.getRoomNumber()),
                    b.getCheckIn().toString(), b.getCheckOut().toString(), String.valueOf(b.getTotalAmount()),
                    b.getPaymentMethod().name(), b.getPaymentReference(), b.getStatus().name(),
                    String.valueOf(b.getRefundAmount()), String.valueOf(b.getGuestCount())));
        }
        Files.write(file, lines);
    }
}