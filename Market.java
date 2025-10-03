import java.util.*;

public class Market {
    private Map<String, Stock> stocks = new LinkedHashMap<>();
    private Random rng = new Random();

    public Market() {
        // initial sample stocks (mix global + Indian)
        addStock(new Stock("AAPL", "Apple Inc.", 150.00));
        addStock(new Stock("GOOGL", "Alphabet Inc.", 2800.00));
        addStock(new Stock("MSFT", "Microsoft Corp.", 300.00));
        addStock(new Stock("TSLA", "Tesla Inc.", 700.00));
        addStock(new Stock("AMZN", "Amazon.com", 3400.00));
        addStock(new Stock("INFY", "Infosys Ltd", 20.00));
        addStock(new Stock("TCS", "TCS Ltd", 70.00));
    }

    public void addStock(Stock s) {
        stocks.put(s.getSymbol(), s);
    }

    public Stock getStock(String symbol) {
        if (symbol == null) return null;
        return stocks.get(symbol.toUpperCase());
    }

    public Collection<Stock> getAllStocks() {
        return stocks.values();
    }

    // Simulate a price tick: each stock changes by -3% .. +3%
    public void simulateTick() {
        for (Stock s : stocks.values()) {
            double changePct = (rng.nextDouble() * 6.0) - 3.0; // -3 .. +3
            s.applyChange(changePct / 100.0);
        }
    }

    public void displayMarket() {
        System.out.println("Symbol Name               Price");
        System.out.println("------------------------------------");
        for (Stock s : stocks.values()) {
            System.out.println(s);
        }
        System.out.println();
    }
}
