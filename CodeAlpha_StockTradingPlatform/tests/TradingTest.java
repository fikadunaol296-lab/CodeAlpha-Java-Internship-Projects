import java.nio.file.Files;
import java.nio.file.Path;

/** Dependency-free checks for trading rules and saved sessions. */
public class TradingTest {
    public static void main(String[] args) throws Exception {
        Market market = new Market();
        check(market.all().size() == 8, "market should contain eight stocks");
        Stock apple = market.get("aapl");
        check(apple != null, "stock lookup should ignore symbol case");

        User user = new User("Test Trader", 10_000);
        user.buy(apple, 2, 0);
        near(9_620, user.getCash(), "cash after first buy");
        apple.updatePrice(210);
        user.buy(apple, 2, 0);
        near(200, user.getHoldings().get("AAPL").getAvgCost(), "weighted average cost");
        near(9_200, user.getCash(), "cash after second buy");

        expectIllegalArgument(() -> user.buy(apple, 0, 0), "zero-share purchase should be rejected");
        expectIllegalState(() -> user.buy(apple, 100, 0), "purchase above available cash should be rejected");
        expectIllegalArgument(() -> user.sell(apple, -1, 0), "negative-share sale should be rejected");
        expectIllegalState(() -> user.sell(apple, 5, 0), "sale above owned shares should be rejected");

        apple.updatePrice(220);
        user.sell(apple, 1, 1);
        near(20, user.getRealizedProfit(), "realized profit");
        check(user.getHoldings().get("AAPL").getQuantity() == 3, "remaining share count");
        user.recordSnapshot(1, market);

        Path directory = Files.createTempDirectory("trading-test-");
        try {
            DataStore store = new DataStore(directory.resolve("portfolio.txt"));
            store.save(user, market, 1);
            DataStore.Session loaded = store.load();
            check("Test Trader".equals(loaded.user().getName()), "saved name should round-trip");
            near(user.getCash(), loaded.user().getCash(), "saved cash");
            near(220, loaded.market().get("AAPL").getPrice(), "saved market price");
            check(loaded.user().getHoldings().get("AAPL").getQuantity() == 3, "saved holdings");
            check(loaded.user().getTransactions().size() == 3, "saved transaction history");
            check(loaded.user().getSnapshots().size() == 1, "saved performance history");
        } finally {
            try (var paths = Files.walk(directory)) {
                paths.sorted((a, b) -> b.compareTo(a)).forEach(path -> {
                    try { Files.deleteIfExists(path); }
                    catch (Exception e) { throw new RuntimeException(e); }
                });
            }
        }

        for (int i = 0; i < 100; i++) market.simulateDay();
        for (Stock stock : market.all()) check(stock.getPrice() >= 1, "simulated price must stay at least $1");
        System.out.println("TradingTest: all checks passed");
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
