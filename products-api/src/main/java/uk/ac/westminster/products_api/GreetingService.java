package uk.ac.westminster.products_api;

import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class GreetingService {
    public String hello() {
        return "Hello from Spring Boots!";
    }

    public String status() {
        return "API running -" + LocalDate.now();
    }

    public String goodbye() {
        return "Goodbye from Spring Boot!";
    }
}
