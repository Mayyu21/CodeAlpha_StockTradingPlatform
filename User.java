import java.util.*;
import java.text.DecimalFormat;

public class User {
    private String username;
    private double cashBalance;
    private Map<String, Integer> holdings = new HashMap<>();
    private List<Transaction> transactions = new ArrayList<>();

    private static final DecimalFormat DF = new DecimalFormat("#0.00");

    public User(String username, double initialBalance) {
        this.username = username;
        this.cashBalance = initialBalance;
    }

    public String getUsername() { return username; }
    public double getCashBalance() { return cashBalance; }
    public Map<String,Integer> getHoldings() { return holdings; }
    public List<Transaction> getTransactions() { return transactions; }

    public boolean buy(String symbol, int quantity, Market market) {
        Stock s = market.getStock(symbol);
        if (s == null) {
            System.out.println("Stock not found.");
            return false;
        }
        double price = s.getPrice();
        double total = price * quantity;
        if (total > cashBalance) {
            System.out.println("Insufficient balance. Need " + DF.format(total) + " but have " + DF.format(cashBalance));
            return false;
        }
        cashBalance -= total;
        holdings.put(s.getSymbol(), holdings.getOrDefault(s.getSymbol(), 0) + quantity);
        Transaction t = new Transaction(Transaction.Type.BUY, s.getSymbol(), quantity, price);
        transactions.add(t);
        System.out.println("Bought " + quantity + " of " + s.getSymbol() + " @ " + DF.format(price));
        return true;
    }

    public boolean sell(String symbol, int quantity, Market market) {
        String sym = symbol.toUpperCase();
        Integer have = holdings.getOrDefault(sym, 0);
        if (have < quantity) {
            System.out.println("Not enough shares to sell. You have: " + have);
            return false;
        }
        Stock s = market.getStock(sym);
        if (s == null) {
            System.out.println("Stock not found.");
            return false;
        }
        double price = s.getPrice();
        double total = price * quantity;
        cashBalance += total;
        int newQty = have - quantity;
        if (newQty == 0) holdings.remove(sym); else holdings.put(sym, newQty);
        Transaction t = new Transaction(Transaction.Type.SELL, sym, quantity, price);
        transactions.add(t);
        System.out.println("Sold " + quantity + " of " + sym + " @ " + DF.format(price));
        return true;
    }

    public double getPortfolioValue(Market market) {
        double value = 0.0;
        for (Map.Entry<String,Integer> e : holdings.entrySet()) {
            Stock s = market.getStock(e.getKey());
            if (s != null) {
                value += s.getPrice() * e.getValue();
            }
        }
        return value;
    }

    public double getTotalValue(Market market) {
        return getCashBalance() + getPortfolioValue(market);
    }

    public void printPortfolio(Market market) {
        System.out.println("Portfolio for: " + username);
        System.out.println("----------------------------");
        System.out.println("Cash balance: " + DF.format(cashBalance));
        System.out.println("Holdings:");
        if (holdings.isEmpty()) {
            System.out.println("  (none)");
        } else {
            System.out.println("Symbol  Qty   Price   Value");
            for (Map.Entry<String,Integer> e : holdings.entrySet()) {
                Stock s = market.getStock(e.getKey());
                if (s != null) {
                    double price = s.getPrice();
                    double value = price * e.getValue();
                    System.out.printf("%-6s %4d  %7s  %8s%n", e.getKey(), e.getValue(), DF.format(price), DF.format(value));
                } else {
                    System.out.printf("%-6s %4d  %7s  %8s%n", e.getKey(), e.getValue(), "N/A", "N/A");
                }
            }
        }
        System.out.println("Portfolio value: " + DF.format(getPortfolioValue(market)));
        System.out.println("Total value (cash + portfolio): " + DF.format(getTotalValue(market)));
    }
}
