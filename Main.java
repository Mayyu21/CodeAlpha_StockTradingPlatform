import java.util.*;
import java.io.*;

public class Main {
    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=== CodeAlpha Stock Trading Platform ===");
        System.out.print("Enter your username: ");
        String uname = sc.nextLine().trim();
        if (uname.isEmpty()) uname = "demo";

        Market market = new Market();
        double initialBalance = 10000.00; // demo starting balance
        User user = Persistence.loadUser(uname, market, initialBalance);

        System.out.println("Welcome, " + user.getUsername() + "!");
        boolean running = true;
        while (running) {
            System.out.println("\nMenu:");
            System.out.println("1) Show Market");
            System.out.println("2) Simulate Market Tick (price changes)");
            System.out.println("3) Buy Stock");
            System.out.println("4) Sell Stock");
            System.out.println("5) Show Portfolio");
            System.out.println("6) Show Transaction History");
            System.out.println("7) Save (portfolio & transactions)");
            System.out.println("8) Export (CSV files already saved in data/)");
            System.out.println("0) Exit");
            System.out.print("Choose> ");
            String c = sc.nextLine().trim();
            switch (c) {
                case "1":
                    market.displayMarket();
                    break;
                case "2":
                    market.simulateTick();
                    System.out.println("Market tick simulated (prices changed).");
                    break;
                case "3":
                    System.out.print("Enter symbol to BUY: ");
                    String bSym = sc.nextLine().trim().toUpperCase();
                    System.out.print("Enter quantity: ");
                    int bQty = parseIntInput(1);
                    if (user.buy(bSym, bQty, market)) {
                        Transaction last = user.getTransactions().get(user.getTransactions().size()-1);
                        Persistence.appendTransaction(user, last);
                        Persistence.appendSnapshot(user, market);
                        Persistence.savePortfolio(user);
                    }
                    break;
                case "4":
                    System.out.print("Enter symbol to SELL: ");
                    String sSym = sc.nextLine().trim().toUpperCase();
                    System.out.print("Enter quantity: ");
                    int sQty = parseIntInput(1);
                    if (user.sell(sSym, sQty, market)) {
                        Transaction last2 = user.getTransactions().get(user.getTransactions().size()-1);
                        Persistence.appendTransaction(user, last2);
                        Persistence.appendSnapshot(user, market);
                        Persistence.savePortfolio(user);
                    }
                    break;
                case "5":
                    user.printPortfolio(market);
                    break;
                case "6":
                    List<Transaction> txs = user.getTransactions();
                    if (txs.isEmpty()) System.out.println("No transactions yet.");
                    else {
                        for (Transaction t : txs) {
                            System.out.println(t);
                        }
                    }
                    break;
                case "7":
                    Persistence.savePortfolio(user);
                    Persistence.saveTransactions(user);
                    System.out.println("Saved portfolio & transactions to data/ directory.");
                    break;
                case "8":
                    System.out.println("CSV files are in data/ directory: " + user.getUsername() + "_portfolio.csv, _transactions.csv, _snapshots.csv");
                    break;
                case "0":
                    Persistence.savePortfolio(user);
                    Persistence.saveTransactions(user);
                    System.out.println("Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }
        sc.close();
    }

    private static int parseIntInput(int min) {
        while (true) {
            String s = sc.nextLine().trim();
            try {
                int v = Integer.parseInt(s);
                if (v < min) {
                    System.out.print("Enter a number >= " + min + ": ");
                    continue;
                }
                return v;
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid number: ");
            }
        }
    }
}
