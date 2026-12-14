package View;

import DAO.ProductDAO;
import model.Product;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.List;

/**
 * Dark glassmorphic modal dialog for adding or editing a product with live valuation preview.
 */
public class AddEditProductDialog extends JDialog {
    private static final String NEW_CATEGORY_OPTION = "-- Add New Category --";

    private Product product;
    private boolean saved = false;

    private JTextField nameField;
    private JComboBox<String> categoryCombo;
    private JTextField quantityField;
    private JTextField priceField;
    private JTextArea descriptionArea;
    private JLabel previewValueLabel;
    private JLabel previewStatusLabel;
    private UITheme.Animated3DBackgroundPanel bodyWrap;

    public AddEditProductDialog(JFrame parent, Product product) {
        super(parent, product == null ? "Add New Product" : "Edit Product", true);
        this.product = product;

        setSize(600, 540);
        setLocationRelativeTo(parent);
        setResizable(false);

        initComponents();
        if (product != null) {
            loadProductData();
        }
        updateLivePreview();
    }

    public boolean isSaved() {
        return saved;
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.SIDEBAR_BG);

        // Header banner
        JPanel headerBanner = new JPanel(new GridLayout(2, 1, 0, 2));
        headerBanner.setBackground(new Color(17, 24, 39));
        headerBanner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(51, 65, 85)),
                BorderFactory.createEmptyBorder(16, 22, 16, 22)
        ));

        JLabel titleLabel = new JLabel(product == null ? "Add New Product" : "Edit Product Details");
        titleLabel.setFont(UITheme.font(Font.BOLD, 18));
        titleLabel.setForeground(new Color(248, 250, 252));

        JLabel subLabel = new JLabel(product == null
                ? "Create a new SKU entry in your inventory database"
                : "Update stock levels, pricing, or catalog metadata");
        subLabel.setFont(UITheme.font(Font.PLAIN, 12));
        subLabel.setForeground(new Color(148, 163, 184));

        headerBanner.add(titleLabel);
        headerBanner.add(subLabel);

        // Dark 3D background + dark smoked glass form card
        bodyWrap = new UITheme.Animated3DBackgroundPanel(true);
        bodyWrap.setLayout(new BorderLayout(0, 14));
        bodyWrap.setBorder(BorderFactory.createEmptyBorder(16, 20, 18, 20));

        UITheme.RoundedPanel formCard = new UITheme.RoundedPanel(14, new Color(22, 30, 48, 175),
                new Color(148, 163, 184, 72), true);
        formCard.setGlassGradient(new Color(30, 41, 59, 185), new Color(15, 23, 42, 145));
        formCard.setSpecularRimColor(new Color(255, 255, 255, 44));
        formCard.setLayout(new GridBagLayout());
        formCard.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 6, 7, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Name
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0; gbc.gridwidth = 1;
        formCard.add(createFieldLabel("Product Name *"), gbc);

        gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 1.0;
        nameField = new JTextField();
        UITheme.styleDarkTextField(nameField);
        nameField.setPreferredSize(new Dimension(320, 34));
        formCard.add(nameField, gbc);

        // Category
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1; gbc.weightx = 0.0;
        formCard.add(createFieldLabel("Category *"), gbc);

        gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 1.0;
        categoryCombo = new JComboBox<>();
        UITheme.styleDarkComboBox(categoryCombo);
        categoryCombo.setPreferredSize(new Dimension(320, 34));
        loadCategories();
        formCard.add(categoryCombo, gbc);

        // Quantity & Price
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 1; gbc.weightx = 0.0;
        formCard.add(createFieldLabel("Quantity *"), gbc);

        gbc.gridx = 1; gbc.weightx = 0.45;
        JPanel qtyStepper = new JPanel(new BorderLayout(4, 0));
        qtyStepper.setOpaque(false);
        UITheme.ModernButton minusBtn = UITheme.ModernButton.darkGlassSecondary("-");
        minusBtn.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        minusBtn.setPreferredSize(new Dimension(34, 34));
        quantityField = new JTextField("1");
        UITheme.styleDarkTextField(quantityField);
        quantityField.setHorizontalAlignment(SwingConstants.CENTER);
        quantityField.setPreferredSize(new Dimension(56, 34));
        quantityField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { updateLivePreview(); }
            @Override public void removeUpdate(DocumentEvent e) { updateLivePreview(); }
            @Override public void changedUpdate(DocumentEvent e) { updateLivePreview(); }
        });
        UITheme.ModernButton plusBtn = UITheme.ModernButton.darkGlassSecondary("+");
        plusBtn.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        plusBtn.setPreferredSize(new Dimension(34, 34));
        minusBtn.addActionListener(e -> {
            int q = Math.max(0, parseQuantityOrDefault(0) - 1);
            quantityField.setText(String.valueOf(q));
        });
        plusBtn.addActionListener(e -> {
            int q = Math.min(100000, parseQuantityOrDefault(0) + 1);
            quantityField.setText(String.valueOf(q));
        });
        qtyStepper.add(minusBtn, BorderLayout.WEST);
        qtyStepper.add(quantityField, BorderLayout.CENTER);
        qtyStepper.add(plusBtn, BorderLayout.EAST);
        formCard.add(qtyStepper, gbc);

        gbc.gridx = 2; gbc.weightx = 0.0;
        formCard.add(createFieldLabel("Unit Price ($) *"), gbc);

        gbc.gridx = 3; gbc.weightx = 0.55;
        priceField = new JTextField("0.00");
        UITheme.styleDarkTextField(priceField);
        priceField.setPreferredSize(new Dimension(120, 34));
        priceField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { updateLivePreview(); }
            @Override public void removeUpdate(DocumentEvent e) { updateLivePreview(); }
            @Override public void changedUpdate(DocumentEvent e) { updateLivePreview(); }
        });
        formCard.add(priceField, gbc);

        // Description
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 1; gbc.weightx = 0.0; gbc.weighty = 0.0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        formCard.add(createFieldLabel("Description"), gbc);

        gbc.gridx = 1; gbc.gridy = 3; gbc.gridwidth = 3; gbc.weightx = 1.0; gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        descriptionArea = new JTextArea(4, 28);
        descriptionArea.setFont(UITheme.font(Font.PLAIN, 13));
        descriptionArea.setBackground(new Color(30, 41, 59));
        descriptionArea.setForeground(new Color(248, 250, 252));
        descriptionArea.setCaretColor(new Color(248, 250, 252));
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        JScrollPane scrollPane = new JScrollPane(descriptionArea);
        UITheme.styleScrollPane(scrollPane);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(71, 85, 105), 1, true));
        scrollPane.setPreferredSize(new Dimension(320, 95));
        formCard.add(scrollPane, gbc);

        // Live Preview Bar
        UITheme.RoundedPanel previewBar = new UITheme.RoundedPanel(12, new Color(30, 58, 138, 110),
                new Color(96, 165, 250, 95), false);
        previewBar.setGlassGradient(new Color(30, 58, 138, 125), new Color(15, 23, 42, 135));
        previewBar.setSpecularRimColor(new Color(255, 255, 255, 36));
        previewBar.setLayout(new BorderLayout(16, 0));
        previewBar.setBorder(BorderFactory.createEmptyBorder(11, 16, 11, 16));

        previewValueLabel = new JLabel("Estimated Stock Value: $0.00");
        previewValueLabel.setFont(UITheme.font(Font.BOLD, 13));
        previewValueLabel.setForeground(new Color(147, 197, 253));

        previewStatusLabel = new JLabel("● In Stock", SwingConstants.RIGHT);
        previewStatusLabel.setFont(UITheme.font(Font.BOLD, 12));
        previewStatusLabel.setForeground(new Color(52, 211, 153));

        previewBar.add(previewValueLabel, BorderLayout.CENTER);
        previewBar.add(previewStatusLabel, BorderLayout.EAST);

        // Action Buttons
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonsPanel.setOpaque(false);

        UITheme.ModernButton cancelButton = UITheme.ModernButton.darkGlassSecondary("Cancel");
        cancelButton.setPreferredSize(new Dimension(100, 36));
        cancelButton.addActionListener(e -> dispose());

        UITheme.ModernButton saveButton = new UITheme.ModernButton(
                product == null ? "Create Product" : "Save Changes",
                UITheme.PRIMARY, UITheme.PRIMARY_DARK
        );
        saveButton.setPreferredSize(new Dimension(136, 36));
        saveButton.addActionListener(e -> {
            if (validateForm() && saveProduct()) {
                saved = true;
                dispose();
            }
        });

        buttonsPanel.add(cancelButton);
        buttonsPanel.add(saveButton);

        JPanel southPanel = new JPanel(new BorderLayout(0, 12));
        southPanel.setOpaque(false);
        southPanel.add(previewBar, BorderLayout.NORTH);
        southPanel.add(buttonsPanel, BorderLayout.SOUTH);

        bodyWrap.add(formCard, BorderLayout.CENTER);
        bodyWrap.add(southPanel, BorderLayout.SOUTH);

        root.add(headerBanner, BorderLayout.NORTH);
        root.add(bodyWrap, BorderLayout.CENTER);
        add(root);
        nameField.requestFocus();
    }

    private int parseQuantityOrDefault(int fallback) {
        try {
            return Integer.parseInt(quantityField.getText().trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private void updateLivePreview() {
        int qty = Math.max(0, parseQuantityOrDefault(0));
        double price = 0.0;
        try {
            price = Double.parseDouble(priceField.getText().trim().replace(",", "."));
            if (price < 0) price = 0.0;
        } catch (NumberFormatException ignored) {}

        previewValueLabel.setText(String.format("Estimated Stock Value: $%,.2f", qty * price));
        if (qty <= 0) {
            previewStatusLabel.setText("● Out of Stock");
            previewStatusLabel.setForeground(new Color(248, 113, 113));
        } else if (qty < 5) {
            previewStatusLabel.setText("● Critical");
            previewStatusLabel.setForeground(new Color(251, 146, 60));
        } else if (qty < 10) {
            previewStatusLabel.setText("● Low Stock");
            previewStatusLabel.setForeground(new Color(251, 191, 36));
        } else {
            previewStatusLabel.setText("● In Stock");
            previewStatusLabel.setForeground(new Color(52, 211, 153));
        }
    }

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UITheme.font(Font.BOLD, 12));
        label.setForeground(new Color(203, 213, 225));
        return label;
    }

    private void loadCategories() {
        List<String> categories = ProductDAO.getAllCategories();
        for (String category : categories) {
            if (!"All Categories".equals(category)) {
                categoryCombo.addItem(category);
            }
        }
        categoryCombo.addItem(NEW_CATEGORY_OPTION);
        if (categoryCombo.getItemCount() > 0) {
            categoryCombo.setSelectedIndex(0);
        }
    }

    private void loadProductData() {
        nameField.setText(product.getName());
        categoryCombo.setSelectedItem(product.getCategory());
        quantityField.setText(String.valueOf(product.getQuantity()));
        priceField.setText(String.format("%.2f", product.getPrice()));
        descriptionArea.setText(product.getDescription() != null ? product.getDescription() : "");
    }

    private boolean validateForm() {
        if (nameField.getText().trim().isEmpty()) {
            showError("Product name is required.");
            nameField.requestFocus();
            return false;
        }

        if (categoryCombo.getSelectedItem() == null || NEW_CATEGORY_OPTION.equals(categoryCombo.getSelectedItem())) {
            String newCategory = JOptionPane.showInputDialog(this,
                    "Enter the new category name:",
                    "New Category",
                    JOptionPane.QUESTION_MESSAGE);

            if (newCategory == null || newCategory.trim().isEmpty()) {
                showError("Category is required.");
                return false;
            }
            String trimmed = newCategory.trim();
            categoryCombo.insertItemAt(trimmed, Math.max(0, categoryCombo.getItemCount() - 1));
            categoryCombo.setSelectedItem(trimmed);
        }

        try {
            int qty = Integer.parseInt(quantityField.getText().trim());
            if (qty < 0) {
                showError("Quantity cannot be negative.");
                quantityField.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            showError("Please enter a valid whole number for quantity.");
            quantityField.requestFocus();
            return false;
        }

        try {
            double price = Double.parseDouble(priceField.getText().trim().replace(",", "."));
            if (price <= 0) {
                showError("Unit price must be greater than 0.");
                priceField.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            showError("Please enter a valid numeric price (e.g., 49.99).");
            priceField.requestFocus();
            return false;
        }

        return true;
    }

    private boolean saveProduct() {
        String name = nameField.getText().trim();
        String category = (String) categoryCombo.getSelectedItem();
        int quantity = Integer.parseInt(quantityField.getText().trim());
        double price = Double.parseDouble(priceField.getText().trim().replace(",", "."));
        String description = descriptionArea.getText().trim();

        if (product == null) {
            Product newProduct = new Product(0, name, category, quantity, price, description);
            if (!ProductDAO.addProduct(newProduct)) {
                showError("Failed to add product.");
                return false;
            }
            this.product = newProduct;
        } else {
            product.setName(name);
            product.setCategory(category);
            product.setQuantity(quantity);
            product.setPrice(price);
            product.setDescription(description);
            if (!ProductDAO.updateProduct(product)) {
                showError("Failed to update product.");
                return false;
            }
        }
        return true;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.ERROR_MESSAGE);
    }

    @Override
    public void dispose() {
        if (bodyWrap != null) bodyWrap.stopAnimation();
        super.dispose();
    }
}
