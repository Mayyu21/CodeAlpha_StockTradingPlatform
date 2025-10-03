import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Persistence {
    private static final String DATA_DIR = "data";

    // ensure data directory
    private static void ensureDataDir() {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
        } catch (IOException e) {
            System.err.println("Could not create data dir: " + e.getMessage());
        }
    }

    // filenames
    private static String portfolioFile(String user) { return DATA_DIR + "/" + user + "_portfolio.csv"; }
    private static String transactionsFile(String user) { return DATA_DIR + "/" + user + "_transactions.csv"; }
    private static String snapshotsFile(String user) { return DATA_DIR + "/" + user + "_snapshots.csv"; }

    // Save portfolio (balance + holdings)
    public static void savePortfolio(User user) {
        ensureDataDir();
        try (PrintWriter pw = new PrintWriter(new FileWriter(portfolioFile(user.getUsername())))) {
            pw.println("BALANCE," + String.format("%.2f", user.getCashBalance()));
            pw.println("SYMBOL,QUANTITY");
            for (Map.Entry<String,Integer> e : user.getHoldings().entrySet()) {
                pw.println(e.getKey() + "," + e.getValue());
            }
        } catch (IOException e) {
            System.err.println("Error saving portfolio: " + e.getMessage());
        }
    }

    public static void appendTransaction(User user, Transaction t) {
        ensureDataDir();
        boolean exists = Files.exists(Paths.get(transactionsFile(user.getUsername())));
        try (PrintWriter pw = new PrintWriter(new FileWriter(transactionsFile(user.getUsername()), true))) {
            if (!exists) {
                pw.println("TIMESTAMP,TYPE,SYMBOL,QUANTITY,PRICE,TOTAL");
            }
            pw.println(t.toCSV());
        } catch (IOException e) {
            System.err.println("Error appending transaction: " + e.getMessage());
        }
    }

    public static void appendSnapshot(User user, Market market) {
        ensureDataDir();
        boolean exists = Files.exists(Paths.get(snapshotsFile(user.getUsername())));
        try (PrintWriter pw = new PrintWriter(new FileWriter(snapshotsFile(user.getUsername()), true))) {
            if (!exists) {
                pw.println("TIMESTAMP,PORTFOLIO_VALUE,CASH_BALANCE,TOTAL_VALUE");
            }
            String ts = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            double pv = user.getPortfolioValue(market);
            double cb = user.getCashBalance();
            double tv = pv + cb;
            pw.printf("%s,%.2f,%.2f,%.2f%n", ts, pv, cb, tv);
        } catch (IOException e) {
            System.err.println("Error appending snapshot: " + e.getMessage());
        }
    }

    // Save all transactions at once (optional)
    public static void saveTransactions(User user) {
        ensureDataDir();
        try (PrintWriter pw = new PrintWriter(new FileWriter(transactionsFile(user.getUsername())))) {
            pw.println("TIMESTAMP,TYPE,SYMBOL,QUANTITY,PRICE,TOTAL");
            for (Transaction t : user.getTransactions()) {
                pw.println(t.toCSV());
            }
        } catch (IOException e) {
            System.err.println("Error saving transactions: " + e.getMessage());
        }
    }

    // Load user if files exist. If not, create new user with initial balance.
    public static User loadUser(String username, Market market, double defaultBalance) {
        ensureDataDir();
        User user = new User(username, defaultBalance);
        Path pf = Paths.get(portfolioFile(username));
        if (Files.exists(pf)) {
            try (BufferedReader br = Files.newBufferedReader(pf)) {
                String line = br.readLine();
                if (line != null && line.startsWith("BALANCE,")) {
                    String[] parts = line.split(",", 2);
                    double bal = Double.parseDouble(parts[1]);
                    // reflection not used; use setter via new user replacement
                    user = new User(username, bal);
                }
                // skip header
                br.readLine();
                while ((line = br.readLine()) != null) {
                    String[] parts = line.split(",");
                    if (parts.length >= 2) {
                        user.getHoldings().put(parts[0].toUpperCase(), Integer.parseInt(parts[1]));
                    }
                }
            } catch (IOException e) {
                System.err.println("Error loading portfolio: " + e.getMessage());
            }
        }

        Path tf = Paths.get(transactionsFile(username));
        if (Files.exists(tf)) {
            try (BufferedReader br = Files.newBufferedReader(tf)) {
                String line = br.readLine(); // header
                while ((line = br.readLine()) != null) {
                    String[] parts = line.split(",");
                    if (parts.length >= 6) {
                        // TIMESTAMP,TYPE,SYMBOL,QUANTITY,PRICE,TOTAL
                        String type = parts[1];
                        String sym = parts[2];
                        int qty = Integer.parseInt(parts[3]);
                        double price = Double.parseDouble(parts[4]);
                        Transaction t = new Transaction(Transaction.Type.valueOf(type), sym, qty, price);
                        // Note: timestamp in file will be ignored here since Transaction creates its own timestamp.
                        user.getTransactions().add(t);
                    }
                }
            } catch (IOException e) {
                System.err.println("Error loading transactions: " + e.getMessage());
            }
        }

        return user;
    }
}