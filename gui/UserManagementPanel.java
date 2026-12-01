package gui;

import model.User;
import service.ProductService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

public class UserManagementPanel extends JPanel {
    private final ProductService productService;
    private final MainFrame mainFrame;

    private JTable table;
    private DefaultTableModel model;
    private JTextField searchField;
    private final List<User> shownUsers = new ArrayList<>();

    public UserManagementPanel(ProductService productService, MainFrame mainFrame) {
        this.productService = productService;
        this.mainFrame = mainFrame;

        setLayout(new BorderLayout(16, 16));
        setBorder(new EmptyBorder(18, 22, 18, 22));
        setBackground(UITheme.BG_MAIN);

        initComponents();
    }

    private void initComponents() {
        JPanel topBar = new JPanel(new BorderLayout(12, 0));
        topBar.setOpaque(false);

        JLabel title = new JLabel("Manage Users");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_DARK);
        topBar.add(title, BorderLayout.WEST);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchPanel.setOpaque(false);
        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setFont(UITheme.FONT_BOLD);
        searchField = UITheme.createTextField(18);
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refreshTable(); }
            public void removeUpdate(DocumentEvent e) { refreshTable(); }
            public void changedUpdate(DocumentEvent e) { refreshTable(); }
        });
        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        topBar.add(searchPanel, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        String[] columns = {"ID", "Full Name", "Email", "Phone", "Role", "Orders"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(model);
        UITheme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(200);
        table.getColumnModel().getColumn(3).setPreferredWidth(110);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);
        table.getColumnModel().getColumn(5).setPreferredWidth(60);

        table.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "deleteUser");
        table.getActionMap().put("deleteUser", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteUser();
            }
        });

        add(UITheme.createScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        actions.setOpaque(false);

        JButton addBtn = UITheme.createButton("Add User", UITheme.SUCCESS, Color.WHITE, 120, 36);
        addBtn.addActionListener(e -> addUser());

        JButton editBtn = UITheme.createButton("Edit User", UITheme.PRIMARY, Color.WHITE, 120, 36);
        editBtn.addActionListener(e -> editUser());

        JButton passBtn = UITheme.createButton("Reset Password", UITheme.WARNING, Color.WHITE, 150, 36);
        passBtn.addActionListener(e -> resetPassword());

        JButton deleteBtn = UITheme.createButton("Delete User", UITheme.DANGER, Color.WHITE, 120, 36);
        deleteBtn.addActionListener(e -> deleteUser());

        actions.add(addBtn);
        actions.add(editBtn);
        actions.add(passBtn);
        actions.add(deleteBtn);
        add(actions, BorderLayout.SOUTH);
    }

    public void refreshTable() {
        String query = searchField.getText().trim().toLowerCase();
        model.setRowCount(0);
        shownUsers.clear();

        for (User u : productService.getAllUsers()) {
            boolean match = query.isEmpty()
                    || u.getUsername().toLowerCase().contains(query)
                    || u.getFullName().toLowerCase().contains(query)
                    || u.getEmail().toLowerCase().contains(query);
            if (!match) continue;

            shownUsers.add(u);
            model.addRow(new Object[]{
                    u.getId(),
                    u.getFullName(),
                    u.getEmail(),
                    u.getPhone(),
                    u.getRoleName(),
                    productService.countOrdersOf(u)
            });
        }
    }

    private User getSelectedUser() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= shownUsers.size()) {
            JOptionPane.showMessageDialog(this, "Please select a user from the table first.",
                    "No User Selected", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return shownUsers.get(row);
    }

    private void addUser() {
        JTextField usernameField = UITheme.createTextField(14);
        JPasswordField passwordField = new JPasswordField();
        passwordField.setFont(UITheme.FONT_REGULAR);
        JTextField nameField = UITheme.createTextField(14);
        JTextField emailField = UITheme.createTextField(14);
        JTextField phoneField = UITheme.createTextField(14);
        JTextField addressField = UITheme.createTextField(14);
        JComboBox<String> roleBox = new JComboBox<>(new String[]{"Customer", "Administrator"});

        JPanel form = new JPanel(new GridLayout(7, 2, 8, 10));
        form.add(new JLabel("Username:"));
        form.add(usernameField);
        form.add(new JLabel("Password:"));
        form.add(UITheme.createPasswordRow(passwordField));
        form.add(new JLabel("Full Name:"));
        form.add(nameField);
        form.add(new JLabel("Email:"));
        form.add(emailField);
        form.add(new JLabel("Phone:"));
        form.add(phoneField);
        form.add(new JLabel("Address:"));
        form.add(addressField);
        form.add(new JLabel("Role:"));
        form.add(roleBox);

        while (true) {
            int result = JOptionPane.showConfirmDialog(this, form, "Add New User",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) return;

            String error = productService.adminAddUser(
                    usernameField.getText(),
                    new String(passwordField.getPassword()),
                    nameField.getText(),
                    emailField.getText(),
                    phoneField.getText(),
                    addressField.getText(),
                    roleBox.getSelectedIndex() == 1);

            if (error == null) {
                refreshTable();
                JOptionPane.showMessageDialog(this, "User added successfully.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            JOptionPane.showMessageDialog(this, error, "Cannot Add User", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editUser() {
        User u = getSelectedUser();
        if (u == null) return;

        JLabel usernameLabel = new JLabel(u.getUsername());
        usernameLabel.setFont(UITheme.FONT_BOLD);
        JTextField nameField = UITheme.createTextField(14);
        nameField.setText(u.getFullName());
        JTextField emailField = UITheme.createTextField(14);
        emailField.setText(u.getEmail());
        JTextField phoneField = UITheme.createTextField(14);
        phoneField.setText(u.getPhone());
        JTextField addressField = UITheme.createTextField(14);
        addressField.setText(u.getAddress());
        JComboBox<String> roleBox = new JComboBox<>(new String[]{"Customer", "Administrator"});
        roleBox.setSelectedIndex(u.isAdmin() ? 1 : 0);

        JPanel form = new JPanel(new GridLayout(6, 2, 8, 10));
        form.add(new JLabel("Username:"));
        form.add(usernameLabel);
        form.add(new JLabel("Full Name:"));
        form.add(nameField);
        form.add(new JLabel("Email:"));
        form.add(emailField);
        form.add(new JLabel("Phone:"));
        form.add(phoneField);
        form.add(new JLabel("Address:"));
        form.add(addressField);
        form.add(new JLabel("Role:"));
        form.add(roleBox);

        while (true) {
            int result = JOptionPane.showConfirmDialog(this, form, "Edit User",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) return;

            String error = productService.adminUpdateUser(
                    u.getId(),
                    nameField.getText(),
                    emailField.getText(),
                    phoneField.getText(),
                    addressField.getText(),
                    roleBox.getSelectedIndex() == 1);

            if (error == null) {
                refreshTable();
                mainFrame.updateUserUI();
                JOptionPane.showMessageDialog(this, "User updated successfully.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            JOptionPane.showMessageDialog(this, error, "Cannot Update User", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetPassword() {
        User u = getSelectedUser();
        if (u == null) return;

        JPasswordField passwordField = new JPasswordField(16);
        passwordField.setFont(UITheme.FONT_REGULAR);
        JPanel form = new JPanel(new GridLayout(2, 1, 6, 6));
        form.add(new JLabel("New password for " + u.getUsername() + " (min 5 characters):"));
        form.add(UITheme.createPasswordRow(passwordField));

        int result = JOptionPane.showConfirmDialog(this, form, "Reset Password",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        String error = productService.adminResetPassword(u.getId(), new String(passwordField.getPassword()));
        if (error == null) {
            JOptionPane.showMessageDialog(this, "Password changed for " + u.getUsername() + ".",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, error, "Cannot Reset Password", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteUser() {
        User u = getSelectedUser();
        if (u == null) return;

        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete user '" + u.getUsername() + "'?\nTheir past orders will stay in the order list.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        String error = productService.adminDeleteUser(u.getId());
        if (error == null) {
            refreshTable();
            JOptionPane.showMessageDialog(this, "User deleted.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, error, "Cannot Delete User", JOptionPane.ERROR_MESSAGE);
        }
    }
}
