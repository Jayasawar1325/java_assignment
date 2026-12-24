package uk.ac.westminster.products_api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Greetings", description = "Greeting and status examples from the starter project.")
public class HelloController {
    private final GreetingService greetingService;

    public HelloController(GreetingService greetingService) {
        this.greetingService = greetingService;
    }

    @Operation(summary = "Get a welcome message")
    @GetMapping("/hello")
    public String hello() {
        return greetingService.hello();
    }

    @Operation(summary = "Check API status and date")
    @GetMapping("/status")
    public String status() {
        return greetingService.status();
    }

    @Operation(summary = "Get a farewell message")
    @GetMapping("/goodbye")
    public String goodbye() {
        return greetingService.goodbye();
    }
}
