package model;

public class CartItem {
    private Product product;
    private int quantity;

    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void incrementQuantity(int amount) {
        this.quantity += amount;
    }

    public void decrementQuantity(int amount) {
        this.quantity = Math.max(0, this.quantity - amount);
    }

    public double getTotalPrice() {
        return product.getFinalPrice() * quantity;
    }

    public String getFormattedTotal() {
        return Money.format(getTotalPrice());
    }

    @Override
    public String toString() {
        return product.getName() + " x " + quantity + " = " + getFormattedTotal();
    }
}
