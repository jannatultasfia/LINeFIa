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

    private JTable productTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> categoryFilter;
    private JTextField searchField;

    // Detail panel components
    private JLabel detailNameLabel;
    private JLabel detailCategoryLabel;
    private JLabel detailPriceLabel;
    private JLabel detailStockLabel;
    private JTextArea detailDescArea;
    private JSpinner quantitySpinner;
    private JButton addToCartBtn;

    // Admin buttons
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
        //Filter & Search Bar
        JPanel topPanel = new JPanel(new BorderLayout(12, 12));
        topPanel.setOpaque(false);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        searchBar.setOpaque(false);

        JLabel searchLbl = new JLabel("🔍 Search:");
        searchLbl.setFont(UITheme.FONT_BOLD);
        searchLbl.setForeground(UITheme.TEXT_DARK);
        searchBar.add(searchLbl);

        searchField = UITheme.createTextField(14);
        searchBar.add(searchField);

        JLabel catLbl = new JLabel("Category:");
        catLbl.setFont(UITheme.FONT_BOLD);
        catLbl.setForeground(UITheme.TEXT_DARK);
        searchBar.add(catLbl);

        categoryFilter = new JComboBox<>();
        categoryFilter.setFont(UITheme.FONT_REGULAR);
        categoryFilter.setPreferredSize(new Dimension(160, 32));
        searchBar.add(categoryFilter);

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

        // Admin Toolbar on the right
        adminToolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        adminToolbar.setOpaque(false);

        addProductBtn = UITheme.createButton("➕ Add Product", UITheme.SUCCESS, Color.WHITE);
        addProductBtn.addActionListener(e -> showAddProductDialog());

        editProductBtn = UITheme.createButton("✏️ Edit Product", UITheme.WARNING, Color.WHITE);
        editProductBtn.addActionListener(e -> showEditProductDialog());

        deleteProductBtn = UITheme.createButton("🗑️ Delete", UITheme.DANGER, Color.WHITE);
        deleteProductBtn.addActionListener(e -> deleteSelectedProduct());

        adminToolbar.add(addProductBtn);
        adminToolbar.add(editProductBtn);
        adminToolbar.add(deleteProductBtn);
        topPanel.add(adminToolbar, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        //Product Table
        String[] columnNames = {"ID", "Product Name", "Category", "Price", "Stock Status", "Description"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        productTable = new JTable(tableModel);
        UITheme.styleTable(productTable);

        // Column widths
        productTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        productTable.getColumnModel().getColumn(1).setPreferredWidth(210);
        productTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        productTable.getColumnModel().getColumn(3).setPreferredWidth(90);
        productTable.getColumnModel().getColumn(4).setPreferredWidth(130);
        productTable.getColumnModel().getColumn(5).setPreferredWidth(300);

        // Specific Renderers
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        productTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        productTable.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);

        // Price formatting renderer (bold green)
        DefaultTableCellRenderer priceRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSel, boolean hasFocus, int r, int c) {
                Component comp = super.getTableCellRendererComponent(tbl, val, isSel, hasFocus, r, c);
                setFont(UITheme.FONT_BOLD);
                if (!isSel) {
                    comp.setForeground(new Color(22, 101, 52)); // Dark Emerald
                    comp.setBackground(r % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                }
                setHorizontalAlignment(SwingConstants.RIGHT);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return comp;
            }
        };
        productTable.getColumnModel().getColumn(3).setCellRenderer(priceRenderer);

        // Stock status renderer
        DefaultTableCellRenderer stockRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSel, boolean hasFocus, int r, int c) {
                Component comp = super.getTableCellRendererComponent(tbl, val, isSel, hasFocus, r, c);
                setFont(UITheme.FONT_BOLD);
                setHorizontalAlignment(SwingConstants.CENTER);
                String text = val != null ? val.toString() : "";
                if (!isSel) {
                    comp.setBackground(r % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                    if (text.contains("In Stock")) {
                        comp.setForeground(new Color(21, 128, 61)); // Green
                    } else {
                        comp.setForeground(UITheme.DANGER); // Red
                    }
                }
                return comp;
            }
        };
        productTable.getColumnModel().getColumn(4).setCellRenderer(stockRenderer);

        productTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateDetailPanel();
            }
        });

        JScrollPane scrollPane = UITheme.createScrollPane(productTable);
        add(scrollPane, BorderLayout.CENTER);

        //Detail & Purchase Card
        JPanel detailCard = UITheme.createCard("Product Details & Add to Cart");
        detailCard.setLayout(new BorderLayout(15, 12));

        JPanel infoGrid = new JPanel(new GridLayout(2, 2, 15, 8));
        infoGrid.setOpaque(false);

        detailNameLabel = new JLabel("👈 Select a product from the catalog above");
        detailNameLabel.setFont(UITheme.FONT_HEADER);
        detailNameLabel.setForeground(UITheme.TEXT_DARK);

        detailPriceLabel = new JLabel("Price: -");
        detailPriceLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        detailPriceLabel.setForeground(new Color(22, 101, 52));

        detailCategoryLabel = new JLabel("Category: -");
        detailCategoryLabel.setFont(UITheme.FONT_REGULAR);
        detailCategoryLabel.setForeground(UITheme.TEXT_MUTED);

        detailStockLabel = new JLabel("Stock: -");
        detailStockLabel.setFont(UITheme.FONT_BOLD);

        infoGrid.add(detailNameLabel);
        infoGrid.add(detailPriceLabel);
        infoGrid.add(detailCategoryLabel);
        infoGrid.add(detailStockLabel);
        detailCard.add(infoGrid, BorderLayout.NORTH);

        detailDescArea = new JTextArea(2, 30);
        detailDescArea.setFont(UITheme.FONT_REGULAR);
        detailDescArea.setLineWrap(true);
        detailDescArea.setWrapStyleWord(true);
        detailDescArea.setEditable(false);
        detailDescArea.setBackground(new Color(248, 250, 252));
        detailDescArea.setForeground(UITheme.TEXT_DARK);
        detailDescArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER, 1),
                new EmptyBorder(8, 10, 8, 10)
        ));
        detailCard.add(detailDescArea, BorderLayout.CENTER);

        // Action panel with quantity and add to cart
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 5));
        actionPanel.setOpaque(false);

        JLabel qtyLbl = new JLabel("Quantity:");
        qtyLbl.setFont(UITheme.FONT_BOLD);
        qtyLbl.setForeground(UITheme.TEXT_DARK);
        actionPanel.add(qtyLbl);

        quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
        quantitySpinner.setFont(UITheme.FONT_REGULAR);
        quantitySpinner.setPreferredSize(new Dimension(70, 32));
        actionPanel.add(quantitySpinner);

        addToCartBtn = UITheme.createButton("🛒 Add to Cart", UITheme.PRIMARY, Color.WHITE, 160, 36);
        addToCartBtn.setEnabled(false);
        addToCartBtn.addActionListener(e -> handleAddToCart());
        actionPanel.add(addToCartBtn);

        detailCard.add(actionPanel, BorderLayout.SOUTH);
        add(detailCard, BorderLayout.SOUTH);
    }

    public void refreshCategories() {
        categoryFilter.removeAllItems();
        List<String> categories = productService.getCategories();
        for (String cat : categories) {
            categoryFilter.addItem(cat);
        }
    }

    public void refreshProductTable() {
        tableModel.setRowCount(0);
        List<Product> list = productService.getAllProducts();
        for (Product p : list) {
            tableModel.addRow(new Object[]{
                    p.getId(),
                    p.getName(),
                    p.getCategory(),
                    p.getFormattedPrice(),
                    p.getStockQuantity() > 0 ? "● " + p.getStockQuantity() + " In Stock" : "● Out of Stock",
                    p.getDescription()
            });
        }
        clearDetailSelection();
    }

    private void applyFilter() {
        String query = searchField.getText();
        String cat = (String) categoryFilter.getSelectedItem();
        List<Product> filtered = productService.searchProducts(query, cat);

        tableModel.setRowCount(0);
        for (Product p : filtered) {
            tableModel.addRow(new Object[]{
                    p.getId(),
                    p.getName(),
                    p.getCategory(),
                    p.getFormattedPrice(),
                    p.getStockQuantity() > 0 ? "● " + p.getStockQuantity() + " In Stock" : "● Out of Stock",
                    p.getDescription()
            });
        }
        clearDetailSelection();
    }

    private Product getSelectedProduct() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow < 0) return null;
        int productId = (int) tableModel.getValueAt(selectedRow, 0);
        return productService.getProductById(productId);
    }

    private void updateDetailPanel() {
        Product p = getSelectedProduct();
        if (p == null) {
            clearDetailSelection();
            return;
        }

        detailNameLabel.setText(p.getName());
        detailCategoryLabel.setText("Category: " + p.getCategory());
        detailPriceLabel.setText("Unit Price: " + p.getFormattedPrice());

        if (p.getStockQuantity() > 0) {
            detailStockLabel.setText("Availability: " + p.getStockQuantity() + " units available");
            detailStockLabel.setForeground(new Color(22, 101, 52));
            quantitySpinner.setEnabled(true);
            ((SpinnerNumberModel) quantitySpinner.getModel()).setMaximum(p.getStockQuantity());
            ((SpinnerNumberModel) quantitySpinner.getModel()).setValue(1);
            addToCartBtn.setEnabled(true);
        } else {
            detailStockLabel.setText("Availability: Currently Out of Stock");
            detailStockLabel.setForeground(UITheme.DANGER);
            quantitySpinner.setEnabled(false);
            addToCartBtn.setEnabled(false);
        }

        detailDescArea.setText(p.getDescription());
    }

    private void clearDetailSelection() {
        detailNameLabel.setText("👈 Select a product from the catalog above");
        detailCategoryLabel.setText("Category: -");
        detailPriceLabel.setText("Price: -");
        detailStockLabel.setText("Stock: -");
        detailDescArea.setText("");
        quantitySpinner.setEnabled(false);
        addToCartBtn.setEnabled(false);
    }

    private void handleAddToCart() {
        Product p = getSelectedProduct();
        if (p == null) return;

        int qty = (Integer) quantitySpinner.getValue();
        if (qty <= 0) {
            JOptionPane.showMessageDialog(this, "Please select at least 1 item.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean success = shoppingCart.addItem(p, qty);
        if (success) {
            mainFrame.updateCartBadge();
            JOptionPane.showMessageDialog(this,
                    "Added " + qty + " x " + p.getName() + " to your cart!",
                    "Cart Updated", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Cannot add item: requested quantity exceeds current available stock.",
                    "Stock Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void updateAdminControls() {
        boolean isAdmin = productService.isAdmin();
        adminToolbar.setVisible(isAdmin);
    }

    //ADMIN ACTIONS
    private void showAddProductDialog() {
        JTextField nameFld = UITheme.createTextField(15);
        JTextField catFld = UITheme.createTextField(15);
        JTextField priceFld = UITheme.createTextField(15);
        JTextField stockFld = UITheme.createTextField(15);
        JTextArea descFld = new JTextArea(3, 18);
        descFld.setFont(UITheme.FONT_REGULAR);
        descFld.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_DARK));

        JPanel panel = new JPanel(new GridLayout(5, 2, 8, 10));
        panel.add(new JLabel("Product Name:"));
        panel.add(nameFld);
        panel.add(new JLabel("Category:"));
        panel.add(catFld);
        panel.add(new JLabel("Price ($):"));
        panel.add(priceFld);
        panel.add(new JLabel("Stock Quantity:"));
        panel.add(stockFld);
        panel.add(new JLabel("Description:"));
        panel.add(new JScrollPane(descFld));

        int result = JOptionPane.showConfirmDialog(this, panel, "Add New Product (Admin)",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                String name = nameFld.getText().trim();
                String category = catFld.getText().trim();
                double price = Double.parseDouble(priceFld.getText().trim());
                int stock = Integer.parseInt(stockFld.getText().trim());
                String desc = descFld.getText().trim();

                if (name.isEmpty() || category.isEmpty() || price < 0 || stock < 0) {
                    JOptionPane.showMessageDialog(this, "Please enter valid product details.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Product newProd = new Product(0, name, category, price, stock, desc);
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
            JOptionPane.showMessageDialog(this, "Please select a product from the table to edit.", "Notice", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JTextField nameFld = UITheme.createTextField(15);
        nameFld.setText(p.getName());
        JTextField catFld = UITheme.createTextField(15);
        catFld.setText(p.getCategory());
        JTextField priceFld = UITheme.createTextField(15);
        priceFld.setText(String.valueOf(p.getPrice()));
        JTextField stockFld = UITheme.createTextField(15);
        stockFld.setText(String.valueOf(p.getStockQuantity()));
        JTextArea descFld = new JTextArea(p.getDescription(), 3, 18);
        descFld.setFont(UITheme.FONT_REGULAR);
        descFld.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_DARK));

        JPanel panel = new JPanel(new GridLayout(5, 2, 8, 10));
        panel.add(new JLabel("Product Name:"));
        panel.add(nameFld);
        panel.add(new JLabel("Category:"));
        panel.add(catFld);
        panel.add(new JLabel("Price ($):"));
        panel.add(priceFld);
        panel.add(new JLabel("Stock Quantity:"));
        panel.add(stockFld);
        panel.add(new JLabel("Description:"));
        panel.add(new JScrollPane(descFld));

        int result = JOptionPane.showConfirmDialog(this, panel, "Edit Product #" + p.getId(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                p.setName(nameFld.getText().trim());
                p.setCategory(catFld.getText().trim());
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
            JOptionPane.showMessageDialog(this, "Please select a product from the table to delete.", "Notice", JOptionPane.INFORMATION_MESSAGE);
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
