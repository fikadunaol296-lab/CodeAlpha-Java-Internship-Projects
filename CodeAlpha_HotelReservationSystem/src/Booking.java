import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** A reservation of one room for a date range. Check-out day is not occupied. */
public class Booking {
    public enum Status { CONFIRMED, CANCELLED }

    private final String id;
    private final String guestName;
    private final int roomNumber;
    private final int guestCount;
    private final LocalDate checkIn;
    private final LocalDate checkOut;
    private final double totalAmount;
    private final PaymentMethod paymentMethod;
    private final String paymentReference;
    private Status status;
    private double refundAmount;

    public Booking(String id, String guestName, int roomNumber, int guestCount, LocalDate checkIn, LocalDate checkOut,
                   double totalAmount, PaymentMethod paymentMethod, String paymentReference,
                   Status status, double refundAmount) {
        this.id = id;
        this.guestName = guestName;
        this.roomNumber = roomNumber;
        if (guestCount < 1) throw new IllegalArgumentException("Guest count must be at least 1.");
        this.guestCount = guestCount;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.totalAmount = totalAmount;
        this.paymentMethod = paymentMethod;
        this.paymentReference = paymentReference;
        this.status = status;
        this.refundAmount = refundAmount;
    }

    public String getId() {
        return id;
    }

    public String getGuestName() {
        return guestName;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public int getGuestCount() {
        return guestCount;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public String getPaymentReference() {
        return paymentReference;
    }

    public Status getStatus() {
        return status;
    }

    public double getRefundAmount() {
        return refundAmount;
    }

    public long getNights() {
        return ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    public boolean isActive() {
        return status == Status.CONFIRMED;
    }

    /** True if this active booking occupies the room on any night of [in, out). */
    public boolean overlaps(LocalDate in, LocalDate out) {
        return isActive() && checkIn.isBefore(out) && in.isBefore(checkOut);
    }

    public void cancel(double refund) {
        this.status = Status.CANCELLED;
        this.refundAmount = refund;
    }
}
