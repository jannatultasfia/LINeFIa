package gui;

import model.Product;
import service.ProductService;
import service.ShoppingCart;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ProductPanel extends JPanel {
    private final ProductService productService;
    private final ShoppingCart shoppingCart;
    private final MainFrame mainFrame;

    private JPanel productGrid;
    private JScrollPane gridScroll;
    private JComboBox<String> categoryFilter;
    private JTextField searchField;
    private int selectedProductId = -1;
    private final java.util.Map<Integer, JPanel> cardById = new java.util.HashMap<>();

    private JPanel adminToolbar;
    private JButton addProductBtn;
    private JButton editProductBtn;
    private JButton deleteProductBtn;

    public ProductPanel(ProductService productService, ShoppingCart shoppingCart, MainFrame mainFrame) {
        this.productService = productService;
        this.shoppingCart = shoppingCart;
        this.mainFrame = mainFrame;

        setLayout(new BorderLayout(14, 14));
        setBorder(new EmptyBorder(16, 20, 16, 20));
        setBackground(UITheme.BG_MAIN);

        initComponents();
        refreshCategories();
        refreshProductTable();
        updateAdminControls();
    }

    private void initComponents() {
        JPanel topPanel = new JPanel(new BorderLayout(12, 12));
        topPanel.setOpaque(false);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        searchBar.setOpaque(false);

        JLabel searchLbl = new JLabel("Search:");
        searchLbl.setFont(UITheme.FONT_BOLD);
        searchLbl.setForeground(UITheme.TEXT_DARK);
        searchBar.add(searchLbl);

        searchField = UITheme.createTextField(14);
        searchBar.add(searchField);

        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                applyFilter();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                applyFilter();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                applyFilter();
            }
        });
        searchField.addActionListener(e -> applyFilter());

        JLabel catLbl = new JLabel("Category:");
        catLbl.setFont(UITheme.FONT_BOLD);
        catLbl.setForeground(UITheme.TEXT_DARK);
        searchBar.add(catLbl);

        categoryFilter = new JComboBox<>();
        categoryFilter.setFont(UITheme.FONT_REGULAR);
        categoryFilter.setPreferredSize(new Dimension(160, 32));
        searchBar.add(categoryFilter);
        categoryFilter.addActionListener(e -> applyFilter());

        JButton filterBtn = UITheme.createButton("Filter", UITheme.PRIMARY, Color.WHITE);
        filterBtn.addActionListener(e -> applyFilter());
        searchBar.add(filterBtn);

        JButton resetBtn = UITheme.createButton("Reset", UITheme.BORDER_DARK, UITheme.TEXT_DARK);
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            categoryFilter.setSelectedIndex(0);
            refreshProductTable();
        });
        searchBar.add(resetBtn);

        topPanel.add(searchBar, BorderLayout.WEST);

        adminToolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        adminToolbar.setOpaque(false);

        addProductBtn = UITheme.createButton("Add Product", UITheme.SUCCESS, Color.WHITE);
        addProductBtn.addActionListener(e -> showAddProductDialog());

        editProductBtn = UITheme.createButton("Edit Product", UITheme.WARNING, Color.WHITE);
        editProductBtn.addActionListener(e -> showEditProductDialog());

        deleteProductBtn = UITheme.createButton("Delete", UITheme.DANGER, Color.WHITE);
        deleteProductBtn.addActionListener(e -> deleteSelectedProduct());

        adminToolbar.add(addProductBtn);
        adminToolbar.add(editProductBtn);
        adminToolbar.add(deleteProductBtn);
        topPanel.add(adminToolbar, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        class WidthTrackingPanel extends JPanel implements Scrollable {
            WidthTrackingPanel() { super(new BorderLayout()); }
            public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
            public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 24; }
            public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return 120; }
            public boolean getScrollableTracksViewportWidth() { return true; }
            public boolean getScrollableTracksViewportHeight() { return false; }
        }
        productGrid = new JPanel(new GridLayout(0, 3, 14, 14));
        productGrid.setOpaque(false);
        JPanel gridWrap = new WidthTrackingPanel();
        gridWrap.setOpaque(false);
        gridWrap.setBorder(new EmptyBorder(2, 2, 2, 8));
        gridWrap.add(productGrid, BorderLayout.NORTH);

        gridScroll = new JScrollPane(gridWrap);
        gridScroll.setBorder(null);
        gridScroll.setOpaque(false);
        gridScroll.getViewport().setOpaque(false);
        gridScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        gridScroll.getVerticalScrollBar().setUnitIncrement(24);
        add(gridScroll, BorderLayout.CENTER);
    }

    private void renderProducts(List<Product> list) {
        productGrid.removeAll();
        cardById.clear();
        if (list.isEmpty()) {
            JLabel none = new JLabel("No products found.");
            none.setFont(UITheme.FONT_REGULAR);
            none.setForeground(UITheme.TEXT_MUTED);
            productGrid.setLayout(new FlowLayout(FlowLayout.LEFT));
            productGrid.add(none);
        } else {
            productGrid.setLayout(new GridLayout(0, 3, 14, 14));
            for (Product p : list) {
                JPanel card = createProductCard(p);
                cardById.put(p.getId(), card);
                productGrid.add(card);
            }

            for (int i = list.size(); i % 3 != 0; i++) {
                JPanel filler = new JPanel();
                filler.setOpaque(false);
                productGrid.add(filler);
            }
        }
        selectedProductId = -1;
        productGrid.revalidate();
        productGrid.repaint();
        SwingUtilities.invokeLater(() -> gridScroll.getVerticalScrollBar().setValue(0));
    }

    public JPanel createProductCard(Product p) {
        JPanel card = UITheme.createCard(null);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel badge = new JLabel(p.isOnSale() ? " " + p.getDiscountPercent() + "% OFF " : " ");
        badge.setFont(UITheme.FONT_BOLD);
        badge.setForeground(Color.WHITE);
        badge.setBackground(new Color(220, 38, 38));
        badge.setOpaque(p.isOnSale());
        badge.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel name = new JLabel("<html><div style='width:180px;height:38px'>" + escape(p.getName()) + "</div></html>");
        name.setFont(UITheme.FONT_HEADER);
        name.setForeground(UITheme.TEXT_DARK);
        name.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel category = new JLabel(p.getCategory() + "  |  ID " + p.getId());
        category.setFont(UITheme.FONT_SMALL);
        category.setForeground(UITheme.TEXT_MUTED);
        category.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel oldPrice = new JLabel(p.isOnSale() ? "<html><strike>" + p.getFormattedOriginalPrice() + "</strike></html>" : " ");
        oldPrice.setFont(UITheme.FONT_REGULAR);
        oldPrice.setForeground(UITheme.TEXT_MUTED);
        oldPrice.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel price = new JLabel(p.getFormattedPrice());
        price.setFont(new Font("Segoe UI", Font.BOLD, 16));
        price.setForeground(new Color(22, 101, 52));
        price.setAlignmentX(Component.LEFT_ALIGNMENT);

        boolean inStock = p.getStockQuantity() > 0;
        JLabel stock = new JLabel(inStock ? p.getStockQuantity() + " In Stock" : "Out of Stock");
        stock.setFont(UITheme.FONT_BOLD);
        stock.setForeground(inStock ? new Color(21, 128, 61) : UITheme.DANGER);
        stock.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton details = UITheme.createButton("View Details", UITheme.NAV_BAR, Color.WHITE, 100, 34);
        details.addActionListener(e -> showProductDetailsWindow(p));

        JButton cartBtn = UITheme.createButton("Cart", UITheme.PRIMARY, Color.WHITE, 80, 34);
        cartBtn.setEnabled(inStock);
        cartBtn.setToolTipText("Add 1 to your cart");
        cartBtn.addActionListener(e -> handleAddToCart(p, false));

        JButton buyBtn = UITheme.createButton("Buy", UITheme.SUCCESS, Color.WHITE, 80, 34);
        buyBtn.setEnabled(inStock);
        buyBtn.setToolTipText("Buy now: checkout only this product");
        buyBtn.addActionListener(e -> handleAddToCart(p, true));

        JPanel actions = new JPanel(new BorderLayout(10, 0));
        actions.setOpaque(false);
        actions.setAlignmentX(Component.LEFT_ALIGNMENT);
        actions.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        actions.add(cartBtn, BorderLayout.WEST);
        actions.add(details, BorderLayout.CENTER);
        actions.add(buyBtn, BorderLayout.EAST);

        card.add(badge);
        card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(name);
        card.add(category);
        card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(oldPrice);
        card.add(price);
        card.add(stock);
        card.add(Box.createRigidArea(new Dimension(0, 12)));
        card.add(actions);

        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                selectProduct(p.getId());
            }
        });
        return card;
    }

    private void selectProduct(int id) {
        JPanel old = cardById.get(selectedProductId);
        if (old != null) setCardSelected(old, false);
        selectedProductId = id;
        JPanel now = cardById.get(id);
        if (now != null) setCardSelected(now, true);
    }

    private void setCardSelected(JPanel card, boolean selected) {
        if (selected) {
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UITheme.PRIMARY, 2),
                    new EmptyBorder(15, 17, 15, 17)));
        } else {
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UITheme.BORDER, 1),
                    new EmptyBorder(16, 18, 16, 18)));
        }
    }

    private static String escape(String t) {
        return t == null ? "" : t.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    public void refreshCategories() {
        categoryFilter.removeAllItems();
        List<String> categories = productService.getCategories();
        for (String cat : categories) {
            categoryFilter.addItem(cat);
        }
    }

    public void showAll() {
        searchField.setText("");
        if (categoryFilter.getItemCount() > 0) {
            categoryFilter.setSelectedIndex(0);
        }
        refreshProductTable();
    }

    public void filterByCategory(String category) {
        searchField.setText("");
        categoryFilter.setSelectedItem(category);
        applyFilter();
    }

    public void refreshProductTable() {
        renderProducts(productService.getAllProducts());
    }

    private void applyFilter() {
        String query = searchField.getText();
        String cat = (String) categoryFilter.getSelectedItem();
        renderProducts(productService.searchProducts(query, cat));
    }

    private void showProductDetailsWindow(Product product) {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, product.getName(), Dialog.ModalityType.MODELESS);

        JPanel root = new JPanel(new BorderLayout());
        root.setBorder(new EmptyBorder(18, 20, 18, 20));
        root.setBackground(UITheme.BG_MAIN);

        JPanel card = UITheme.createCard(null);
        card.setLayout(new BorderLayout(0, 14));

        JLabel name = new JLabel(product.getName());
        name.setFont(UITheme.FONT_TITLE);
        name.setForeground(UITheme.TEXT_DARK);
        card.add(name, BorderLayout.NORTH);

        JPanel specs = new JPanel(new GridBagLayout());
        specs.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.anchor = GridBagConstraints.NORTHWEST;
        gc.insets = new Insets(5, 0, 5, 8);
        int rowIndex = 0;
        for (String[] spec : parseSpecs(product.getDescription())) {
            gc.gridy = rowIndex++;
            if (spec[0].isEmpty()) {
                gc.gridx = 0;
                gc.gridwidth = 3;
                gc.weightx = 1;
                specs.add(createSpecValue(spec[1], 380), gc);
                gc.gridwidth = 1;
                continue;
            }
            JLabel key = new JLabel(spec[0]);
            key.setFont(UITheme.FONT_BOLD);
            key.setForeground(UITheme.TEXT_MUTED);
            JLabel colon = new JLabel(":");
            colon.setFont(UITheme.FONT_BOLD);
            colon.setForeground(UITheme.TEXT_MUTED);

            gc.gridx = 0;
            gc.weightx = 0;
            specs.add(key, gc);
            gc.gridx = 1;
            specs.add(colon, gc);
            gc.gridx = 2;
            gc.weightx = 1;
            specs.add(createSpecValue(spec[1], 280), gc);
        }
        card.add(specs, BorderLayout.CENTER);
        root.add(card, BorderLayout.CENTER);

        dialog.setContentPane(root);
        dialog.pack();
        dialog.setSize(Math.max(460, dialog.getWidth()), dialog.getHeight());
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private JLabel createSpecValue(String text, int widthPx) {
        String safe = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        JLabel value = new JLabel("<html><div style='width:" + widthPx + "px'>" + safe + "</div></html>");
        value.setFont(UITheme.FONT_BOLD);
        value.setForeground(UITheme.TEXT_DARK);
        return value;
    }

    private List<String[]> parseSpecs(String description) {
        List<String[]> specs = new java.util.ArrayList<>();
        if (description == null) return specs;
        for (String part : description.split("[;\\n]+")) {
            String seg = part.trim();
            if (seg.isEmpty()) continue;
            int idx = seg.indexOf(':');
            if (idx > 0 && idx < seg.length() - 1) {
                specs.add(new String[]{seg.substring(0, idx).trim(), seg.substring(idx + 1).trim()});
            } else {
                specs.add(new String[]{"", seg});
            }
        }
        return specs;
    }

    private Product getSelectedProduct() {
        if (selectedProductId < 0) return null;
        return productService.getProductById(selectedProductId);
    }

    private void handleAddToCart(Product p, boolean buyNow) {
        if (!productService.isLoggedIn()) {
            JOptionPane.showMessageDialog(this,
                    "Please sign in to your account to add products to the cart.",
                    "Login Required", JOptionPane.INFORMATION_MESSAGE);
            mainFrame.promptLogin();
            return;
        }
        if (buyNow) {
            mainFrame.buyNow(p);
            return;
        }

        boolean success = shoppingCart.addItem(p, 1);
        if (!success) {
            JOptionPane.showMessageDialog(this,
                    "Cannot add item: requested quantity exceeds current available stock.",
                    "Stock Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        mainFrame.updateCartBadge();
        JOptionPane.showMessageDialog(this,
                "Added 1 x " + p.getName() + " to your cart!",
                "Cart Updated", JOptionPane.INFORMATION_MESSAGE);
    }

    public void updateAdminControls() {
        boolean isAdmin = productService.isAdmin();
        adminToolbar.setVisible(isAdmin);
    }

    private JComboBox<String> createCategoryCombo(String selected) {
        JComboBox<String> combo = new JComboBox<>();
        for (String c : productService.getCategories()) {
            if (!c.equalsIgnoreCase("All Categories")) {
                combo.addItem(c);
            }
        }
        combo.setEditable(true);
        combo.setFont(UITheme.FONT_REGULAR);
        combo.setSelectedItem(selected == null ? "" : selected);
        combo.setToolTipText("Choose an existing category or type a new one");
        return combo;
    }

    private String getCategoryText(JComboBox<String> combo) {
        Object item = combo.getEditor().getItem();
        return item == null ? "" : item.toString().trim();
    }

    private void showAddProductDialog() {
        JTextField nameFld = UITheme.createTextField(15);
        JComboBox<String> catFld = createCategoryCombo("");
        JTextField priceFld = UITheme.createTextField(15);
        JTextField stockFld = UITheme.createTextField(15);
        JTextField discFld = UITheme.createTextField(15);
        discFld.setText("0");
        JTextArea descFld = new JTextArea(3, 18);
        descFld.setFont(UITheme.FONT_REGULAR);
        descFld.setToolTipText("Write details as Key: Value separated by semicolons, e.g. Storage: 512GB; Processor: Snapdragon");
        descFld.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_DARK));

        JPanel panel = new JPanel(new GridLayout(6, 2, 8, 10));
        panel.add(new JLabel("Product Name:"));
        panel.add(nameFld);
        panel.add(new JLabel("Category:"));
        panel.add(catFld);
        panel.add(new JLabel("Price (BDT):"));
        panel.add(priceFld);
        panel.add(new JLabel("Stock Quantity:"));
        panel.add(stockFld);
        panel.add(new JLabel("Discount (%):"));
        panel.add(discFld);
        panel.add(new JLabel("Description:"));
        panel.add(new JScrollPane(descFld));

        int result = JOptionPane.showConfirmDialog(this, panel, "Add New Product (Admin)",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                String name = nameFld.getText().trim();
                String category = getCategoryText(catFld);
                double price = Double.parseDouble(priceFld.getText().trim());
                int stock = Integer.parseInt(stockFld.getText().trim());
                String desc = descFld.getText().trim();
                int discount = Integer.parseInt(discFld.getText().trim());

                if (discount < 0 || discount > 90) {
                    JOptionPane.showMessageDialog(this, "Discount must be between 0 and 90 percent.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if (name.isEmpty() || category.isEmpty() || price < 0 || stock < 0) {
                    JOptionPane.showMessageDialog(this, "Please enter valid product details.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Product newProd = new Product(0, name, category, price, stock, desc);
                newProd.setDiscountPercent(discount);
                productService.addProduct(newProd);
                refreshCategories();
                refreshProductTable();
                JOptionPane.showMessageDialog(this, "Product added successfully!");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Price and Stock must be valid numbers.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showEditProductDialog() {
        Product p = getSelectedProduct();
        if (p == null) {
            JOptionPane.showMessageDialog(this, "Please click a product box to select it, then press Edit.", "Notice", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JTextField nameFld = UITheme.createTextField(15);
        nameFld.setText(p.getName());
        JComboBox<String> catFld = createCategoryCombo(p.getCategory());
        JTextField priceFld = UITheme.createTextField(15);
        priceFld.setText(java.math.BigDecimal.valueOf(p.getPrice()).setScale(2, java.math.RoundingMode.HALF_UP).toPlainString());
        JTextField stockFld = UITheme.createTextField(15);
        stockFld.setText(String.valueOf(p.getStockQuantity()));
        JTextField discFld = UITheme.createTextField(15);
        discFld.setText(String.valueOf(p.getDiscountPercent()));
        JTextArea descFld = new JTextArea(p.getDescription(), 3, 18);
        descFld.setFont(UITheme.FONT_REGULAR);
        descFld.setToolTipText("Write details as Key: Value separated by semicolons, e.g. Storage: 512GB; Processor: Snapdragon");
        descFld.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_DARK));

        JPanel panel = new JPanel(new GridLayout(6, 2, 8, 10));
        panel.add(new JLabel("Product Name:"));
        panel.add(nameFld);
        panel.add(new JLabel("Category:"));
        panel.add(catFld);
        panel.add(new JLabel("Price (BDT):"));
        panel.add(priceFld);
        panel.add(new JLabel("Stock Quantity:"));
        panel.add(stockFld);
        panel.add(new JLabel("Discount (%):"));
        panel.add(discFld);
        panel.add(new JLabel("Description:"));
        panel.add(new JScrollPane(descFld));

        int result = JOptionPane.showConfirmDialog(this, panel, "Edit Product #" + p.getId(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                int discount = Integer.parseInt(discFld.getText().trim());
                if (discount < 0 || discount > 90) {
                    JOptionPane.showMessageDialog(this, "Discount must be between 0 and 90 percent.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                p.setDiscountPercent(discount);
                p.setName(nameFld.getText().trim());
                p.setCategory(getCategoryText(catFld));
                p.setPrice(Double.parseDouble(priceFld.getText().trim()));
                p.setStockQuantity(Integer.parseInt(stockFld.getText().trim()));
                p.setDescription(descFld.getText().trim());

                productService.updateProduct(p);
                refreshCategories();
                refreshProductTable();
                JOptionPane.showMessageDialog(this, "Product updated successfully!");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Price and Stock must be valid numbers.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteSelectedProduct() {
        Product p = getSelectedProduct();
        if (p == null) {
            JOptionPane.showMessageDialog(this, "Please click a product box to select it, then press Delete.", "Notice", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete '" + p.getName() + "' (ID: " + p.getId() + ")?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            productService.deleteProduct(p.getId());
            refreshCategories();
            refreshProductTable();
            JOptionPane.showMessageDialog(this, "Product deleted.");
        }
    }
}
