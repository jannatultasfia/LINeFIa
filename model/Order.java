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
}
