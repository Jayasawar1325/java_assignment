package uk.ac.westminster.products_api;
public class DigitalProduct extends Product implements Discountable {
    private String downloadUrl;
    private double fileSizeMB;
    private double discountedPrice;

    // no-arg constructor — Jackson needs this to build
    // an object from an incoming JSON request body
    public DigitalProduct() {

    }

    public DigitalProduct(Long id, String name, double price,
                          String downloadUrl, double fileSizeMB) {
        super(id, name, price);
        this.downloadUrl = downloadUrl;
        this.fileSizeMB = fileSizeMB;
        this.discountedPrice = price;
    }

    public String getDownloadUrl() {
        return downloadUrl;
    }

    public double getFileSizeMB() {
        return fileSizeMB;
    }

    public void setDownloadUrl(String downloadUrl) {
        this.downloadUrl = downloadUrl;
    }

    public void setFileSizeMB(double fileSizeMB) {
        this.fileSizeMB = fileSizeMB;
    }
    @Override public String getSummary() {
        return "Digital: " + getName() + " | Download: " + downloadUrl;
    }

    @Override
    public void applyDiscount(double rate) {
        this.discountedPrice = calculateDiscountedPrice(rate);
    }

    @Override
    public double getDiscountedPrice() {
        return discountedPrice;
    }

    // A price set after construction (e.g. from JSON) starts without a discount.
    @Override
    public void setPrice(double price) {
        super.setPrice(price);
        this.discountedPrice = price;

    }}

