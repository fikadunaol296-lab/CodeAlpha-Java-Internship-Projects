/** Supported (simulated) payment methods. */
public enum PaymentMethod {
    CARD("Credit/Debit card"),
    MOBILE_MONEY("Mobile money"),
    PAY_AT_HOTEL("Pay at the hotel");

    private final String label;

    PaymentMethod(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
