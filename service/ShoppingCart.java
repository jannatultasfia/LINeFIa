package service;

import model.CartItem;
import model.Product;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ShoppingCart {
    private final Map<Integer, CartItem> itemMap;

    public ShoppingCart() {
        this.itemMap = new LinkedHashMap<>();
    }

    public boolean addItem(Product product, int quantity) {
        if (product == null || quantity <= 0) return false;

        int currentInCart = itemMap.containsKey(product.getId())
                ? itemMap.get(product.getId()).getQuantity() : 0;

        if (!product.isAvailable(currentInCart + quantity)) {
            return false;
        }

        if (itemMap.containsKey(product.getId())) {
            itemMap.get(product.getId()).incrementQuantity(quantity);
        } else {
            itemMap.put(product.getId(), new CartItem(product, quantity));
        }

        return true;
    }

    public boolean updateQuantity(int productId, int newQuantity) {
        if (!itemMap.containsKey(productId)) return false;

        CartItem item = itemMap.get(productId);

        if (newQuantity <= 0) {
            itemMap.remove(productId);
            return true;
        }

        if (!item.getProduct().isAvailable(newQuantity)) {
            return false;
        }
        item.setQuantity(newQuantity);
        return true;
    }

    public void removeItem(int productId) {
        itemMap.remove(productId);
    }

    public void clear() {
        itemMap.clear();
    }

    public List<CartItem> getItems() {
        return new ArrayList<>(itemMap.values());
    }

    public double getTotalAmount() {
        double total = 0.0;
        List<CartItem> items = new ArrayList<>(itemMap.values());
        for (int i = 0; i < items.size(); i++) {
            CartItem item = items.get(i);
            total += item.getTotalPrice();
        }
        return total;
    }

    public int getTotalItemCount() {
        int count = 0;
        List<CartItem> items = new ArrayList<>(itemMap.values());
        for (int i = 0; i < items.size(); i++) {
            CartItem item = items.get(i);
            count += item.getQuantity();
        }
        return count;
    }

    public boolean isEmpty() {
        return itemMap.isEmpty();
    }
}