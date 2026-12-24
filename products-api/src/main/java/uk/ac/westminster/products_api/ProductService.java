package uk.ac.westminster.products_api;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ProductService {
    private final List<Product> products = new ArrayList<>();
    private Long nextId = 1L;

    public List<Product> getAllProducts() {
        return products;
    }
    public List<String> getAllSummaries() {
        List<String> summaries = new ArrayList<>(); for (Product p : products)
        {        summaries.add(p.getSummary());
        }
        return summaries;
    }

    public Product addProduct(Product product) {
        product.setId(nextId++);
        products.add(product);
        return product;
    }

    public Optional<Product> getProductById(Long id) {
        return products.stream()
                .filter(p -> p.getId() != null && p.getId().equals(id))
                .findFirst();
    }

    public void deleteProduct(Long id) {
        products.removeIf(p -> p.getId() != null && p.getId().equals(id));
    }

    public List<Product> findByName(String name) {
        return products.stream()
                .filter(p -> p.getName() != null && p.getName().contains(name))
                .toList();
    }

    public Product createDigitalProduct(DigitalProduct digitalProduct) {
        digitalProduct.setId(nextId++);
        products.add(digitalProduct);
        return digitalProduct;
    }
}
