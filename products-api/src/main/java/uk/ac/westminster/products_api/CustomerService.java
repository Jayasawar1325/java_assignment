package uk.ac.westminster.products_api;

import org.springframework.stereotype.Service;

@Service
public class CustomerService {
    public Customer sampleCustomer(Long id) {
        Address address = new Address("115 New Cavendish Street", "London", "W1W 6UW");
        return new Customer(id, "Alice Smith", "alice@example.com", address);
    }
}
