/** Room types with nightly rate, capacity and description. */
public enum RoomCategory {
    STANDARD("Standard", 80.00, 2, "Cozy room, queen bed, free Wi-Fi"),
    DELUXE("Deluxe", 130.00, 3, "Spacious room, king bed, balcony, minibar"),
    SUITE("Suite", 250.00, 4, "Living area, king bed, jacuzzi, city view");

    private final String label;
    private final double pricePerNight;
    private final int capacity;
    private final String description;

    RoomCategory(String label, double pricePerNight, int capacity, String description) {
        this.label = label;
        this.pricePerNight = pricePerNight;
        this.capacity = capacity;
        this.description = description;
    }

    public String getLabel() {
        return label;
    }

    public double getPricePerNight() {
        return pricePerNight;
    }

    public int getCapacity() {
        return capacity;
    }

    public String getDescription() {
        return description;
    }
}
