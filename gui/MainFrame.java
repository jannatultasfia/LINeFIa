package gui;

import model.CartItem;
import model.Money;
import model.Order;
import model.Product;
import model.User;
import model.Validator;
import service.ProductService;
import service.ShoppingCart;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class MainFrame extends JFrame {
    private final ProductService productService;
    private final ShoppingCart shoppingCart;

    private JPanel contentContainer;
    private CardLayout cardLayout;

    private ProductPanel productPanel;
    private CartPanel cartPanel;
    private CheckoutPanel checkoutPanel;
    private JPanel orderHistoryPanel;
    private JPanel profilePanel;
    private UserManagementPanel usersPanel;

    private JButton userProfileChip;
    private JButton loginBtn;
    private JButton registerBtn;
    private JButton logoutBtn;

    private final List<JButton> navButtons = new ArrayList<>();
    private JButton navHomeBtn;
    private JButton navProductsBtn;
    private JButton navCategoryBtn;
    private JButton navAboutBtn;
    private JButton navContactBtn;
    private String activeCard = "HOME";

    private JButton navCartBtn;
    private JButton navOrdersBtn;
    private JButton navUsersBtn;

    private JPanel campaignGrid;
    private JPanel categoryGrid;
    private JTextField contactNameField;
    private JTextField contactEmailField;
    private JTextArea contactMessageArea;

    private JTable ordersTable;
    private DefaultTableModel ordersTableModel;

    private JTextField profileFullNameField;
    private JTextField profileUsernameField;
    private JTextField profileEmailField;
    private JTextField profilePhoneField;
    private JTextArea profileAddressArea;
    private JPasswordField profilePasswordField;
    private JLabel profileRoleLabel;

    public MainFrame(ProductService productService, ShoppingCart shoppingCart) {
        this.productService = productService;
        this.shoppingCart = shoppingCart;

        setTitle("LINeFIa");
        setSize(1140, 760);
        setMinimumSize(new Dimension(960, 640));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        updateUserUI();
        updateCartBadge();
        highlightActiveNav("HOME");
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.setBackground(UITheme.NAV_DARK);

        JPanel authBar = new JPanel(new BorderLayout());
        authBar.setOpaque(false);
        authBar.setBorder(new EmptyBorder(12, 24, 12, 24));

        JPanel brandPanel = new JPanel();
        brandPanel.setLayout(new BoxLayout(brandPanel, BoxLayout.Y_AXIS));
        brandPanel.setOpaque(false);

        JLabel brandTitle = new JLabel("LINeFIa");
        brandTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        brandTitle.setForeground(Color.WHITE);

        brandPanel.add(brandTitle);
        authBar.add(brandPanel, BorderLayout.WEST);

        JPanel authRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        authRight.setOpaque(false);

        userProfileChip = new JButton("Guest User");
        userProfileChip.setFont(UITheme.FONT_BOLD);
        userProfileChip.setForeground(new Color(241, 245, 249));
        userProfileChip.setBackground(new Color(51, 65, 85));
        userProfileChip.setFocusPainted(false);
        userProfileChip.setBorderPainted(false);
        userProfileChip.setOpaque(true);
        userProfileChip.setCursor(new Cursor(Cursor.HAND_CURSOR));
        userProfileChip.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(100, 116, 139), 1),
                new EmptyBorder(6, 14, 6, 14)
        ));
        userProfileChip.setToolTipText("Click to view and edit your profile");
        userProfileChip.addActionListener(e -> {
            if (productService.isLoggedIn()) {
                showPanel("PROFILE");
            } else {
                promptLogin();
            }
        });

        Color chipBg = new Color(51, 65, 85);
        Color chipHover = new Color(71, 85, 105);
        userProfileChip.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                userProfileChip.setBackground(chipHover);
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                userProfileChip.setBackground(chipBg);
            }
        });
        navCartBtn = UITheme.createButton("Cart (0)", UITheme.NAV_HOVER, Color.WHITE);
        navCartBtn.addActionListener(e -> showPanel("CART"));
        navOrdersBtn = UITheme.createButton("Orders", UITheme.NAV_HOVER, Color.WHITE);
        navOrdersBtn.addActionListener(e -> showPanel("ORDERS"));
        navUsersBtn = UITheme.createButton("Manage Users", UITheme.NAV_HOVER, Color.WHITE);
        navUsersBtn.addActionListener(e -> showPanel("USERS"));
        authRight.add(navUsersBtn);
        authRight.add(navCartBtn);
        authRight.add(navOrdersBtn);
        authRight.add(userProfileChip);

        loginBtn = UITheme.createButton("Sign In", UITheme.PRIMARY, Color.WHITE);
        loginBtn.addActionListener(e -> promptLogin());

        registerBtn = UITheme.createButton("Register", UITheme.SUCCESS, Color.WHITE);
        registerBtn.addActionListener(e -> promptRegister());

        logoutBtn = UITheme.createButton("Logout", UITheme.DANGER, Color.WHITE);
        logoutBtn.addActionListener(e -> handleLogout());

        authRight.add(loginBtn);
        authRight.add(registerBtn);
        authRight.add(logoutBtn);
        authBar.add(authRight, BorderLayout.EAST);

        topContainer.add(authBar, BorderLayout.NORTH);

        JPanel navBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        navBar.setBackground(UITheme.NAV_BAR);
        navBar.setBorder(new EmptyBorder(0, 18, 6, 18));

        navHomeBtn = createNavButton("Home", "HOME");
        navProductsBtn = createNavButton("Products", "PRODUCTS");
        navCategoryBtn = createNavButton("Category", "CATEGORY");
        navAboutBtn = createNavButton("About", "ABOUT");
        navContactBtn = createNavButton("Contact", "CONTACT");

        navBar.add(navHomeBtn);
        navBar.add(navProductsBtn);
        navBar.add(navCategoryBtn);
        navBar.add(navAboutBtn);
        navBar.add(navContactBtn);

        topContainer.add(navBar, BorderLayout.SOUTH);
        add(topContainer, BorderLayout.NORTH);

        cardLayout = new CardLayout();
        contentContainer = new JPanel(cardLayout);

        productPanel = new ProductPanel(productService, shoppingCart, this);
        cartPanel = new CartPanel(productService, shoppingCart, this);
        checkoutPanel = new CheckoutPanel(productService, shoppingCart, this);
        orderHistoryPanel = createOrderHistoryPanel();
        profilePanel = createProfilePanel();
        usersPanel = new UserManagementPanel(productService, this);

        contentContainer.add(createHomePanel(), "HOME");
        contentContainer.add(productPanel, "PRODUCTS");
        contentContainer.add(createCategoryPanel(), "CATEGORY");
        contentContainer.add(createAboutPanel(), "ABOUT");
        contentContainer.add(createContactPanel(), "CONTACT");
        contentContainer.add(cartPanel, "CART");
        contentContainer.add(checkoutPanel, "CHECKOUT");
        contentContainer.add(orderHistoryPanel, "ORDERS");
        contentContainer.add(profilePanel, "PROFILE");
        contentContainer.add(usersPanel, "USERS");

        add(contentContainer, BorderLayout.CENTER);
    }

    private JLabel createWrappedText(String text) {
        JLabel lbl = new JLabel("<html><div style='width:640px'>" + text + "</div></html>");
        lbl.setFont(UITheme.FONT_REGULAR);
        lbl.setForeground(UITheme.TEXT_DARK);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JPanel createHomePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBorder(new EmptyBorder(24, 28, 24, 28));
        panel.setBackground(UITheme.BG_MAIN);

        JPanel card = UITheme.createCard(null);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Welcome to LINeFIa");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(UITheme.TEXT_DARK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton shopBtn = UITheme.createButton("Start Shopping", UITheme.PRIMARY, Color.WHITE, 160, 40);
        shopBtn.setMaximumSize(new Dimension(160, 40));
        shopBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        shopBtn.addActionListener(e -> showPanel("PRODUCTS"));

        card.add(title);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(createWrappedText("Browse our catalog, find products by category, add them to your cart and check out in a few clicks."));
        card.add(Box.createRigidArea(new Dimension(0, 20)));
        card.add(shopBtn);

        JPanel campaign = new JPanel(new BorderLayout(0, 12));
        campaign.setOpaque(false);

        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(new Color(220, 38, 38));
        banner.setBorder(new EmptyBorder(12, 18, 12, 18));
        JLabel bannerTitle = new JLabel("MEGA DISCOUNT CAMPAIGN");
        bannerTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        bannerTitle.setForeground(Color.WHITE);
        JLabel bannerSub = new JLabel("Limited time offers on our best-selling products. Grab them before they are gone!");
        bannerSub.setFont(UITheme.FONT_REGULAR);
        bannerSub.setForeground(new Color(254, 226, 226));
        JPanel bannerText = new JPanel(new GridLayout(2, 1, 0, 2));
        bannerText.setOpaque(false);
        bannerText.add(bannerTitle);
        bannerText.add(bannerSub);
        banner.add(bannerText, BorderLayout.CENTER);
        campaign.add(banner, BorderLayout.NORTH);

        campaignGrid = new JPanel(new GridLayout(0, 3, 14, 14));
        campaignGrid.setOpaque(false);
        JPanel gridWrap = new JPanel(new BorderLayout());
        gridWrap.setOpaque(false);
        gridWrap.add(campaignGrid, BorderLayout.NORTH);
        JScrollPane campaignScroll = new JScrollPane(gridWrap);
        campaignScroll.setBorder(null);
        campaignScroll.setOpaque(false);
        campaignScroll.getViewport().setOpaque(false);
        campaignScroll.getVerticalScrollBar().setUnitIncrement(16);
        campaign.add(campaignScroll, BorderLayout.CENTER);

        panel.add(card, BorderLayout.NORTH);
        panel.add(campaign, BorderLayout.CENTER);
        refreshCampaign();
        return panel;
    }

    private void refreshCampaign() {
        if (campaignGrid == null) return;
        campaignGrid.removeAll();
        List<Product> deals = productService.getDiscountedProducts();
        if (deals.isEmpty()) {
            campaignGrid.setLayout(new FlowLayout(FlowLayout.LEFT));
            JLabel none = new JLabel("No discount offers are running right now. Check back soon!");
            none.setFont(UITheme.FONT_REGULAR);
            none.setForeground(UITheme.TEXT_MUTED);
            campaignGrid.add(none);
        } else {
            campaignGrid.setLayout(new GridLayout(0, 3, 14, 14));
            for (Product p : deals) {
                campaignGrid.add(createProductBox(p));
            }
            for (int i = deals.size(); i % 3 != 0; i++) {
                JPanel filler = new JPanel();
                filler.setOpaque(false);
                campaignGrid.add(filler);
            }
        }
        campaignGrid.revalidate();
        campaignGrid.repaint();
    }

    private JPanel createProductBox(Product p) {
        JPanel box = UITheme.createCard(null);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));

        JLabel badge = new JLabel(p.isOnSale() ? " " + p.getDiscountPercent() + "% OFF " : " ");
        badge.setFont(UITheme.FONT_BOLD);
        badge.setForeground(Color.WHITE);
        badge.setBackground(new Color(220, 38, 38));
        badge.setOpaque(p.isOnSale());
        badge.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel name = new JLabel("<html><div style='width:170px;height:34px'>" + p.getName().replace("<", "&lt;") + "</div></html>");
        name.setFont(UITheme.FONT_HEADER);
        name.setForeground(UITheme.TEXT_DARK);
        name.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel category = new JLabel(p.getCategory());
        category.setFont(UITheme.FONT_SMALL);
        category.setForeground(UITheme.TEXT_MUTED);
        category.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel oldPrice = new JLabel(p.isOnSale() ? "<html><strike>" + p.getFormattedOriginalPrice() + "</strike></html>" : " ");
        oldPrice.setFont(UITheme.FONT_REGULAR);
        oldPrice.setForeground(UITheme.TEXT_MUTED);
        oldPrice.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel newPrice = new JLabel(p.getFormattedPrice());
        newPrice.setFont(new Font("Segoe UI", Font.BOLD, 16));
        newPrice.setForeground(new Color(22, 101, 52));
        newPrice.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel save = new JLabel(p.isOnSale() ? "You save " + Money.format(p.getSavings()) : " ");
        save.setFont(UITheme.FONT_SMALL);
        save.setForeground(new Color(220, 38, 38));
        save.setAlignmentX(Component.LEFT_ALIGNMENT);

        boolean inStock = p.getStockQuantity() > 0;
        JLabel stock = new JLabel(inStock ? p.getStockQuantity() + " In Stock" : "Out of Stock");
        stock.setFont(UITheme.FONT_SMALL);
        stock.setForeground(inStock ? new Color(21, 128, 61) : UITheme.DANGER);
        stock.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton cartBtn = UITheme.createButton("Cart", UITheme.NAV_BAR, Color.WHITE, 80, 32);
        cartBtn.setEnabled(inStock);
        cartBtn.addActionListener(e -> addToCartFromHome(p, false));

        JButton buyBtn = UITheme.createButton("Buy", UITheme.SUCCESS, Color.WHITE, 80, 32);
        buyBtn.setEnabled(inStock);
        buyBtn.addActionListener(e -> addToCartFromHome(p, true));

        JPanel actions = new JPanel(new BorderLayout());
        actions.setOpaque(false);
        actions.setAlignmentX(Component.LEFT_ALIGNMENT);
        actions.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        actions.add(cartBtn, BorderLayout.WEST);
        actions.add(buyBtn, BorderLayout.EAST);

        box.add(badge);
        box.add(Box.createRigidArea(new Dimension(0, 8)));
        box.add(name);
        box.add(category);
        box.add(Box.createRigidArea(new Dimension(0, 8)));
        box.add(oldPrice);
        box.add(newPrice);
        box.add(save);
        box.add(stock);
        box.add(Box.createRigidArea(new Dimension(0, 10)));
        box.add(actions);
        return box;
    }

    private void addToCartFromHome(Product p, boolean buyNow) {
        if (!productService.isLoggedIn()) {
            JOptionPane.showMessageDialog(this, "Please sign in to your account to add products to the cart.",
                    "Login Required", JOptionPane.INFORMATION_MESSAGE);
            promptLogin();
            return;
        }
        if (buyNow) {
            buyNow(p);
            return;
        }
        if (!shoppingCart.addItem(p, 1)) {
            JOptionPane.showMessageDialog(this, "Cannot add item: requested quantity exceeds current available stock.",
                    "Stock Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        updateCartBadge();
        JOptionPane.showMessageDialog(this, "Added 1 x " + p.getName() + " to your cart!",
                "Cart Updated", JOptionPane.INFORMATION_MESSAGE);
    }

    // Buy button checkout only this product, main cart stays unchanged
    public void buyNow(Product p) {
        ShoppingCart single = new ShoppingCart();
        if (!single.addItem(p, 1)) {
            JOptionPane.showMessageDialog(this, "Cannot buy item: it is out of stock.",
                    "Stock Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        checkoutPanel.useBuyNowCart(single);
        showPanel("CHECKOUT");
    }

    public void checkoutCart() {
        checkoutPanel.useMainCart();
        showPanel("CHECKOUT");
    }

    private JPanel createCategoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBorder(new EmptyBorder(24, 28, 24, 28));
        panel.setBackground(UITheme.BG_MAIN);

        JLabel title = new JLabel("Shop by Category");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_DARK);
        panel.add(title, BorderLayout.NORTH);

        categoryGrid = new JPanel(new GridLayout(0, 3, 14, 14));
        categoryGrid.setOpaque(false);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(categoryGrid, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(wrap);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private void refreshCategoryPanel() {
        categoryGrid.removeAll();
        List<Product> all = productService.getAllProducts();
        for (String cat : productService.getCategories()) {
            boolean allCat = cat.equalsIgnoreCase("All Categories");
            int count = 0;
            for (Product p : all) {
                if (allCat) {
                    count++;
                } else if (p.getCategory() != null && p.getCategory().trim().equalsIgnoreCase(cat)) {
                    count++;
                }
            }
            JButton btn = UITheme.createButton(cat + "  (" + count + ")", UITheme.PRIMARY, Color.WHITE, 200, 80);
            btn.setFont(UITheme.FONT_HEADER);
            btn.addActionListener(e -> showCategoryProducts(cat));
            categoryGrid.add(btn);
        }
        categoryGrid.revalidate();
        categoryGrid.repaint();
    }

    private void showCategoryProducts(String category) {
        showPanel("PRODUCTS");
        productPanel.filterByCategory(category);
        highlightActiveNav("CATEGORY");
    }

    private JPanel createAboutPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(24, 28, 24, 28));
        panel.setBackground(UITheme.BG_MAIN);

        JPanel card = UITheme.createCard("About LINeFIa");
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.add(createWrappedText("LINeFIa is a desktop e-commerce application built with Java and Java Swing "
                + "as an Object-Oriented Programming course project."));
        card.add(Box.createRigidArea(new Dimension(0, 12)));
        card.add(createWrappedText("It demonstrates encapsulation, inheritance, polymorphism and abstraction through "
                + "its product, cart, order and payment classes, with a clean separation between model, service, "
                + "payment and GUI layers."));
        card.add(Box.createRigidArea(new Dimension(0, 12)));
        card.add(createWrappedText("Customers can browse products, add them to the cart, pay by card or cash on delivery "
                + "and review their orders. Admins can also manage the product catalog and users."));

        panel.add(card, BorderLayout.NORTH);
        return panel;
    }

    private JPanel createContactPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(24, 28, 24, 28));
        panel.setBackground(UITheme.BG_MAIN);

        JPanel card = UITheme.createCard("Contact Us");
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.add(createWrappedText("Have a question or feedback? Send us a message using the form below."));
        card.add(Box.createRigidArea(new Dimension(0, 14)));

        contactNameField = UITheme.createTextField(24);
        contactEmailField = UITheme.createTextField(24);
        contactMessageArea = new JTextArea(5, 24);
        contactMessageArea.setFont(UITheme.FONT_REGULAR);
        contactMessageArea.setLineWrap(true);
        contactMessageArea.setWrapStyleWord(true);
        contactMessageArea.setBorder(new EmptyBorder(4, 8, 4, 8));
        JScrollPane messageScroll = new JScrollPane(contactMessageArea);
        messageScroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_DARK, 1));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setAlignmentX(Component.LEFT_ALIGNMENT);
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 0, 6, 12);
        gc.anchor = GridBagConstraints.NORTHWEST;

        String[] labels = {"Your Name:", "Email Address:", "Message:"};
        Component[] inputs = {contactNameField, contactEmailField, messageScroll};
        for (int i = 0; i < labels.length; i++) {
            JLabel lbl = new JLabel(labels[i]);
            lbl.setFont(UITheme.FONT_BOLD);
            lbl.setForeground(UITheme.TEXT_DARK);
            gc.gridx = 0;
            gc.gridy = i;
            gc.weightx = 0;
            form.add(lbl, gc);
            gc.gridx = 1;
            form.add(inputs[i], gc);
        }
        gc.gridx = 2;
        gc.gridy = 0;
        gc.weightx = 1;
        form.add(Box.createHorizontalGlue(), gc);
        card.add(form);
        card.add(Box.createRigidArea(new Dimension(0, 10)));

        JButton sendBtn = UITheme.createButton("Send Message", UITheme.PRIMARY, Color.WHITE, 150, 38);
        sendBtn.setMaximumSize(new Dimension(150, 38));
        sendBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        sendBtn.addActionListener(e -> sendContactMessage());
        card.add(sendBtn);

        panel.add(card, BorderLayout.NORTH);
        return panel;
    }

    private void sendContactMessage() {
        if (contactNameField.getText().trim().isEmpty()
                || contactEmailField.getText().trim().isEmpty()
                || contactMessageArea.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in your name, email and message.",
                    "Missing Information", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JOptionPane.showMessageDialog(this, "Thank you! Your message has been sent.",
                "Message Sent", JOptionPane.INFORMATION_MESSAGE);
        contactNameField.setText("");
        contactEmailField.setText("");
        contactMessageArea.setText("");
    }

    private JButton createNavButton(String text, String cardName) {
        JButton btn = new JButton(text);
        btn.setFont(UITheme.FONT_BOLD);
        btn.setForeground(new Color(226, 232, 240));
        btn.setBackground(UITheme.NAV_HOVER);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> showPanel(cardName));
        navButtons.add(btn);
        return btn;
    }

    private void highlightActiveNav(String cardName) {
        this.activeCard = cardName;
        for (JButton btn : navButtons) {
            btn.setBackground(UITheme.NAV_HOVER);
            btn.setForeground(new Color(226, 232, 240));
        }

        JButton target = null;
        if (cardName.equals("HOME")) {
            target = navHomeBtn;
        } else if (cardName.equals("PRODUCTS")) {
            target = navProductsBtn;
        } else if (cardName.equals("CATEGORY")) {
            target = navCategoryBtn;
        } else if (cardName.equals("ABOUT")) {
            target = navAboutBtn;
        } else if (cardName.equals("CONTACT")) {
            target = navContactBtn;
        }

        if (target != null) {
            target.setBackground(UITheme.PRIMARY);
            target.setForeground(Color.WHITE);
        }
    }

    public void showPanel(String cardName) {
        highlightActiveNav(cardName);
        if ("CART".equals(cardName)) {
            cartPanel.refreshCartTable();
        } else if ("CHECKOUT".equals(cardName)) {
            checkoutPanel.refreshCheckoutData();
        } else if ("ORDERS".equals(cardName)) {
            refreshOrderHistory();
        } else if ("USERS".equals(cardName)) {
            if (!productService.isAdmin()) {
                showPanel("PRODUCTS");
                return;
            }
            usersPanel.refreshTable();
        } else if ("PROFILE".equals(cardName)) {
            refreshProfileView();
        } else if ("PRODUCTS".equals(cardName)) {
            productPanel.showAll();
        } else if ("CATEGORY".equals(cardName)) {
            refreshCategoryPanel();
        } else if ("HOME".equals(cardName)) {
            refreshCampaign();
        }
        cardLayout.show(contentContainer, cardName);
    }

    public void updateCartBadge() {
        int count = shoppingCart.getTotalItemCount();
        navCartBtn.setText("Cart (" + count + ")");
    }

    public void refreshProductView() {
        productPanel.refreshProductTable();
        productPanel.refreshCategories();
        refreshCampaign();
    }

    public void updateUserUI() {
        User user = productService.getCurrentUser();
        if (user != null) {
            String roleBadge = user.isAdmin() ? "ADMIN" : "Customer";
            userProfileChip.setText(user.isAdmin() ? user.getFullName() + "  [ADMIN]" : user.getFullName());
            userProfileChip.setVisible(true);
            userProfileChip.setToolTipText("Logged in as " + user.getFullName() + " (" + roleBadge + "). Click to open Profile.");
            loginBtn.setVisible(false);
            registerBtn.setVisible(false);
            logoutBtn.setVisible(true);
            navOrdersBtn.setText(user.isAdmin() ? "All Orders" : "Orders");
            navOrdersBtn.setVisible(true);
            navUsersBtn.setVisible(user.isAdmin());
        } else {
            userProfileChip.setVisible(false);
            loginBtn.setVisible(true);
            registerBtn.setVisible(true);
            logoutBtn.setVisible(false);
            navOrdersBtn.setText("Orders");
            navOrdersBtn.setVisible(false);
            navUsersBtn.setVisible(false);
        }
        productPanel.updateAdminControls();
    }

    public void promptLogin() {
        JDialog dialog = new JDialog(this, "User / Admin Login", true);
        dialog.setLayout(new BorderLayout(15, 15));
        dialog.setSize(440, 240);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(UITheme.BG_MAIN);

        JPanel formPanel = new JPanel(new GridLayout(2, 2, 10, 14));
        formPanel.setBorder(new EmptyBorder(18, 24, 10, 24));
        formPanel.setOpaque(false);

        JTextField usernameField = UITheme.createTextField(14);
        JPasswordField passwordField = new JPasswordField();
        passwordField.setFont(UITheme.FONT_REGULAR);
        passwordField.setPreferredSize(new Dimension(150, 32));

        JLabel uLbl = new JLabel("Username:");
        uLbl.setFont(UITheme.FONT_BOLD);
        JLabel pLbl = new JLabel("Password:");
        pLbl.setFont(UITheme.FONT_BOLD);

        formPanel.add(uLbl);
        formPanel.add(usernameField);
        formPanel.add(pLbl);
        formPanel.add(UITheme.createPasswordRow(passwordField));

        dialog.add(formPanel, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new BorderLayout(8, 8));
        btnPanel.setOpaque(false);
        btnPanel.setBorder(new EmptyBorder(5, 24, 18, 24));

        JPanel actPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        actPanel.setOpaque(false);

        JButton cancelBtn = UITheme.createButton("Cancel", UITheme.BORDER_DARK, UITheme.TEXT_DARK);
        cancelBtn.addActionListener(e -> dialog.dispose());

        JButton submitBtn = UITheme.createButton("Sign In", UITheme.PRIMARY, Color.WHITE);
        submitBtn.addActionListener(e -> {
            String uname = usernameField.getText().trim();
            String pwd = new String(passwordField.getPassword());
            User u = productService.authenticate(uname, pwd);
            if (u != null) {
                dialog.dispose();
                updateUserUI();
                JOptionPane.showMessageDialog(this, "Welcome back, " + u.getFullName() + "!", "Login Success", JOptionPane.INFORMATION_MESSAGE);
                showPanel("PRODUCTS");
            } else {
                JOptionPane.showMessageDialog(dialog, "Invalid username or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        });

        actPanel.add(cancelBtn);
        actPanel.add(submitBtn);
        btnPanel.add(actPanel, BorderLayout.SOUTH);

        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    public void promptRegister() {
        JDialog dialog = new JDialog(this, "Customer Registration", true);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setSize(460, 420);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(UITheme.BG_MAIN);

        JPanel formPanel = new JPanel(new GridLayout(6, 2, 8, 12));
        formPanel.setBorder(new EmptyBorder(18, 24, 10, 24));
        formPanel.setOpaque(false);

        JTextField userField = UITheme.createTextField(14);
        JPasswordField passField = new JPasswordField();
        passField.setFont(UITheme.FONT_REGULAR);
        JTextField nameField = UITheme.createTextField(14);
        JTextField emailField = UITheme.createTextField(14);
        JTextField phoneField = UITheme.createTextField(14);
        JTextField addressField = UITheme.createTextField(14);

        formPanel.add(new JLabel("Username:"));
        formPanel.add(userField);
        formPanel.add(new JLabel("Password (min 5 characters):"));
        formPanel.add(UITheme.createPasswordRow(passField));
        formPanel.add(new JLabel("Full Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Email Address:"));
        formPanel.add(emailField);
        formPanel.add(new JLabel("Phone Number:"));
        formPanel.add(phoneField);
        formPanel.add(new JLabel("Delivery Address:"));
        formPanel.add(addressField);

        dialog.add(formPanel, BorderLayout.CENTER);

        JPanel actPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        actPanel.setOpaque(false);

        JButton cancelBtn = UITheme.createButton("Cancel", UITheme.BORDER_DARK, UITheme.TEXT_DARK);
        cancelBtn.addActionListener(e -> dialog.dispose());

        JButton registerSubmitBtn = UITheme.createButton("Create Account", UITheme.SUCCESS, Color.WHITE);
        registerSubmitBtn.addActionListener(e -> {
            String u = userField.getText().trim();
            String p = new String(passField.getPassword()).trim();
            String fn = nameField.getText().trim();
            String em = emailField.getText().trim();
            String ph = phoneField.getText().trim();
            String addr = addressField.getText().trim();

            String error = Validator.checkNewUser(u, p, fn, em, ph, addr);
            if (error != null) {
                JOptionPane.showMessageDialog(dialog, error, "Invalid Information", JOptionPane.WARNING_MESSAGE);
                return;
            }

            User newUser = new User(0, u, p, fn, em, addr, ph, false);
            boolean created = productService.register(newUser);
            if (created) {
                dialog.dispose();
                updateUserUI();
                JOptionPane.showMessageDialog(this, "Account created successfully! Welcome, " + fn + ".", "Registration Success", JOptionPane.INFORMATION_MESSAGE);
                showPanel("PRODUCTS");
            } else {
                JOptionPane.showMessageDialog(dialog, "Username already exists. Please choose another.", "Registration Failed", JOptionPane.ERROR_MESSAGE);
            }
        });

        actPanel.add(cancelBtn);
        actPanel.add(registerSubmitBtn);
        dialog.add(actPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to sign out?", "Confirm Sign Out", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            productService.logout();
            updateUserUI();
            JOptionPane.showMessageDialog(this, "You have been signed out.", "Signed Out", JOptionPane.INFORMATION_MESSAGE);
            showPanel("PRODUCTS");
        }
    }

    private JPanel createOrderHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(16, 16));
        panel.setBorder(new EmptyBorder(18, 22, 18, 22));
        panel.setBackground(UITheme.BG_MAIN);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel title = new JLabel("Order History & Invoices");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_DARK);
        topBar.add(title, BorderLayout.WEST);

        panel.add(topBar, BorderLayout.NORTH);

        String[] columns = {"Order ID", "Order Date", "Ordered Items", "Total Amount", "Status", "Details"};
        ordersTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        ordersTable = new JTable(ordersTableModel);
        UITheme.styleTable(ordersTable);

        ordersTable.getColumnModel().getColumn(0).setPreferredWidth(90);
        ordersTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        ordersTable.getColumnModel().getColumn(2).setPreferredWidth(340);
        ordersTable.getColumnModel().getColumn(3).setPreferredWidth(160);
        ordersTable.getColumnModel().getColumn(4).setPreferredWidth(90);
        ordersTable.getColumnModel().getColumn(5).setPreferredWidth(120);

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        ordersTable.getColumnModel().getColumn(0).setCellRenderer(center);
        ordersTable.getColumnModel().getColumn(1).setCellRenderer(center);
        ordersTable.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSel, boolean hasFocus, int r, int c) {
                Component comp = super.getTableCellRendererComponent(tbl, val, isSel, hasFocus, r, c);
                setHorizontalAlignment(SwingConstants.CENTER);
                setFont(UITheme.FONT_BOLD);
                if (!isSel) {
                    comp.setBackground(r % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                    String st = val == null ? "" : val.toString();
                    comp.setForeground("Delivered".equals(st) ? new Color(21, 128, 61)
                            : "Pending".equals(st) ? new Color(180, 83, 9) : UITheme.PRIMARY);
                }
                return comp;
            }
        });

        DefaultTableCellRenderer priceRenderer = new DefaultTableCellRenderer();
        priceRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        priceRenderer.setFont(UITheme.FONT_BOLD);
        priceRenderer.setForeground(new Color(22, 101, 52));
        ordersTable.getColumnModel().getColumn(3).setCellRenderer(priceRenderer);

        ordersTable.getColumnModel().getColumn(5).setCellRenderer((tbl, val, isSel, hasFocus, r, c) -> {
            JPanel cell = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 5));
            cell.setBackground(isSel ? tbl.getSelectionBackground()
                    : (r % 2 == 0 ? Color.WHITE : new Color(248, 250, 252)));
            JLabel pill = new JLabel("View Details");
            pill.setFont(UITheme.FONT_BOLD);
            pill.setForeground(Color.WHITE);
            pill.setBackground(UITheme.NAV_BAR);
            pill.setOpaque(true);
            pill.setBorder(new EmptyBorder(3, 12, 3, 12));
            cell.add(pill);
            return cell;
        });
        ordersTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = ordersTable.rowAtPoint(e.getPoint());
                int col = ordersTable.columnAtPoint(e.getPoint());
                if (row >= 0 && col == 5) {
                    showOrderDetails((String) ordersTableModel.getValueAt(row, 0));
                }
            }
        });
        ordersTable.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override
            public void mouseMoved(java.awt.event.MouseEvent e) {
                boolean over = ordersTable.rowAtPoint(e.getPoint()) >= 0
                        && ordersTable.columnAtPoint(e.getPoint()) == 5;
                ordersTable.setCursor(over ? new Cursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
            }
        });

        JScrollPane scroll = UITheme.createScrollPane(ordersTable);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    public void refreshOrderHistory() {
        ordersTableModel.setRowCount(0);
        User current = productService.getCurrentUser();
        if (current == null) return;

        List<Order> orderList = current.isAdmin() ? productService.getAllOrders() : productService.getUserOrders(current);
        for (Order o : orderList) {
            ordersTableModel.addRow(new Object[]{
                    o.getOrderId(),
                    o.getOrderDate(),
                    o.getItemsSummary(),
                    o.getFormattedTotal(),
                    o.getStatus(),
                    "View Details"
            });
        }
    }

    private void showOrderDetails(String orderId) {
        List<Order> all = productService.getAllOrders();
        Order found = null;
        for (Order o : all) {
            if (o.getOrderId().equals(orderId)) {
                found = o;
                break;
            }
        }

        if (found == null) return;

        StringBuilder sb = new StringBuilder();
        sb.append("=".repeat(67) + "\n");
        sb.append(" ".repeat(22) + "OFFICIAL ORDER INVOICE\n");
        sb.append("=".repeat(67) + "\n\n");
        sb.append(String.format("Order Reference:  %s\n", found.getOrderId()));
        sb.append(String.format("Date Placed:      %s\n", found.getOrderDate()));
        sb.append("\n");
        sb.append("CUSTOMER INFORMATION:\n");
        sb.append(String.format("Full Name:        %s\n", found.getUser().getFullName()));
        sb.append(String.format("Account Username: %s\n", found.getUser().getUsername()));
        sb.append(String.format("Email Address:    %s\n", found.getUser().getEmail()));
        sb.append(String.format("Contact Phone:    %s\n", found.getUser().getPhone()));
        sb.append("\n");
        sb.append("DELIVERY ADDRESS:\n");
        sb.append(String.format("%s\n\n", found.getShippingAddress()));
        sb.append("PAYMENT INFORMATION:\n");
        sb.append(String.format("Payment Method:   %s\n", found.getPaymentMethodName()));
        sb.append(String.format("Details / Info:   %s\n\n", found.getPaymentDetails()));
        sb.append("-".repeat(67) + "\n");
        sb.append(String.format("%-28s %-4s %16s %16s\n", "Item Name", "Qty", "Unit Price", "Subtotal"));
        sb.append("-".repeat(67) + "\n");
        for (CartItem it : found.getItems()) {
            sb.append(String.format("%-28s %-4d %16s %16s\n",
                    it.getProduct().getName(),
                    it.getQuantity(),
                    it.getProduct().getFormattedPrice(),
                    it.getFormattedTotal()));
        }
        sb.append("-".repeat(67) + "\n");
        sb.append(String.format("Subtotal: %57s\n", found.getFormattedSubtotal()));
        sb.append(String.format("Shipping Fee: %54s\n", found.getFormattedShippingFee()));
        sb.append(String.format("TOTAL AMOUNT PAID: %48s\n", found.getFormattedTotal()));
        sb.append("=".repeat(67) + "\n");

        JTextArea ta = new JTextArea(sb.toString());
        ta.setEditable(false);
        ta.setFont(UITheme.FONT_MONO);
        ta.setBackground(new Color(248, 250, 252));
        ta.setForeground(UITheme.TEXT_DARK);
        ta.setBorder(new EmptyBorder(12, 14, 12, 14));

        JScrollPane sp = new JScrollPane(ta);
        sp.setPreferredSize(new Dimension(700, 320));

        final Order order = found;
        JDialog dlg = new JDialog(this, "Order Details - " + order.getOrderId(), true);
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBorder(new EmptyBorder(14, 16, 14, 16));
        root.setBackground(UITheme.BG_MAIN);
        root.add(sp, BorderLayout.CENTER);

        JPanel track = UITheme.createCard("Order Tracking");
        track.setLayout(new BorderLayout(0, 8));

        JLabel statusLbl = new JLabel("Current status: " + order.getStatus());
        statusLbl.setFont(UITheme.FONT_BOLD);
        statusLbl.setForeground(UITheme.PRIMARY);
        OrderTrackingBar bar = new OrderTrackingBar(order.getStatusIndex());
        track.add(statusLbl, BorderLayout.NORTH);
        track.add(bar, BorderLayout.CENTER);

        if (productService.isAdmin()) {
            JPanel adminRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
            adminRow.setOpaque(false);
            JLabel setLbl = new JLabel("Update status (Admin):");
            setLbl.setFont(UITheme.FONT_BOLD);
            setLbl.setForeground(UITheme.TEXT_DARK);
            JComboBox<String> statusBox = new JComboBox<>(Order.STATUS_STEPS);
            statusBox.setFont(UITheme.FONT_REGULAR);
            statusBox.setSelectedIndex(order.getStatusIndex());
            JButton updateBtn = UITheme.createButton("Update", UITheme.SUCCESS, Color.WHITE, 100, 32);
            updateBtn.addActionListener(e -> {
                String chosen = (String) statusBox.getSelectedItem();
                if (productService.updateOrderStatus(order.getOrderId(), chosen)) {
                    bar.setCurrentIndex(order.getStatusIndex());
                    statusLbl.setText("Current status: " + order.getStatus());
                    refreshOrderHistory();
                } else {
                    JOptionPane.showMessageDialog(dlg, "Could not update the order status.",
                            "Update Failed", JOptionPane.ERROR_MESSAGE);
                }
            });
            adminRow.add(setLbl);
            adminRow.add(statusBox);
            adminRow.add(updateBtn);
            track.add(adminRow, BorderLayout.SOUTH);
        }
        root.add(track, BorderLayout.SOUTH);

        dlg.setContentPane(root);
        dlg.pack();
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(24, 28, 24, 28));
        panel.setBackground(UITheme.BG_MAIN);

        JPanel card = UITheme.createCard("User Account & Profile Settings");
        card.setLayout(new BorderLayout(18, 18));

        JPanel fields = new JPanel(new GridLayout(7, 2, 12, 14));
        fields.setOpaque(false);

        profileRoleLabel = new JLabel("Customer");
        profileRoleLabel.setFont(UITheme.FONT_BOLD);
        profileRoleLabel.setForeground(Color.WHITE);
        profileRoleLabel.setBackground(UITheme.PRIMARY);
        profileRoleLabel.setOpaque(true);
        profileRoleLabel.setBorder(new EmptyBorder(4, 12, 4, 12));

        profileUsernameField = UITheme.createTextField(15);
        profileUsernameField.setEditable(false);
        profileUsernameField.setBackground(new Color(241, 245, 249));

        profileFullNameField = UITheme.createTextField(15);
        profileEmailField = UITheme.createTextField(15);
        profilePhoneField = UITheme.createTextField(15);

        profileAddressArea = new JTextArea(2, 20);
        profileAddressArea.setFont(UITheme.FONT_REGULAR);
        profileAddressArea.setLineWrap(true);
        profileAddressArea.setWrapStyleWord(true);
        profileAddressArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_DARK, 1),
                new EmptyBorder(4, 8, 4, 8)
        ));

        profilePasswordField = new JPasswordField();
        profilePasswordField.setFont(UITheme.FONT_REGULAR);
        profilePasswordField.setPreferredSize(new Dimension(150, 32));

        fields.add(new JLabel("Account Role:"));
        JPanel roleWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        roleWrap.setOpaque(false);
        roleWrap.add(profileRoleLabel);
        fields.add(roleWrap);

        fields.add(new JLabel("Username (Read-Only):"));
        fields.add(profileUsernameField);

        fields.add(new JLabel("Full Name:"));
        fields.add(profileFullNameField);

        fields.add(new JLabel("Email Address:"));
        fields.add(profileEmailField);

        fields.add(new JLabel("Phone Number:"));
        fields.add(profilePhoneField);

        fields.add(new JLabel("Default Delivery Address:"));
        fields.add(new JScrollPane(profileAddressArea));

        fields.add(new JLabel("New Password (leave empty to keep current):"));
        fields.add(UITheme.createPasswordRow(profilePasswordField));

        card.add(fields, BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        actionPanel.setOpaque(false);

        JButton saveBtn = UITheme.createButton("Save Profile Changes", UITheme.SUCCESS, Color.WHITE, 200, 38);
        saveBtn.addActionListener(e -> handleSaveProfile());

        actionPanel.add(saveBtn);
        card.add(actionPanel, BorderLayout.SOUTH);

        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    public void refreshProfileView() {
        User u = productService.getCurrentUser();
        if (u == null) {
            profileRoleLabel.setText("Not signed in");
            profileUsernameField.setText("");
            profileFullNameField.setText("");
            profileEmailField.setText("");
            profilePhoneField.setText("");
            profileAddressArea.setText("");
            profilePasswordField.setText("");
            return;
        }

        profileRoleLabel.setText(u.getRoleName());
        profileUsernameField.setText(u.getUsername());
        profileFullNameField.setText(u.getFullName());
        profileEmailField.setText(u.getEmail());
        profilePhoneField.setText(u.getPhone());
        profileAddressArea.setText(u.getAddress());
        profilePasswordField.setText("");
    }

    private void handleSaveProfile() {
        if (!productService.isLoggedIn()) {
            JOptionPane.showMessageDialog(this, "Please log in first.", "Notice", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String fn = profileFullNameField.getText().trim();
        String em = profileEmailField.getText().trim();
        String ph = profilePhoneField.getText().trim();
        String addr = profileAddressArea.getText().trim();
        String pwd = new String(profilePasswordField.getPassword());

        String error = Validator.checkProfile(fn, em, ph, addr);
        if (error == null && !pwd.trim().isEmpty()) {
            error = Validator.checkPassword(pwd);
        }
        if (error != null) {
            JOptionPane.showMessageDialog(this, error, "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        productService.updateProfile(fn, em, addr, ph, pwd);
        updateUserUI();
        JOptionPane.showMessageDialog(this, "Profile updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}
