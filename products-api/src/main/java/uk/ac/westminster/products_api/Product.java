package uk.ac.westminster.products_api;
public abstract class Product {
    private Long id;
    private String name;
    private double price;
    public Product() {}
    public Product(Long id, String name, double price) {
        this.id = id;
        this.name = name;
        this.price = checkedPrice(price);
    }
    public Long getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }

    public void setId(Long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setPrice(double price) {
        this.price = checkedPrice(price);
    }

    private static double checkedPrice(double price) {
        if (!Double.isFinite(price) || price < 0) {
            throw new IllegalArgumentException(
                    "Price must be non-negative"
            );
        }
        return price;
    }

    protected double calculateDiscountedPrice(double rate) {
        if (!Double.isFinite(rate) || rate < 0 || rate > 0.20) {
            throw new IllegalArgumentException("Discount must be between 0 and 20%");
        }
        return getPrice() * (1 - rate);
    }
    public abstract String getSummary() ;
}






































































































































































