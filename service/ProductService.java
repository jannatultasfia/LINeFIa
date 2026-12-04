package service;

import model.CartItem;
import model.Order;
import model.Product;
import model.Shipping;
import model.User;
import model.Validator;
import payment.PaymentMethod;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class ProductService {
    private final List<Product> products = new ArrayList<>();
    private final List<User> users = new ArrayList<>();
    private final List<Order> orders = new ArrayList<>();

    private User currentUser = null;
    private int nextProductId = 101;
    private int nextUserId = 1;
    private int nextOrderNumber = 1001;

    public ProductService() {
        seedInitialData();
    }

    private void seedInitialData() {
        User admin = new User(nextUserId++, "tasfia", "tasfiaboss142", "Tasfia", "tasfia@linefia.com", "Sylhet, Bangladesh", "01700000000", true);
        users.add(admin);

        addProductInternal(new Product(nextProductId++, "MacBook Pro 16\"", "Computers", 306900.00, 12, "Processor: Apple M3 Max; RAM: 36GB; Storage: 1TB SSD; Display: Liquid Retina XDR"));
        addProductInternal(new Product(nextProductId++, "Dell XPS 15", "Computers", 220900.00, 15, "Processor: Intel Core i9; RAM: 32GB; Storage: 1TB NVMe; Display: OLED 3.5K touch screen"));
        addProductInternal(new Product(nextProductId++, "iPhone 16 Pro Max", "Smartphones", 147200.00, 25, "Body: Titanium finish; Processor: A18 Pro chip; Camera: 48MP camera system; Storage: 256GB"));
        addProductInternal(new Product(nextProductId++, "Samsung Galaxy S25 Ultra", "Smartphones", 159600.00, 18, "Processor: Snapdragon 8 Elite; Camera: 200MP; Stylus: S Pen included; Storage: 512GB"));
        addProductInternal(new Product(nextProductId++, "Sony WH-1000XM5", "Audio", 43000.00, 30, "Type: Wireless headphones; Noise Cancellation: Industry leading; Microphone: Yes"));
        addProductInternal(new Product(nextProductId++, "AirPods Pro (2nd Gen)", "Audio", 28100.00, 40, "Noise Cancellation: Active Noise Cancellation; Audio: Adaptive Audio; Charging Case: USB-C MagSafe case"));
        addProductInternal(new Product(nextProductId++, "Logitech MX Master 3S", "Accessories", 12300.00, 50, "Type: Ergonomic mouse; Clicks: Quiet clicks; Tracking: 8K DPI, works on glass"));
        addProductInternal(new Product(nextProductId++, "Keychron Q1 Pro Mechanical", "Accessories", 24400.00, 20, "Type: Custom mechanical keyboard; Connectivity: Wireless; Lighting: RGB; Switches: Hot-swappable"));
        addProductInternal(new Product(nextProductId++, "LG UltraFine 27\" 4K", "Displays", 67500.00, 10, "Size: 27\"; Panel: IPS UHD 4K; Connectivity: USB Type-C 90W PD; HDR: HDR 400"));
        addProductInternal(new Product(nextProductId++, "Apple Watch Ultra 2", "Wearables", 98100.00, 14, "Case: Rugged titanium case; Connectivity: GPS + Cellular; GPS: Precision dual-frequency GPS"));

        applyCampaign("MacBook Pro 16\"", 10);
        applyCampaign("iPhone 16 Pro Max", 8);
        applyCampaign("Samsung Galaxy S25 Ultra", 12);
        applyCampaign("Sony WH-1000XM5", 20);
        applyCampaign("AirPods Pro (2nd Gen)", 15);
        applyCampaign("Logitech MX Master 3S", 25);
        applyCampaign("Keychron Q1 Pro Mechanical", 18);
    }

    private void applyCampaign(String productName, int percent) {
        for (int i = 0; i < products.size(); i++) {
            Product p = products.get(i);
            if (p.getName().equals(productName)) {
                p.setDiscountPercent(percent);
                return;
            }
        }
    }

    public synchronized List<Product> getDiscountedProducts() {
        List<Product> result = new ArrayList<>();

        for (int i = 0; i < products.size(); i++) {
            Product p = products.get(i);
            if (p.isOnSale()) {
                result.add(p);
            }
        }

        result.sort((a, b) -> Integer.compare(b.getDiscountPercent(), a.getDiscountPercent()));
        return result;
    }

    private void addProductInternal(Product p) {
        products.add(p);
    }

    public synchronized List<Product> getAllProducts() {
        return new ArrayList<>(products);
    }

    public synchronized Product getProductById(int id) {
        for (int i = 0; i < products.size(); i++) {
            Product p = products.get(i);
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    public synchronized List<String> getCategories() {
        Set<String> categories = new LinkedHashSet<>();
        categories.add("All Categories");

        for (int i = 0; i < products.size(); i++) {
            Product p = products.get(i);

            if (p.getCategory() != null && !p.getCategory().trim().isEmpty()) {
                categories.add(p.getCategory().trim());
            }
        }

        return new ArrayList<>(categories);
    }

    public synchronized List<Product> searchProducts(String query, String category) {
        List<Product> result = new ArrayList<>();
        String lowerQuery = (query == null) ? "" : query.toLowerCase().trim();

        String[] words = lowerQuery.isEmpty() ? new String[0] : lowerQuery.split("\\s+");
        boolean filterCategory = category != null && !category.equalsIgnoreCase("All Categories");

        for (int i = 0; i < products.size(); i++) {
            Product p = products.get(i);

            boolean matchesCategory = !filterCategory || p.getCategory().equalsIgnoreCase(category);

            String haystack = ((p.getName() == null ? "" : p.getName()) + " "
                    + (p.getCategory() == null ? "" : p.getCategory()) + " "
                    + (p.getDescription() == null ? "" : p.getDescription())).toLowerCase();

            boolean matchesQuery = true;

            for (int j = 0; j < words.length; j++) {
                String word = words[j];

                if (!haystack.contains(word)) {
                    matchesQuery = false;
                    break;
                }
            }

            if (matchesCategory && matchesQuery) {
                result.add(p);
            }
        }

        return result;
    }

    public synchronized boolean addProduct(Product product) {
        if (product == null) return false;

        product.setId(nextProductId++);
        products.add(product);
        return true;
    }

    public synchronized boolean updateProduct(Product product) {
        if (product == null) return false;

        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getId() == product.getId()) {
                products.set(i, product);
                return true;
            }
        }
        return false;
    }

    public synchronized boolean deleteProduct(int productId) {
        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getId() == productId) {
                products.remove(i);
                return true;
            }
        }
        return false;
    }

    public synchronized User authenticate(String username, String password) {
        if (username == null || password == null) return null;

        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);

            if (u.getUsername().equalsIgnoreCase(username.trim()) && u.getPassword().equals(password)) {
                this.currentUser = u;
                return u;
            }
        }

        return null;
    }

    public synchronized boolean register(User user) {
        if (user == null || user.getUsername() == null || user.getPassword() == null) return false;

        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);

            if (u.getUsername().equalsIgnoreCase(user.getUsername().trim())) {
                return false;
            }
        }

        user.setId(nextUserId++);
        users.add(user);
        this.currentUser = user;
        return true;
    }

    public synchronized void logout() {
        this.currentUser = null;
    }

    public synchronized User getCurrentUser() {
        return currentUser;
    }

    public synchronized void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public synchronized boolean isLoggedIn() {
        return currentUser != null;
    }

    public synchronized boolean isAdmin() {
        return currentUser != null && currentUser.isAdmin();
    }

    public synchronized List<User> getAllUsers() {
        if (!isAdmin()) return new ArrayList<>();
        return new ArrayList<>(users);
    }

    public synchronized int countOrdersOf(User user) {
        int count = 0;
        for (int i = 0; i < orders.size(); i++) {
            Order o = orders.get(i);

            if (o.getUser().getId() == user.getId()) {
                count++;
            }
        }
        return count;
    }

    private User findUserById(int userId) {
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);

            if (u.getId() == userId) {
                return u;
            }
        }
        return null;
    }

    private int countAdmins() {
        int count = 0;
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);

            if (u.isAdmin()) {
                count++;
            }
        }
        return count;
    }

    private boolean isCurrentUser(User u) {
        return currentUser != null && currentUser.getId() == u.getId();
    }

    public synchronized String adminAddUser(String username, String password, String fullName, String email, String phone, String address, boolean admin) {
        if (!isAdmin()) return "Only an administrator can manage users.";
        String error = Validator.checkNewUser(username, password, fullName, email, phone, address);
        if (error != null) return error;
        username = username.trim();

        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            if (u.getUsername().equalsIgnoreCase(username)) {
                return "Username already exists.";
            }
        }
        users.add(new User(nextUserId++, username, password.trim(), fullName.trim(), email.trim(), address.trim(), phone.trim(), admin));
        return null;
    }

    public synchronized String adminUpdateUser(int userId, String fullName, String email, String phone, String address, boolean admin) {
        if (!isAdmin()) return "Only an administrator can manage users.";

        User u = findUserById(userId);
        if (u == null) return "User not found.";

        String error = Validator.checkProfile(fullName, email, phone, address);
        if (error != null) return error;

        if (u.isAdmin() && !admin) {
            if (isCurrentUser(u)) return "You cannot remove your own admin role.";
            if (countAdmins() <= 1) return "At least one administrator is required.";
        }

        u.setFullName(fullName.trim());
        u.setEmail(email.trim());
        u.setPhone(phone.trim());
        u.setAddress(address.trim());
        u.setAdmin(admin);

        return null;
    }

    public synchronized String adminResetPassword(int userId, String newPassword) {
        if (!isAdmin()) return "Only an administrator can manage users.";

        User u = findUserById(userId);
        if (u == null) return "User not found.";

        String error = Validator.checkPassword(newPassword);
        if (error != null) return error;

        u.setPassword(newPassword.trim());
        return null;
    }

    public synchronized String adminDeleteUser(int userId) {
        if (!isAdmin()) return "Only an administrator can manage users.";

        User u = findUserById(userId);
        if (u == null) return "User not found.";

        if (isCurrentUser(u)) return "You cannot delete your own account while signed in.";
        if (u.isAdmin() && countAdmins() <= 1) return "At least one administrator is required.";

        users.remove(u);
        return null;
    }

    public synchronized boolean updateProfile(String fullName, String email, String address, String phone, String newPassword) {
        if (currentUser == null) return false;

        currentUser.setFullName(fullName);
        currentUser.setEmail(email);
        currentUser.setAddress(address);
        currentUser.setPhone(phone);

        if (newPassword != null && !newPassword.trim().isEmpty()) {
            currentUser.setPassword(newPassword.trim());
        }
        return true;
    }

    public synchronized Order placeOrder(ShoppingCart cart, PaymentMethod paymentMethod, String shippingAddress) throws Exception {
        if (currentUser == null) {
            throw new IllegalStateException("You must be logged in to place an order.");
        }

        else if (cart == null || cart.isEmpty()) {
            throw new IllegalStateException("Your shopping cart is empty.");
        }

        else if (paymentMethod == null) {
            throw new IllegalArgumentException("Please choose a valid payment method.");
        }

        List<CartItem> cartItems = cart.getItems();

        // check stock before taking payment
        for (int i = 0; i < cartItems.size(); i++) {
            CartItem item = cartItems.get(i);
            Product currentProduct = getProductById(item.getProduct().getId());
            if (currentProduct == null || !currentProduct.isAvailable(item.getQuantity())) {
                throw new IllegalStateException("Item '" + item.getProduct().getName() + "' is out of stock or insufficient quantity!");
            }
        }

        String deliveryAddress = shippingAddress != null && !shippingAddress.trim().isEmpty() ? shippingAddress.trim() : currentUser.getAddress();

        // shipping fee depends on the address (inside/outside Sylhet)
        double shippingFee = Shipping.feeFor(deliveryAddress);
        double totalAmount = cart.getTotalAmount() + shippingFee;

        // payment class handle validation
        boolean paymentSuccess = paymentMethod.processPayment(totalAmount);
        if (!paymentSuccess) {
            throw new IllegalArgumentException("Payment failed! Please check your payment details.");
        }

        for (int i = 0; i < cartItems.size(); i++) {
            CartItem item = cartItems.get(i);
            Product currentProduct = getProductById(item.getProduct().getId());
            if (currentProduct != null) {
                currentProduct.reduceStock(item.getQuantity());
            }
        }

        String orderId = "ORD-" + (nextOrderNumber++);

        Order order = new Order(
                orderId,
                currentUser,
                cart.getItems(),
                totalAmount,
                shippingFee,
                paymentMethod.getMethodName(),
                paymentMethod.getPaymentDetails(),
                deliveryAddress
        );
        orders.add(0, order);
        cart.clear();
        return order;
    }

    public synchronized List<Order> getUserOrders(User user) {
        if (user == null) return Collections.emptyList();
        List<Order> result = new ArrayList<>();
        for (int i = 0; i < orders.size(); i++) {
            Order o = orders.get(i);
            if (o.getUser().getId() == user.getId()) {
                result.add(o);
            }
        }
        return result;
    }

    public synchronized boolean updateOrderStatus(String orderId, String newStatus) {
        if (!isAdmin() || orderId == null || newStatus == null) return false;
        boolean valid = false;
        for (int i = 0; i < Order.STATUS_STEPS.length; i++) {
            String step = Order.STATUS_STEPS[i];
            if (step.equals(newStatus)) {
                valid = true;
                break;
            }
        }

        if (!valid) return false;
        for (int i = 0; i < orders.size(); i++) {
            Order o = orders.get(i);
            if (o.getOrderId().equals(orderId)) {
                o.setStatus(newStatus);
                return true;
            }
        }
        return false;
    }

    public synchronized List<Order> getAllOrders() {
        return new ArrayList<>(orders);
    }
}