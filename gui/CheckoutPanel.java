package gui;

import model.CartItem;
import model.Money;
import model.Order;
import model.Shipping;
import model.User;
import payment.CardPayment;
import payment.BkashPayment;
import payment.CashOnDelivery;
import payment.NagadPayment;
import payment.PaymentMethod;
import service.ProductService;
import service.ShoppingCart;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class CheckoutPanel extends JPanel {
    private final ProductService productService;
    private final ShoppingCart mainCart;
    private ShoppingCart shoppingCart;
    private boolean buyNowMode = false;
    private JButton backBtn;
    private final MainFrame mainFrame;

    private JTable summaryTable;
    private DefaultTableModel summaryModel;
    private JLabel totalAmountLabel;
    private JLabel subtotalLabel;
    private JLabel shippingFeeLabel;

    private JTextField recipientNameField;
    private JTextField recipientPhoneField;
    private JTextArea shippingAddressArea;

    private JRadioButton cardRadio;
    private JRadioButton codRadio;
    private JRadioButton bkashRadio;
    private JRadioButton nagadRadio;
    private JPanel cardDetailsPanel;
    private JPanel codDetailsPanel;
    private JPanel bkashDetailsPanel;
    private JPanel nagadDetailsPanel;
    private JTextField bkashNumberField;
    private JTextField bkashTrxField;
    private JTextField nagadNumberField;
    private JTextField nagadTrxField;
    private JLabel bkashAmountLabel;
    private JLabel nagadAmountLabel;
    private JTextField cardNumberField;
    private JTextField cardHolderField;
    private JTextField cardExpiryField;
    private JTextField cardCvvField;

    public CheckoutPanel(ProductService productService, ShoppingCart shoppingCart, MainFrame mainFrame) {
        this.productService = productService;
        this.mainCart = shoppingCart;
        this.shoppingCart = shoppingCart;
        this.mainFrame = mainFrame;

        setLayout(new BorderLayout(16, 16));
        setBorder(new EmptyBorder(18, 22, 18, 22));
        setBackground(UITheme.BG_MAIN);

        initComponents();
    }

    private void initComponents() {
        JLabel headerLabel = new JLabel("Secure Checkout & Payment");
        headerLabel.setFont(UITheme.FONT_TITLE);
        headerLabel.setForeground(UITheme.TEXT_DARK);
        add(headerLabel, BorderLayout.NORTH);

        JPanel contentGrid = new JPanel(new GridLayout(1, 2, 20, 0));
        contentGrid.setOpaque(false);

        JPanel leftPanel = new JPanel(new BorderLayout(14, 14));
        leftPanel.setOpaque(false);

        JPanel summaryCard = UITheme.createCard("1. Review Order Items");
        summaryCard.setLayout(new BorderLayout(8, 8));

        String[] cols = {"Item", "Qty", "Price", "Subtotal"};
        summaryModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        summaryTable = new JTable(summaryModel);
        UITheme.styleTable(summaryTable);
        summaryTable.setRowHeight(28);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        summaryTable.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);

        DefaultTableCellRenderer priceRenderer = new DefaultTableCellRenderer();
        priceRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        priceRenderer.setFont(UITheme.FONT_BOLD);
        priceRenderer.setForeground(new Color(22, 101, 52));
        summaryTable.getColumnModel().getColumn(3).setCellRenderer(priceRenderer);

        summaryTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        summaryTable.getColumnModel().getColumn(0).setPreferredWidth(190);
        summaryTable.getColumnModel().getColumn(1).setPreferredWidth(40);
        summaryTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        summaryTable.getColumnModel().getColumn(3).setPreferredWidth(110);
        DefaultTableCellRenderer nameRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                setHorizontalAlignment(SwingConstants.LEFT);
                setToolTipText(v == null ? null : v.toString());
                setBorder(new EmptyBorder(0, 10, 0, 6));
                if (!sel) {
                    setBackground(r % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                    setForeground(UITheme.TEXT_DARK);
                }
                return this;
            }
        };
        summaryTable.getColumnModel().getColumn(0).setCellRenderer(nameRenderer);

        JScrollPane summaryScroll = UITheme.createScrollPane(summaryTable);
        summaryScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        // fixed frame
        Dimension itemsFrame = new Dimension(380, 38 + 4 * 28 + 2);
        summaryScroll.setPreferredSize(itemsFrame);
        summaryScroll.setMinimumSize(itemsFrame);
        summaryCard.add(summaryScroll, BorderLayout.CENTER);

        totalAmountLabel = new JLabel("Total to Pay: " + Money.format(0), SwingConstants.RIGHT);
        totalAmountLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        totalAmountLabel.setForeground(new Color(22, 101, 52));

        subtotalLabel = new JLabel("", SwingConstants.RIGHT);
        subtotalLabel.setFont(UITheme.FONT_REGULAR);
        subtotalLabel.setForeground(UITheme.TEXT_DARK);
        shippingFeeLabel = new JLabel("", SwingConstants.RIGHT);
        shippingFeeLabel.setFont(UITheme.FONT_REGULAR);
        shippingFeeLabel.setForeground(new Color(30, 64, 175));
        JPanel totalsPanel = new JPanel(new GridLayout(3, 1, 0, 2));
        totalsPanel.setOpaque(false);
        totalsPanel.add(subtotalLabel);
        totalsPanel.add(shippingFeeLabel);
        totalsPanel.add(totalAmountLabel);
        summaryCard.add(totalsPanel, BorderLayout.SOUTH);
        leftPanel.add(summaryCard, BorderLayout.NORTH);

        JPanel shippingCard = UITheme.createCard("2. Delivery Address");
        shippingCard.setLayout(new BorderLayout(0, 12));
        JPanel fieldsPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        fieldsPanel.setOpaque(false);

        JLabel nameLbl = new JLabel("Recipient Name:");
        nameLbl.setFont(UITheme.FONT_BOLD);
        nameLbl.setForeground(UITheme.TEXT_DARK);
        fieldsPanel.add(nameLbl);
        recipientNameField = UITheme.createTextField(15);
        fieldsPanel.add(recipientNameField);

        JLabel phoneLbl = new JLabel("Contact Phone:");
        phoneLbl.setFont(UITheme.FONT_BOLD);
        phoneLbl.setForeground(UITheme.TEXT_DARK);
        fieldsPanel.add(phoneLbl);
        recipientPhoneField = UITheme.createTextField(15);
        fieldsPanel.add(recipientPhoneField);

        JLabel addrLbl = new JLabel("Street Address:");
        addrLbl.setFont(UITheme.FONT_BOLD);
        addrLbl.setForeground(UITheme.TEXT_DARK);
        fieldsPanel.add(addrLbl);
        shippingAddressArea = new JTextArea(2, 15);
        shippingAddressArea.setFont(UITheme.FONT_REGULAR);
        shippingAddressArea.setLineWrap(true);
        shippingAddressArea.setWrapStyleWord(true);
        shippingAddressArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_DARK, 1),
                new EmptyBorder(4, 8, 4, 8)
        ));
        fieldsPanel.add(new JScrollPane(shippingAddressArea));

        shippingCard.add(fieldsPanel, BorderLayout.CENTER);
        shippingAddressArea.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { updateTotals(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { updateTotals(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { updateTotals(); }
        });

        JLabel deliveryNote = new JLabel("<html><b>Delivery Time &amp; Shipping Fee</b><br>"
                + "Inside Sylhet: " + Shipping.INSIDE_SYLHET_DAYS + " &nbsp;|&nbsp; Shipping fee: " + Money.format(Shipping.INSIDE_SYLHET_FEE) + "<br>"
                + "Outside Sylhet: " + Shipping.OUTSIDE_SYLHET_DAYS + " &nbsp;|&nbsp; Shipping fee: " + Money.format(Shipping.OUTSIDE_SYLHET_FEE) + "<br>"
                + "<i>Shipping fee is added automatically from your address.</i></html>");
        deliveryNote.setFont(UITheme.FONT_REGULAR);
        deliveryNote.setForeground(new Color(30, 64, 175));
        deliveryNote.setOpaque(true);
        deliveryNote.setBackground(new Color(239, 246, 255));
        deliveryNote.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(191, 219, 254), 1),
                new EmptyBorder(8, 12, 8, 12)));
        shippingCard.add(deliveryNote, BorderLayout.SOUTH);

        leftPanel.add(shippingCard, BorderLayout.CENTER);
        contentGrid.add(leftPanel);

        JPanel rightCard = UITheme.createCard("3. Payment Method");
        rightCard.setLayout(new BorderLayout(14, 14));

        class WidthTrackingPanel extends JPanel implements Scrollable {
            public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
            public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 16; }
            public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return 64; }
            public boolean getScrollableTracksViewportWidth() { return true; }
            public boolean getScrollableTracksViewportHeight() { return false; }
        }
        JPanel paymentSelectionPanel = new WidthTrackingPanel();
        paymentSelectionPanel.setLayout(new BoxLayout(paymentSelectionPanel, BoxLayout.Y_AXIS));
        paymentSelectionPanel.setOpaque(false);

        cardRadio = new JRadioButton("Credit / Debit Card", true);
        cardRadio.setFont(UITheme.FONT_HEADER);
        cardRadio.setForeground(UITheme.TEXT_DARK);
        cardRadio.setOpaque(false);

        codRadio = new JRadioButton("Cash on Delivery (COD)");
        codRadio.setFont(UITheme.FONT_HEADER);
        codRadio.setForeground(UITheme.TEXT_DARK);
        codRadio.setOpaque(false);

        bkashRadio = new JRadioButton("bKash");
        bkashRadio.setFont(UITheme.FONT_HEADER);
        bkashRadio.setForeground(new Color(226, 19, 110));
        bkashRadio.setOpaque(false);

        nagadRadio = new JRadioButton("Nagad");
        nagadRadio.setFont(UITheme.FONT_HEADER);
        nagadRadio.setForeground(new Color(237, 28, 36));
        nagadRadio.setOpaque(false);

        for (JRadioButton rb : new JRadioButton[]{cardRadio, bkashRadio, nagadRadio, codRadio}) {
            rb.setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        ButtonGroup paymentGroup = new ButtonGroup();
        paymentGroup.add(cardRadio);
        paymentGroup.add(bkashRadio);
        paymentGroup.add(nagadRadio);
        paymentGroup.add(codRadio);

        paymentSelectionPanel.add(cardRadio);
        paymentSelectionPanel.add(Box.createVerticalStrut(10));

        cardDetailsPanel = new JPanel(new GridLayout(4, 2, 8, 10));
        cardDetailsPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_DARK, 1),
                new EmptyBorder(12, 14, 12, 14)
        ));
        cardDetailsPanel.setBackground(new Color(248, 250, 252));

        cardNumberField = UITheme.createTextField(8);
        cardNumberField.setText("4242 4242 4242 4242");

        cardHolderField = UITheme.createTextField(8);
        cardHolderField.setText("John Doe");

        cardExpiryField = UITheme.createTextField(5);
        cardExpiryField.setText("12/28");

        cardCvvField = UITheme.createTextField(4);
        cardCvvField.setText("123");

        cardDetailsPanel.add(new JLabel("Card Number:"));
        cardDetailsPanel.add(cardNumberField);
        cardDetailsPanel.add(new JLabel("Cardholder Name:"));
        cardDetailsPanel.add(cardHolderField);
        cardDetailsPanel.add(new JLabel("Expiry (MM/YY):"));
        cardDetailsPanel.add(cardExpiryField);
        cardDetailsPanel.add(new JLabel("CVV:"));
        cardDetailsPanel.add(cardCvvField);

        cardDetailsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardDetailsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 170));
        paymentSelectionPanel.add(cardDetailsPanel);
        paymentSelectionPanel.add(Box.createVerticalStrut(10));

        paymentSelectionPanel.add(bkashRadio);
        paymentSelectionPanel.add(Box.createVerticalStrut(6));
        bkashNumberField = UITheme.createTextField(8);
        bkashTrxField = UITheme.createTextField(8);
        bkashAmountLabel = new JLabel();
        bkashDetailsPanel = createWalletPanel("bKash", "01XXXXXXXXX", bkashNumberField, bkashTrxField,
                bkashAmountLabel, new Color(226, 19, 110));
        bkashDetailsPanel.setVisible(false);
        paymentSelectionPanel.add(bkashDetailsPanel);
        paymentSelectionPanel.add(Box.createVerticalStrut(10));

        paymentSelectionPanel.add(nagadRadio);
        paymentSelectionPanel.add(Box.createVerticalStrut(6));
        nagadNumberField = UITheme.createTextField(8);
        nagadTrxField = UITheme.createTextField(8);
        nagadAmountLabel = new JLabel();
        nagadDetailsPanel = createWalletPanel("Nagad", "01XXXXXXXXX", nagadNumberField, nagadTrxField,
                nagadAmountLabel, new Color(237, 28, 36));
        nagadDetailsPanel.setVisible(false);
        paymentSelectionPanel.add(nagadDetailsPanel);
        paymentSelectionPanel.add(Box.createVerticalStrut(10));

        paymentSelectionPanel.add(codRadio);
        paymentSelectionPanel.add(Box.createVerticalStrut(10));

        codDetailsPanel = new JPanel(new BorderLayout(8, 8));
        codDetailsPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_DARK, 1),
                new EmptyBorder(12, 14, 12, 14)
        ));
        codDetailsPanel.setBackground(new Color(248, 250, 252));
        codDetailsPanel.setVisible(false);

        JLabel codNotice = new JLabel("<html><b>Cash on Delivery Notice:</b><br>Pay in cash directly to the courier when your order arrives. Please ensure correct change is ready.</html>");
        codNotice.setFont(UITheme.FONT_REGULAR);
        codNotice.setForeground(UITheme.TEXT_MUTED);
        codDetailsPanel.add(codNotice, BorderLayout.CENTER);
        codDetailsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        codDetailsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        paymentSelectionPanel.add(codDetailsPanel);

        java.awt.event.ActionListener toggle = e -> {
            cardDetailsPanel.setVisible(cardRadio.isSelected());
            bkashDetailsPanel.setVisible(bkashRadio.isSelected());
            nagadDetailsPanel.setVisible(nagadRadio.isSelected());
            codDetailsPanel.setVisible(codRadio.isSelected());
            rightCard.revalidate();
            rightCard.repaint();
        };
        cardRadio.addActionListener(toggle);
        bkashRadio.addActionListener(toggle);
        nagadRadio.addActionListener(toggle);
        codRadio.addActionListener(toggle);

        JScrollPane paymentScroll = new JScrollPane(paymentSelectionPanel);
        paymentScroll.setBorder(null);
        paymentScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        paymentScroll.setOpaque(false);
        paymentScroll.getViewport().setOpaque(false);
        paymentScroll.getVerticalScrollBar().setUnitIncrement(16);
        rightCard.add(paymentScroll, BorderLayout.CENTER);

        JPanel bottomActionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        bottomActionPanel.setOpaque(false);

        backBtn = UITheme.createButton("Back to Cart", UITheme.BORDER_DARK, UITheme.TEXT_DARK);
        backBtn.addActionListener(e -> mainFrame.showPanel(buyNowMode ? "PRODUCTS" : "CART"));

        JButton placeOrderBtn = UITheme.createButton("Confirm & Pay", UITheme.SUCCESS, Color.WHITE, 180, 40);
        placeOrderBtn.addActionListener(e -> handlePlaceOrder());

        bottomActionPanel.add(backBtn);
        bottomActionPanel.add(placeOrderBtn);
        rightCard.add(bottomActionPanel, BorderLayout.SOUTH);

        contentGrid.add(rightCard);

        class PagePanel extends JPanel implements Scrollable {
            PagePanel(LayoutManager lm) { super(lm); }
            public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
            public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 20; }
            public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return 100; }
            public boolean getScrollableTracksViewportWidth() { return true; }
            public boolean getScrollableTracksViewportHeight() {
                return getParent() instanceof JViewport
                        && getParent().getHeight() >= getPreferredSize().height;
            }
        }
        PagePanel page = new PagePanel(new BorderLayout());
        page.setOpaque(false);
        page.add(contentGrid, BorderLayout.CENTER);
        JScrollPane pageScroll = new JScrollPane(page);
        pageScroll.setBorder(null);
        pageScroll.setOpaque(false);
        pageScroll.getViewport().setOpaque(false);
        pageScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        pageScroll.getVerticalScrollBar().setUnitIncrement(20);
        add(pageScroll, BorderLayout.CENTER);
    }

    private JPanel createWalletPanel(String brand, String hint, JTextField numberField, JTextField trxField,
                                     JLabel amountLabel, Color brandColor) {
        JPanel panel = new JPanel(new GridLayout(3, 2, 8, 10));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(brandColor, 1),
                new EmptyBorder(12, 14, 12, 14)));
        panel.setBackground(new Color(248, 250, 252));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 170));

        amountLabel.setFont(UITheme.FONT_BOLD);
        amountLabel.setForeground(brandColor);
        JLabel info = new JLabel("<html><div style='width:150px'>Send money to our " + brand + " number <b>01700-000000</b>, then enter your details.</div></html>");
        info.setFont(UITheme.FONT_SMALL);
        info.setForeground(UITheme.TEXT_MUTED);

        panel.add(amountLabel);
        panel.add(info);
        panel.add(new JLabel(brand + " Number:"));
        numberField.setToolTipText("Your " + brand + " account number, e.g. " + hint);
        panel.add(numberField);
        panel.add(new JLabel("Transaction ID (TrxID):"));
        trxField.setToolTipText("TrxID from the " + brand + " confirmation SMS");
        panel.add(trxField);
        return panel;
    }

    public void useMainCart() {
        buyNowMode = false;
        shoppingCart = mainCart;
        if (backBtn != null) { backBtn.setText("Back to Cart"); backBtn.repaint(); }
    }

    // single product checkout
    public void useBuyNowCart(ShoppingCart singleItemCart) {
        buyNowMode = true;
        shoppingCart = singleItemCart;
        if (backBtn != null) { backBtn.setText("Back"); backBtn.repaint(); }
    }

    public void refreshCheckoutData() {
        summaryModel.setRowCount(0);
        for (CartItem item : shoppingCart.getItems()) {
            summaryModel.addRow(new Object[]{
                    item.getProduct().getName(),
                    item.getQuantity(),
                    item.getProduct().getFormattedPrice(),
                    item.getFormattedTotal()
            });
        }

        User user = productService.getCurrentUser();
        if (user != null) {
            recipientNameField.setText(user.getFullName());
            recipientPhoneField.setText(user.getPhone());
            shippingAddressArea.setText(user.getAddress());
            cardHolderField.setText(user.getFullName());
        } else {
            recipientNameField.setText("");
            recipientPhoneField.setText("");
            shippingAddressArea.setText("");
        }
        updateTotals();
    }

    private void updateTotals() {
        String address = shippingAddressArea == null ? "" : shippingAddressArea.getText();
        double subtotal = shoppingCart.getTotalAmount();
        double fee = Shipping.feeFor(address);
        double total = subtotal + fee;
        subtotalLabel.setText("Subtotal: " + Money.format(subtotal));
        shippingFeeLabel.setText("Shipping Fee (" + Shipping.zoneFor(address) + "): " + Money.format(fee));
        totalAmountLabel.setText("Total to Pay: " + Money.format(total));
        String payable = "Amount: " + Money.format(total);
        bkashAmountLabel.setText(payable);
        nagadAmountLabel.setText(payable);
    }

    private void handlePlaceOrder() {
        if (!productService.isLoggedIn()) {
            JOptionPane.showMessageDialog(this, "Please log in before placing an order.", "Login Required", JOptionPane.WARNING_MESSAGE);
            mainFrame.promptLogin();
            return;
        }

        if (shoppingCart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Your cart is empty. Please add items from catalog.", "Empty Cart", JOptionPane.WARNING_MESSAGE);
            useMainCart();
            mainFrame.showPanel("PRODUCTS");
            return;
        }

        String address = shippingAddressArea.getText().trim();
        String phone = recipientPhoneField.getText().trim();
        String name = recipientNameField.getText().trim();

        if (name.isEmpty() || address.isEmpty() || phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in recipient name, phone, and address.", "Missing Information", JOptionPane.ERROR_MESSAGE);
            return;
        }

        PaymentMethod paymentMethod;
        if (cardRadio.isSelected()) {
            String cardNum = cardNumberField.getText();
            String holder = cardHolderField.getText();
            String exp = cardExpiryField.getText();
            String cvv = cardCvvField.getText();
            paymentMethod = new CardPayment(cardNum, holder, exp, cvv);
        } else if (bkashRadio.isSelected()) {
            paymentMethod = new BkashPayment(bkashNumberField.getText(), bkashTrxField.getText());
        } else if (nagadRadio.isSelected()) {
            paymentMethod = new NagadPayment(nagadNumberField.getText(), nagadTrxField.getText());
        } else {
            paymentMethod = new CashOnDelivery(address, phone);
        }

        try {
            Order order = productService.placeOrder(shoppingCart, paymentMethod, address);

            StringBuilder receipt = new StringBuilder();
            receipt.append("=".repeat(67) + "\n");
            receipt.append(" ".repeat(20) + "ORDER CONFIRMATION RECEIPT\n");
            receipt.append("=".repeat(67) + "\n\n");
            receipt.append("Order ID:         ").append(order.getOrderId()).append("\n");
            receipt.append("Date & Time:      ").append(order.getOrderDate()).append("\n");
            receipt.append("Customer:         ").append(order.getUser().getFullName()).append("\n");
            receipt.append("Delivery Address: ").append(order.getShippingAddress()).append("\n");
            receipt.append("Payment Method:   ").append(order.getPaymentMethodName()).append("\n");
            receipt.append("Payment Details:  ").append(order.getPaymentDetails()).append("\n");
            receipt.append("Status:           ").append(order.getStatus()).append("\n\n");
            receipt.append("-".repeat(67) + "\n");
            receipt.append(String.format("%-28s %-4s %16s %16s\n", "Item Name", "Qty", "Price", "Subtotal"));
            receipt.append("-".repeat(67) + "\n");
            for (CartItem it : order.getItems()) {
                receipt.append(String.format("%-28s %-4d %16s %16s\n",
                        it.getProduct().getName(),
                        it.getQuantity(),
                        it.getProduct().getFormattedPrice(),
                        it.getFormattedTotal()));
            }
            receipt.append("-".repeat(67) + "\n");
            receipt.append(String.format("Subtotal: %57s\n", order.getFormattedSubtotal()));
            receipt.append(String.format("Shipping Fee: %54s\n", order.getFormattedShippingFee()));
            receipt.append(String.format("TOTAL CHARGED: %52s\n", order.getFormattedTotal()));
            receipt.append("=".repeat(67) + "\n");

            JTextArea receiptArea = new JTextArea(receipt.toString());
            receiptArea.setEditable(false);
            receiptArea.setFont(UITheme.FONT_MONO);
            receiptArea.setBackground(new Color(248, 250, 252));
            receiptArea.setForeground(UITheme.TEXT_DARK);
            receiptArea.setBorder(new EmptyBorder(10, 10, 10, 10));

            JScrollPane scroll = new JScrollPane(receiptArea);
            scroll.setPreferredSize(new Dimension(620, 380));

            JOptionPane.showMessageDialog(this, scroll, "Order Placed Successfully!", JOptionPane.INFORMATION_MESSAGE);

            useMainCart();
            mainFrame.updateCartBadge();
            mainFrame.refreshProductView();
            mainFrame.refreshOrderHistory();
            mainFrame.showPanel("ORDERS");
        } catch (Exception ex) {
            String hint = (bkashRadio.isSelected() || nagadRadio.isSelected())
                    ? "\n\nEnter a valid mobile number (01XXXXXXXXX) and the 8-12 character TrxID from the SMS."
                    : "";
            JOptionPane.showMessageDialog(this, "Payment / Checkout Failed: " + ex.getMessage() + hint, "Order Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
