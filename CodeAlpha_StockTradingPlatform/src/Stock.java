/** A tradable stock with a current and previous price. */
public class Stock {
    private final String symbol;
    private final String name;
    private double price;
    private double previousPrice;

    public Stock(String symbol, String name, double price) {
        this(symbol, name, price, price);
    }

    public Stock(String symbol, String name, double price, double previousPrice) {
        this.symbol = symbol;
        this.name = name;
        this.price = price;
        this.previousPrice = previousPrice;
    }

    public String getSymbol() {
        return symbol;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public double getPreviousPrice() {
        return previousPrice;
    }

    /** Moves to a new price, remembering the old one. */
    public void updatePrice(double newPrice) {
        previousPrice = price;
        price = newPrice;
    }

    public double getChange() {
        return price - previousPrice;
    }

    public double getChangePercent() {
        return previousPrice == 0 ? 0 : (price - previousPrice) / previousPrice * 100.0;
    }
}
