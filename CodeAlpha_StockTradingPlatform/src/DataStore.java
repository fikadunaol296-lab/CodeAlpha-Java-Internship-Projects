import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/** Saves and loads the whole session (user, market prices, day) as a text file. */
public class DataStore {
    /** Everything needed to resume a session. */
    public record Session(User user, Market market, int day) { }

    private final Path file;

    public DataStore(Path file) {
        this.file = file;
    }

    public boolean exists() {
        return Files.exists(file);
    }

    /** Preserves an unreadable save before a fresh session is started. */
    public Path backupCorruptFile() throws IOException {
        Path backup = file.resolveSibling(file.getFileName() + ".bak");
        return Files.move(file, backup, StandardCopyOption.REPLACE_EXISTING);
    }

    public void save(User user, Market market, int day) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("USER|" + user.getName().replace("|", " "));
        lines.add("START|" + user.getStartingCash());
        lines.add("CASH|" + user.getCash());
        lines.add("REALIZED|" + user.getRealizedProfit());
        lines.add("DAY|" + day);
        for (Stock s : market.all()) {
            lines.add("PRICE|" + s.getSymbol() + "|" + s.getPrice() + "|" + s.getPreviousPrice());
        }
        for (Holding h : user.getHoldings().values()) {
            lines.add("HOLD|" + h.getSymbol() + "|" + h.getQuantity() + "|" + h.getAvgCost());
        }
        for (Transaction t : user.getTransactions()) {
            lines.add("TX|" + t.day() + "|" + t.type() + "|" + t.symbol() + "|" + t.quantity() + "|" + t.price());
        }
        for (User.Snapshot s : user.getSnapshots()) {
            lines.add("SNAP|" + s.day() + "|" + s.value());
        }
        Files.write(file, lines);
    }

    public Session load() throws IOException {
        Market market = new Market();
        String name = "Trader";
        double start = 10000, cash = 10000, realized = 0;
        int day = 0;
        List<String[]> holds = new ArrayList<>();
        List<String[]> txs = new ArrayList<>();
        List<String[]> snaps = new ArrayList<>();

        for (String line : Files.readAllLines(file)) {
            if (line.isBlank()) continue;
            String[] p = line.split("\\|", -1);
            switch (p[0]) {
                case "USER" -> { requireFields(p, 2, line); name = p[1]; }
                case "START" -> { requireFields(p, 2, line); start = Double.parseDouble(p[1]); }
                case "CASH" -> { requireFields(p, 2, line); cash = Double.parseDouble(p[1]); }
                case "REALIZED" -> { requireFields(p, 2, line); realized = Double.parseDouble(p[1]); }
                case "DAY" -> { requireFields(p, 2, line); day = Integer.parseInt(p[1]); }
                case "PRICE" -> {
                    requireFields(p, 4, line);
                    Stock old = market.get(p[1]);
                    if (old != null) {
                        old.updatePrice(Double.parseDouble(p[3]));
                        old.updatePrice(Double.parseDouble(p[2]));
                    }
                }
                case "HOLD" -> { requireFields(p, 4, line); holds.add(p); }
                case "TX" -> { requireFields(p, 6, line); txs.add(p); }
                case "SNAP" -> { requireFields(p, 3, line); snaps.add(p); }
                default -> throw new IllegalArgumentException("Unknown save record: " + p[0]);
            }
        }

        if (!Double.isFinite(start) || start <= 0) throw new IllegalArgumentException("Starting cash must be positive.");
        if (!Double.isFinite(cash) || cash < 0) throw new IllegalArgumentException("Cash cannot be negative.");
        if (!Double.isFinite(realized)) throw new IllegalArgumentException("Realized profit is invalid.");
        if (day < 0) throw new IllegalArgumentException("Day cannot be negative.");
        for (String[] p : holds) {
            int qty = Integer.parseInt(p[2]);
            double avg = Double.parseDouble(p[3]);
            if (market.get(p[1]) == null) throw new IllegalArgumentException("Unknown stock in holdings: " + p[1]);
            if (qty <= 0 || !Double.isFinite(avg) || avg <= 0) throw new IllegalArgumentException("Invalid holding: " + p[1]);
        }

        User user = new User(name, start, cash, realized);
        for (String[] p : holds) {
            user.getHoldings().put(p[1], new Holding(p[1], Integer.parseInt(p[2]), Double.parseDouble(p[3])));
        }
        for (String[] p : txs) {
            user.getTransactions().add(new Transaction(Integer.parseInt(p[1]),
                    Transaction.Type.valueOf(p[2]), p[3], Integer.parseInt(p[4]), Double.parseDouble(p[5])));
        }
        for (String[] p : snaps) {
            user.getSnapshots().add(new User.Snapshot(Integer.parseInt(p[1]), Double.parseDouble(p[2])));
        }
        return new Session(user, market, day);
    }

    private static void requireFields(String[] fields, int expected, String line) {
        if (fields.length != expected) {
            throw new IllegalArgumentException("Malformed save record: " + line);
        }
    }
}
