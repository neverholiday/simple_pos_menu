// Simple product data class — no database or repository needed
public class Product {
    private final String name;
    private final double price;
    private final String emoji;

    public Product(String name, double price, String emoji) {
        this.name  = name;
        this.price = price;
        this.emoji = emoji;
    }

    public String getName()  { return name;  }
    public double getPrice() { return price; }
    public String getEmoji() { return emoji; }
}
