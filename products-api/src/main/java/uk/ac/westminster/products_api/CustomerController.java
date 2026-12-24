package uk.ac.westminster.products_api;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/customers")
@Tag(name = "Customers", description = "Sample data for the customer and address exercise.")
public class CustomerController {
    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @Operation(summary = "Get a sample customer by ID",
            description = "Returns 200 with the supplied numeric ID and a fixed sample profile. "
                    + "A non-numeric ID returns 400.")
    @GetMapping("/{id}")
    public Customer getById(@PathVariable Long id) {
        return customerService.sampleCustomer(id);
    }
}

