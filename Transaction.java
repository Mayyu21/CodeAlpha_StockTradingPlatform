import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaction {
    public enum Type { BUY, SELL }

    private String timestamp;
    private Type type;
    private String symbol;
    private int quantity;
    private double price; // price per share
    private double total; // price * quantity

    private static final DateTimeFormatter F = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public Transaction(Type type, String symbol, int quantity, double price) {
        this.timestamp = LocalDateTime.now().format(F);
        this.type = type;
        this.symbol = symbol.toUpperCase();
        this.quantity = quantity;
        this.price = price;
        this.total = price * quantity;
    }

    public String getTimestamp() { return timestamp; }
    public Type getType() { return type; }
    public String getSymbol() { return symbol; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }
    public double getTotal() { return total; }

    public String toCSV() {
        return String.format("%s,%s,%s,%d,%.2f,%.2f", timestamp, type.name(), symbol, quantity, price, total);
    }

    @Override
    public String toString() {
        return String.format("%s | %-4s | %-5s | %4d @ %7.2f | total: %7.2f", timestamp, type.name(), symbol, quantity, price, total);
    }
}
