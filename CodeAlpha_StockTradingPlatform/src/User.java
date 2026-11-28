import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** A trader with cash, holdings, transaction history and performance snapshots. */
public class User {
    /** Portfolio value recorded at the end of a given day. */
    public record Snapshot(int day, double value) { }

    private final String name;
    private final double startingCash;
    private double cash;
    private double realizedProfit;
    private final Map<String, Holding> holdings = new LinkedHashMap<>();
    private final List<Transaction> transactions = new ArrayList<>();
    private final List<Snapshot> snapshots = new ArrayList<>();

    public User(String name, double startingCash) {
        this.name = name;
        this.startingCash = startingCash;
        this.cash = startingCash;
    }

    /** Used when loading saved data. */
    public User(String name, double startingCash, double cash, double realizedProfit) {
        this.name = name;
        this.startingCash = startingCash;
        this.cash = cash;
        this.realizedProfit = realizedProfit;
    }

    public String getName() {
        return name;
    }

    public double getStartingCash() {
        return startingCash;
    }

    public double getCash() {
        return cash;
    }

    public double getRealizedProfit() {
        return realizedProfit;
    }

    public Map<String, Holding> getHoldings() {
        return holdings;
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }

    public List<Snapshot> getSnapshots() {
        return snapshots;
    }

    public void buy(Stock stock, int qty, int day) {
        if (qty <= 0) throw new IllegalArgumentException("Quantity must be positive.");
        double cost = stock.getPrice() * qty;
        if (cost > cash + 1e-9) {
            throw new IllegalStateException(String.format(
                    "Not enough cash. Cost $%.2f, available $%.2f.", cost, cash));
        }
        cash -= cost;
        Holding h = holdings.get(stock.getSymbol());
        if (h == null) {
            holdings.put(stock.getSymbol(), new Holding(stock.getSymbol(), qty, stock.getPrice()));
        } else {
            h.add(qty, stock.getPrice());
        }
        transactions.add(new Transaction(day, Transaction.Type.BUY, stock.getSymbol(), qty, stock.getPrice()));
    }

    public void sell(Stock stock, int qty, int day) {
        if (qty <= 0) throw new IllegalArgumentException("Quantity must be positive.");
        Holding h = holdings.get(stock.getSymbol());
        if (h == null || h.getQuantity() < qty) {
            int owned = h == null ? 0 : h.getQuantity();
            throw new IllegalStateException("You only own " + owned + " share(s) of " + stock.getSymbol() + ".");
        }
        cash += stock.getPrice() * qty;
        realizedProfit += (stock.getPrice() - h.getAvgCost()) * qty;
        h.remove(qty);
        if (h.getQuantity() == 0) holdings.remove(stock.getSymbol());
        transactions.add(new Transaction(day, Transaction.Type.SELL, stock.getSymbol(), qty, stock.getPrice()));
    }

    public double holdingsValue(Market market) {
        double total = 0;
        for (Holding h : holdings.values()) {
            total += h.getQuantity() * market.get(h.getSymbol()).getPrice();
        }
        return total;
    }

    public double totalValue(Market market) {
        return cash + holdingsValue(market);
    }

    public void recordSnapshot(int day, Market market) {
        double value = Math.round(totalValue(market) * 100.0) / 100.0;
        snapshots.removeIf(s -> s.day() == day);
        snapshots.add(new Snapshot(day, value));
    }
}
