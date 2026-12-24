package uk.ac.westminster.products_api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.westminster.products_api.exception.ErrorResponse;

import java.util.List;

@RestController
@Tag(name = "Products", description = "Browse and manage the in-memory catalogue.")
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @Operation(summary = "List all products",
            description = "Returns 200 with every digital and physical product in the catalogue.")
    @GetMapping("/products")
    public List<Product> getAllProducts() {
        return productService.findAll();
    }

    @Operation(summary = "List product summaries",
            description = "Returns 200 with one summary per product, using its product type.")
    @GetMapping("/products/summaries")
    public List<String> getSummaries() {
        return productService.getAllSummaries();
    }

    @ApiResponse(responseCode = "200", description = "Product found",
            content = @Content(mediaType = "application/json", schema = @Schema(
                    oneOf = {DigitalProduct.class, PhysicalProduct.class}),
                    examples = @ExampleObject(value = """
                            {"id":1,"name":"Java E-book","price":10,"downloadUrl":"/dl/java",
                             "fileSizeMB":4.2,"discountedPrice":10,"summary":"Digital: Java E-book | Download: /dl/java"}
                            """)))
    @ApiResponse(responseCode = "404", description = "No product with this id",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = """
                            {"message":"Product not found with id: 999","status":404,
                             "timestamp":"2026-12-22T10:15:00"}
                            """)))
    @Operation(summary = "Get a product by ID",
            description = "Returns 200 with one product. Returns 404 Not Found if the ID does not exist.")
    @GetMapping("/products/{id}")
    public Product getProductById(@Parameter(example = "1") @PathVariable Long id) {
        return productService.findById(id);
    }

    @ApiResponse(responseCode = "200", description = "Product deleted", content = @Content)
    @ApiResponse(responseCode = "404", description = "No product with this id",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = ErrorResponse.class)))
    @Operation(summary = "Delete a product by ID",
            description = "Returns 200 with an empty body after deletion. Returns 404 if the ID does not exist.")
    @DeleteMapping("/products/{id}")
    public void deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
    }

    @Operation(summary = "Search products by name",
            description = "Returns 200 with case-sensitive substring matches, or an empty list. "
                    + "Omitting the name parameter returns 400.")
    @GetMapping("/products/search")
    public List<Product> search(@Parameter(example = "Mug") @RequestParam String name) {
        return productService.findByName(name);
    }

    // Both URLs accept the same concrete type because Product is abstract.
    @ResponseStatus(HttpStatus.CREATED)
    @ApiResponse(responseCode = "201", description = "Digital product created",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = DigitalProduct.class)))
    @ApiResponse(responseCode = "400", description = "Unreadable body or invalid price", content = @Content)
    @Operation(summary = "Create a digital product",
            description = "Returns 201 Created with the saved product and a server-assigned ID. "
                    + "Malformed JSON or a negative price returns 400.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true, content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = DigitalProduct.class),
                    examples = @ExampleObject(value = """
                            {"name":"Study notes","price":4.99,"downloadUrl":"/dl/notes","fileSizeMB":1.1}
                            """))))
    @PostMapping({"/products", "/products/digital"})
    public Product createDigitalProduct(@RequestBody DigitalProduct product) {
        return productService.createDigitalProduct(product);
    }
}
