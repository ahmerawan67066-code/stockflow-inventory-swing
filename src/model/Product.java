package model;

/**
 * Represents an inventory product with stock status and valuation helpers.
 */
public class Product {
    private int id;
    private String name;
    private String category;
    private int quantity;
    private double price;
    private String description;

    public Product() {}

    public Product(int id, String name, String category, int quantity, double price, String description) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.price = price;
        this.description = description;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getTotalValue() {
        return quantity * price;
    }

    public String getStatus() {
        if (quantity <= 0) {
            return "Out of Stock";
        } else if (quantity < 5) {
            return "Critical";
        } else if (quantity < 10) {
            return "Low Stock";
        } else {
            return "In Stock";
        }
    }

    public Object[] toTableRow() {
        return new Object[]{
            id,
            name,
            category,
            quantity,
            String.format("$%,.2f", price),
            description != null ? description : "",
            String.format("$%,.2f", getTotalValue()),
            getStatus()
        };
    }

    public String toStringId() {
        return String.valueOf(id);
    }

    @Override
    public String toString() {
        return name + " (" + category + ") - " + quantity + " units";
    }
}
