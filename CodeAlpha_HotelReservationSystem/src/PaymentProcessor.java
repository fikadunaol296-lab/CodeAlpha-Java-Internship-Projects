import java.time.YearMonth;
import java.util.Random;

/**
 * Payment simulation. No real money moves and card numbers are never stored: they are only
 * validated (Luhn check, expiry, CVV) and then discarded. Only a payment reference is kept.
 */
public class PaymentProcessor {
    public record Result(boolean success, String reference, String message) { }

    private static final Random random = new Random();

    private PaymentProcessor() { }

    public static Result payByCard(double amount, String cardNumber, String expiry, String cvv) {
        if (!validAmount(amount)) return new Result(false, null, "Payment failed: invalid amount.");
        if (cardNumber == null || expiry == null || cvv == null) {
            return new Result(false, null, "Card declined: card details are required.");
        }
        String digits = cardNumber.replaceAll("[\\s-]", "");
        if (!digits.matches("\\d{13,19}") || !luhnValid(digits)) {
            return new Result(false, null, "Card declined: invalid card number.");
        }
        if (!expiry.matches("(0[1-9]|1[0-2])/\\d{2}")) {
            return new Result(false, null, "Card declined: expiry must be in MM/YY format.");
        }
        int month = Integer.parseInt(expiry.substring(0, 2));
        int year = 2000 + Integer.parseInt(expiry.substring(3));
        if (YearMonth.of(year, month).isBefore(YearMonth.now())) {
            return new Result(false, null, "Card declined: card has expired.");
        }
        if (!cvv.matches("\\d{3,4}")) {
            return new Result(false, null, "Card declined: invalid CVV.");
        }
        return new Result(true, newReference("CARD"),
                String.format("Card ending %s charged $%.2f.", digits.substring(digits.length() - 4), amount));
    }

    public static Result payByMobileMoney(double amount, String phone) {
        if (!validAmount(amount)) return new Result(false, null, "Payment failed: invalid amount.");
        if (phone == null) return new Result(false, null, "Payment failed: invalid phone number.");
        String digits = phone.replaceAll("[\\s+-]", "");
        if (!digits.matches("\\d{9,13}")) {
            return new Result(false, null, "Payment failed: invalid phone number.");
        }
        return new Result(true, newReference("MM"),
                String.format("Mobile money request of $%.2f approved for %s.", amount, phone));
    }

    public static Result payAtHotel() {
        return new Result(true, "PAY-AT-HOTEL", "No payment taken now. Please pay on arrival.");
    }

    private static boolean validAmount(double amount) {
        return Double.isFinite(amount) && amount > 0;
    }

    public static String refundReference() {
        return newReference("REF");
    }

    private static String newReference(String prefix) {
        return prefix + "-" + String.format("%08X", random.nextInt());
    }

    /** Standard Luhn checksum used by real card numbers. */
    static boolean luhnValid(String digits) {
        int sum = 0;
        boolean doubleIt = false;
        for (int i = digits.length() - 1; i >= 0; i--) {
            int d = digits.charAt(i) - '0';
            if (doubleIt) {
                d *= 2;
                if (d > 9) d -= 9;
            }
            sum += d;
            doubleIt = !doubleIt;
        }
        return sum % 10 == 0;
    }
}
