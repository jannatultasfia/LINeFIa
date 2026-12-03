package model;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Order {

    public static final String[] STATUS_STEPS = {
        "Pending", "Accepted", "Packaging", "Courier Sent", "Out for Delivery", "Delivered"
    };

    private String orderId;
    private User user;
    private List<CartItem> items;
    private double totalAmount;
    private String paymentMethodName;
    private String paymentDetails;
    private String orderDate;
    private String status;
    private String shippingAddress;
    private double shippingFee;

    public Order(String orderId, User user, List<CartItem> items, double totalAmount, String paymentMethodName, String paymentDetails, String shippingAddress) {
        this(orderId, user, items, totalAmount, 0.0, paymentMethodName, paymentDetails, shippingAddress);
    }

    public Order(String orderId, User user, List<CartItem> items, double totalAmount, double shippingFee, String paymentMethodName, String paymentDetails, String shippingAddress) {

        this.shippingFee = shippingFee;
        this.orderId = orderId;
        this.user = user;

        this.items = new ArrayList<>();

        for (int i = 0; i < items.size(); i++) {
            CartItem item = items.get(i);
            this.items.add(new CartItem(item.getProduct(), item.getQuantity()));
        }

        this.totalAmount = totalAmount;
        this.paymentMethodName = paymentMethodName;
        this.paymentDetails = paymentDetails;
        this.shippingAddress = shippingAddress;
        this.status = STATUS_STEPS[0];

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        this.orderDate = sdf.format(new Date());
    }

    public String getOrderId() {
        return orderId;
    }

    public User getUser() {
        return user;
    }

    public List<CartItem> getItems() {
        return items;
    }

    public double getShippingFee() {
        return shippingFee;
    }

    public String getFormattedShippingFee() {
        return Money.format(shippingFee);
    }

    public double getSubtotal() {
        return totalAmount - shippingFee;
    }

    public String getFormattedSubtotal() {
        return Money.format(getSubtotal());
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public String getFormattedTotal() {
        return Money.format(totalAmount);
    }

    public String getPaymentMethodName() {
        return paymentMethodName;
    }

    public String getPaymentDetails() {
        return paymentDetails;
    }

    public String getOrderDate() {
        return orderDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getStatusIndex() {
        for (int i = 0; i < STATUS_STEPS.length; i++) {
            if (STATUS_STEPS[i].equalsIgnoreCase(status)) {
                return i;
            }
        }
        return 0;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }

    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }

    public int getItemCount() {
        int count = 0;

        for (int i = 0; i < items.size(); i++) {
            count += items.get(i).getQuantity();
        }

        return count;
    }

    public String getItemsSummary() {
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < items.size(); i++) {
            CartItem it = items.get(i);

            sb.append(it.getProduct().getName())
              .append(" (x")
              .append(it.getQuantity())
              .append(")");

            if (i < items.size() - 1) {
                sb.append(", ");
            }
        }

        return sb.toString();
    }
}
