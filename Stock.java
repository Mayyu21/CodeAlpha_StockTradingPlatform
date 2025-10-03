import java.text.DecimalFormat;

public class Stock {
    private String symbol;
    private String name;
    private double price;

    private static final DecimalFormat DF = new DecimalFormat("#0.00");

    public Stock(String symbol, String name, double price) {
        this.symbol = symbol.toUpperCase();
        this.name = name;
        this.price = price;
    }

    public String getSymbol() { return symbol; }
    public String getName() { return name; }
    public double getPrice() { return price; }

    // apply a fractional change (e.g. 0.02 = +2%)
    public void applyChange(double fraction) {
        price = Math.max(0.01, price * (1.0 + fraction));
    }

    @Override
    public String toString() {
        return String.format("%-6s %-18s %9s", symbol, name, DF.format(price));
    }

    public String toCSV() {
        return symbol + "," + name + "," + String.format("%.2f", price);
    }
}
