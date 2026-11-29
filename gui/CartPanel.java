package gui;

import model.CartItem;
import service.ProductService;
import service.ShoppingCart;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CartPanel extends JPanel {
    private final ShoppingCart shoppingCart;
    private final ProductService productService;
    private final MainFrame mainFrame;

    private JTable cartTable;
    private DefaultTableModel tableModel;
    private JLabel totalItemsLabel;
    private JLabel subtotalLabel;
    private JLabel grandTotalLabel;
    private JButton checkoutBtn;
    private JButton removeBtn;
    private JButton increaseBtn;
    private JButton decreaseBtn;

    public CartPanel(ProductService productService, ShoppingCart shoppingCart, MainFrame mainFrame) {
        this.productService = productService;
        this.shoppingCart = shoppingCart;
        this.mainFrame = mainFrame;

        setLayout(new BorderLayout(16, 16));
        setBorder(new EmptyBorder(18, 22, 18, 22));
        setBackground(UITheme.BG_MAIN);

        initComponents();
        refreshCartTable();
    }

    private void initComponents() {
        //Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("🛒 Your Shopping Cart");
        titleLabel.setFont(UITheme.FONT_TITLE);
        titleLabel.setForeground(UITheme.TEXT_DARK);
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JButton clearBtn = UITheme.createButton("Clear Cart", UITheme.DANGER, Color.WHITE);
        clearBtn.addActionListener(e -> handleClearCart());
        headerPanel.add(clearBtn, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        //Cart Items Table
        String[] columns = {"Product ID", "Item Name", "Category", "Unit Price", "Quantity", "Subtotal"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        cartTable = new JTable(tableModel);
        UITheme.styleTable(cartTable);

        cartTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        cartTable.getColumnModel().getColumn(1).setPreferredWidth(260);
        cartTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        cartTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        cartTable.getColumnModel().getColumn(4).setPreferredWidth(90);
        cartTable.getColumnModel().getColumn(5).setPreferredWidth(120);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        cartTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        cartTable.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        cartTable.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);

        // Subtotal renderer (bold green)
        DefaultTableCellRenderer priceRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSel, boolean hasFocus, int r, int c) {
                Component comp = super.getTableCellRendererComponent(tbl, val, isSel, hasFocus, r, c);
                setFont(UITheme.FONT_BOLD);
                if (!isSel) {
                    comp.setForeground(new Color(22, 101, 52));
                    comp.setBackground(r % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                }
                setHorizontalAlignment(SwingConstants.RIGHT);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return comp;
            }
        };
        cartTable.getColumnModel().getColumn(3).setCellRenderer(priceRenderer);
        cartTable.getColumnModel().getColumn(5).setCellRenderer(priceRenderer);

        JScrollPane scrollPane = UITheme.createScrollPane(cartTable);
        add(scrollPane, BorderLayout.CENTER);

        //Action Controls & Summary Card
        JPanel bottomPanel = new JPanel(new BorderLayout(20, 15));
        bottomPanel.setOpaque(false);

        // Left: Item modification buttons
        JPanel itemCtrlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        itemCtrlPanel.setOpaque(false);

        increaseBtn = UITheme.createButton("➕ Add 1", UITheme.BORDER_DARK, UITheme.TEXT_DARK);
        increaseBtn.addActionListener(e -> handleQuantityChange(1));

        decreaseBtn = UITheme.createButton("➖ Remove 1", UITheme.BORDER_DARK, UITheme.TEXT_DARK);
        decreaseBtn.addActionListener(e -> handleQuantityChange(-1));

        removeBtn = UITheme.createButton("🗑️ Delete Item", UITheme.DANGER, Color.WHITE);
        removeBtn.addActionListener(e -> handleRemoveItem());

        itemCtrlPanel.add(increaseBtn);
        itemCtrlPanel.add(decreaseBtn);
        itemCtrlPanel.add(removeBtn);
        bottomPanel.add(itemCtrlPanel, BorderLayout.WEST);

        // Right: Modern Summary Card
        JPanel summaryCard = UITheme.createCard("Order Summary");
        summaryCard.setLayout(new BoxLayout(summaryCard, BoxLayout.Y_AXIS));
        summaryCard.setPreferredSize(new Dimension(340, 175));

        totalItemsLabel = new JLabel("Items in Cart: 0");
        totalItemsLabel.setFont(UITheme.FONT_REGULAR);
        totalItemsLabel.setForeground(UITheme.TEXT_MUTED);

        subtotalLabel = new JLabel("Subtotal: $0.00");
        subtotalLabel.setFont(UITheme.FONT_REGULAR);
        subtotalLabel.setForeground(UITheme.TEXT_DARK);

        JLabel shippingLabel = new JLabel("Standard Shipping: FREE");
        shippingLabel.setFont(UITheme.FONT_BOLD);
        shippingLabel.setForeground(new Color(21, 128, 61)); // Green

        grandTotalLabel = new JLabel("Total to Pay: $0.00");
        grandTotalLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        grandTotalLabel.setForeground(new Color(22, 101, 52));

        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 5));
        navPanel.setOpaque(false);

        JButton continueShoppingBtn = UITheme.createButton("🛍️ Catalog", UITheme.BORDER_DARK, UITheme.TEXT_DARK);
        continueShoppingBtn.addActionListener(e -> mainFrame.showPanel("PRODUCTS"));

        checkoutBtn = UITheme.createButton("Checkout ➡️", UITheme.PRIMARY, Color.WHITE);
        checkoutBtn.addActionListener(e -> mainFrame.showPanel("CHECKOUT"));

        navPanel.add(continueShoppingBtn);
        navPanel.add(checkoutBtn);

        summaryCard.add(totalItemsLabel);
        summaryCard.add(Box.createVerticalStrut(4));
        summaryCard.add(subtotalLabel);
        summaryCard.add(Box.createVerticalStrut(4));
        summaryCard.add(shippingLabel);
        summaryCard.add(Box.createVerticalStrut(8));
        summaryCard.add(grandTotalLabel);
        summaryCard.add(Box.createVerticalStrut(8));
        summaryCard.add(navPanel);

        bottomPanel.add(summaryCard, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    public void refreshCartTable() {
        tableModel.setRowCount(0);
        List<CartItem> items = shoppingCart.getItems();

        for (CartItem item : items) {
            tableModel.addRow(new Object[]{
                    item.getProduct().getId(),
                    item.getProduct().getName(),
                    item.getProduct().getCategory(),
                    item.getProduct().getFormattedPrice(),
                    item.getQuantity(),
                    item.getFormattedTotal()
            });
        }

        int count = shoppingCart.getTotalItemCount();
        double total = shoppingCart.getTotalAmount();

        totalItemsLabel.setText("Items in Cart: " + count + " total units");
        subtotalLabel.setText(String.format("Subtotal: $%.2f", total));
        grandTotalLabel.setText(String.format("Total to Pay: $%.2f", total));

        boolean hasItems = !items.isEmpty();
        checkoutBtn.setEnabled(hasItems);
        removeBtn.setEnabled(hasItems);
        increaseBtn.setEnabled(hasItems);
        decreaseBtn.setEnabled(hasItems);
    }

    private CartItem getSelectedCartItem() {
        int selectedRow = cartTable.getSelectedRow();
        if (selectedRow < 0) return null;
        int productId = (int) tableModel.getValueAt(selectedRow, 0);
        for (CartItem item : shoppingCart.getItems()) {
            if (item.getProduct().getId() == productId) {
                return item;
            }
        }
        return null;
    }

    private void handleQuantityChange(int delta) {
        CartItem item = getSelectedCartItem();
        if (item == null) {
            JOptionPane.showMessageDialog(this, "Please select an item from the cart table.", "Notice", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int newQty = item.getQuantity() + delta;
        if (newQty <= 0) {
            handleRemoveItem();
            return;
        }

        boolean updated = shoppingCart.updateQuantity(item.getProduct().getId(), newQty);
        if (updated) {
            refreshCartTable();
            mainFrame.updateCartBadge();
        } else {
            JOptionPane.showMessageDialog(this, "Cannot increase quantity: exceeds available product stock.", "Stock Limit", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleRemoveItem() {
        CartItem item = getSelectedCartItem();
        if (item == null) {
            JOptionPane.showMessageDialog(this, "Please select an item to remove.", "Notice", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        shoppingCart.removeItem(item.getProduct().getId());
        refreshCartTable();
        mainFrame.updateCartBadge();
    }

    private void handleClearCart() {
        if (shoppingCart.isEmpty()) return;

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to remove all items from your cart?",
                "Clear Cart", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            shoppingCart.clear();
            refreshCartTable();
            mainFrame.updateCartBadge();
        }
    }
}
