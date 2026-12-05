package model;

public class Product {
    private int id;
    private String name;
    private String category;
    private double price;
    private int stockQuantity;
    private String description;
    private int discountPercent;

    public Product(int id, String name, String category, double price, int stockQuantity, String description) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.description = description;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isAvailable(int requestedQuantity) {
        return this.stockQuantity >= requestedQuantity;
    }

    public boolean reduceStock(int quantity) {
        if (isAvailable(quantity)) {
            this.stockQuantity -= quantity;
            return true;
        }
        return false;
    }

    public void addStock(int quantity) {
        if (quantity > 0) {
            this.stockQuantity += quantity;
        }
    }

    public int getDiscountPercent() {
        return discountPercent;
    }

    public void setDiscountPercent(int discountPercent) {
        this.discountPercent = Math.max(0, Math.min(90, discountPercent));
    }

    public boolean isOnSale() {
        return discountPercent > 0;
    }

    public double getFinalPrice() {
        if (!isOnSale()) return price;
        return Math.round(price * (100 - discountPercent)) / 100.0;
    }

    public double getSavings() {
        return price - getFinalPrice();
    }

    public String getFormattedPrice() {
        return Money.format(getFinalPrice());
    }

    public String getFormattedOriginalPrice() {
        return Money.format(price);
    }

    @Override
    public String toString() {
        return name + " (" + getFormattedPrice() + ")";
    }
}
