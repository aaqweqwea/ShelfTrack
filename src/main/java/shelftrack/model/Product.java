package shelftrack.model;

import java.util.Objects;

public class Product {

    private Integer id;
    private int categoryId;
    private Integer supplierId;
    private String name;
    private String brand;
    private double price;
    private int quantity;
    private String description;

    public Product() {
    }

    public Product(
            Integer id,
            int categoryId,
            Integer supplierId,
            String name,
            String brand,
            double price,
            int quantity,
            String description
    ) {
        this.id = id;
        this.categoryId = categoryId;
        this.supplierId = supplierId;
        this.name = name;
        this.brand = brand;
        this.price = price;
        this.quantity = quantity;
        this.description = description;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public Integer getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(Integer supplierId) {
        this.supplierId = supplierId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Product product)) {
            return false;
        }
        return categoryId == product.categoryId
                && Double.compare(price, product.price) == 0
                && quantity == product.quantity
                && Objects.equals(id, product.id)
                && Objects.equals(supplierId, product.supplierId)
                && Objects.equals(name, product.name)
                && Objects.equals(brand, product.brand)
                && Objects.equals(description, product.description);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, categoryId, supplierId, name, brand, price, quantity, description);
    }
}
