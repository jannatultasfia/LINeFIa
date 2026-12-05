import gui.MainFrame;
import service.ProductService;
import service.ShoppingCart;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Note: Native look and feel not loaded, using Swing default: " + e.getMessage());
        }

        SwingUtilities.invokeLater(() -> {
            ProductService productService = new ProductService();
            ShoppingCart shoppingCart = new ShoppingCart();
            MainFrame mainFrame = new MainFrame(productService, shoppingCart);
            mainFrame.setVisible(true);
        });
    }
}
