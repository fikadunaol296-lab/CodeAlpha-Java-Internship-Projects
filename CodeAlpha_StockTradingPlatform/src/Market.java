import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Locale;
import java.util.Random;

/** Holds all stocks and simulates daily price movements. */
public class Market {
    private final Map<String, Stock> stocks = new LinkedHashMap<>();
    private final Random random = new Random();

    public Market() {
        add(new Stock("AAPL", "Apple Inc.", 190.00));
        add(new Stock("GOOG", "Alphabet Inc.", 140.00));
        add(new Stock("MSFT", "Microsoft Corp.", 375.00));
        add(new Stock("AMZN", "Amazon.com Inc.", 150.00));
        add(new Stock("TSLA", "Tesla Inc.", 240.00));
        add(new Stock("NVDA", "NVIDIA Corp.", 480.00));
        add(new Stock("META", "Meta Platforms", 330.00));
        add(new Stock("NFLX", "Netflix Inc.", 450.00));
    }

    private void add(Stock s) {
        stocks.put(s.getSymbol(), s);
    }

    public Stock get(String symbol) {
        return symbol == null ? null : stocks.get(symbol.toUpperCase(Locale.ROOT));
    }

    public Collection<Stock> all() {
        return stocks.values();
    }

    /** Applies a random daily move (about +/-2% typical, never below $1). */
    public void simulateDay() {
        for (Stock s : stocks.values()) {
            double change = random.nextGaussian() * 0.02;
            change = Math.max(-0.10, Math.min(0.10, change));
            double next = Math.max(1.0, s.getPrice() * (1 + change));
            s.updatePrice(Math.round(next * 100.0) / 100.0);
        }
    }
}
