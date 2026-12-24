# Tutorial 9 – Products API architecture notes

## Layer audit

| Check | Result | What I found or changed |
| --- | --- | --- |
| A. Controller access to storage | Pass | `ProductController`, `CustomerController` and `HelloController` each call a service. None holds a repository reference. |
| B. HTTP code in services | Pass | `ProductService`, `CustomerService` and `GreetingService` work with Java objects and values. They leave HTTP status codes and response bodies to the web layer. |
| C. Business logic in controllers | Pass after changes | I moved the sample customer and address creation into `CustomerService.sampleCustomer()`. I also moved the messages and date logic into `GreetingService`. Each mapped controller method now calls one service method. |
| D. Error handling | Pass | `ProductService.findById()` throws `ProductNotFoundException` for a missing ID. `GlobalExceptionHandler` uses `@RestControllerAdvice` to return a 404 response with a message, status and timestamp. |
| E. Repository interface | Pass | The constructor parameter and the field in `ProductService` both use `ProductRepository`. Spring supplies `InMemoryProductRepository`. |
| F. Constructor injection | Pass | The controllers receive their services through constructors, and `ProductService` receives its repository the same way. |
| G. Request data | Pass | The controllers and services keep their dependencies in final fields. The handler creates a fresh error response for each failure. The repository owns the product map and ID counter. |

## Architecture rationale

### 1. Name the architecture

I organised the Products API into three layers. When someone adds a product, `ProductController` receives the JSON request, `ProductService` clears any ID supplied by the client, and `InMemoryProductRepository` assigns a new ID and stores the product. Figure 1 follows that request all the way back to the client.

### 2. Justify it with a quality

I used constructor-based Dependency Injection to keep coupling low. As Figure 2 shows, `ProductService` depends on the `ProductRepository` interface. The Repository pattern keeps the storage details in one place. This means I can change how products are stored without rewriting the rule for handling a missing ID.

### 3. Show the evidence

In `ProductServiceTest`, a Mockito mock lets me check that the service never calls `delete()` when a lookup fails. `ProductControllerTest` checks what the client receives when a product is missing. Figure 4 shows how Swagger documents the same 404 response for someone using the API.

### 4. State the trade-off

In-memory storage made it easy to try the API without setting up a database. The drawback is that restarting the application removes any products I added, including the one in Figure 5. To keep those products, I would implement `ProductRepository` with a database and test that saved records survive a restart.

## Request trace

I used `POST /products` to create a digital product called **Java Programming Guide**. I left the ID out of the request so I could check which ID the server assigned.

| Step | From | To | Call or result |
| --- | --- | --- | --- |
| 1 | Client | ProductController | Sends the name, price, download URL and file size as JSON. |
| 2 | ProductController | ProductService | Calls `createDigitalProduct(product)`. |
| 3 | ProductService | ProductRepository | Clears the ID and calls `addProduct(product)` internally, which calls `repository.save(product)`. |
| 4 | ProductRepository | ProductService | Returns the saved product with ID `3`. |
| 5 | ProductService | ProductController | Returns the saved product. |
| 6 | ProductController | Client | Sends `201 Created` and the product as JSON. |

Both `POST /products` and `POST /products/digital` use the same controller method. I added `@ResponseStatus(HttpStatus.CREATED)` to that method. The live request in Figure 5 used `POST /products`.

## Evidence

### Figure 1 – Product creation sequence

The diagram uses a sample product to show the six messages in a successful request. The product name in my Swagger run was different, but the calls and response status followed the same sequence.

![POST request through the controller, service and repository](docs/diagrams/post-sequence.svg)

[Open the sequence diagram source](docs/diagrams/post-sequence.puml)

### Figure 2 – Product class diagram

The diagram shows the product hierarchy and how the service depends on the repository interface.

![Product classes, inheritance and repository dependencies](docs/diagrams/class-diagram.svg)

[Open the class diagram source](docs/diagrams/class-diagram.puml)

### Figure 3 – Swagger endpoint summaries

I used `@Operation` to describe each endpoint and `@Tag` to group the 11 operations under Products, Greetings and Customers.

![Swagger showing all 11 endpoint summaries](docs/images/swagger-summaries.jpeg)

### Figure 4 – Finding a product by ID

Swagger documents two outcomes for `GET /products/{id}`. An existing ID returns `200 OK` with the product. A missing ID returns `404 Not Found` with a structured error. The screenshot shows the documented examples.

![GET by ID documentation with 200 and 404 examples](docs/images/swagger-get-by-id.jpeg)

### Figure 5 – Creating a product in Swagger

I sent a price of `19.99` and a file size of `5.5` MB. The server returned `201 Created` with ID `3` and the product details I had entered.

![Live POST response showing 201 Created and product ID 3](docs/images/swagger-post-201.jpeg)

## Testing and verification

In Tutorial 8, Maven reported **25 tests passed**, with no failures, errors or skipped tests.

| Test class | Tests passed |
| --- | ---: |
| `DigitalProductTest` | 10 |
| `ProductServiceTest` | 9 |
| `ProductControllerTest` | 2 |
| `InMemoryProductRepositoryTest` | 3 |
| `ProductsApiApplicationTests` | 1 |
| **Total** | **25** |

When I ran `ProductServiceTest` separately in IntelliJ, it covered 100% of the methods and lines in `ProductService`. The [testing notes](TESTING-NOTES.md) contain the earlier test results.

For Tutorial 9, I ran `.\mvnw.cmd clean install`. The first build failed because an extra `>` in the project version became part of the JAR filename. I corrected the version in `pom.xml` to `0.0.1-SNAPSHOT` and Maven reported **BUILD SUCCESS**.

When the application failed to start, the console showed that port 8080 was already in use. After resolving the conflict, I checked the updated endpoint summaries, reviewed the GET documentation and sent the POST request shown in Figure 5.

## Coursework self-audit

| Outcome | Status | Evidence and remaining checks |
| --- | --- | --- |
| LO1 – Object-oriented programming | Done | `Product` validates its private price field. `DigitalProduct` and `PhysicalProduct` extend it and implement `Discountable`. In `ProductService.getAllSummaries()`, each product supplies its own summary through a `Product` reference. See Figure 2. |
| LO2 – REST API development | Not sure | `ProductControllerTest` covers successful and missing product lookups. Figure 5 confirms a live 201 response. I still need to check the second POST route and the remaining responses against the assessment brief. |
| LO3 – Architecture and testing | Done | The layer audit covers checks A–G. `ProductServiceTest` uses Mockito and `ProductControllerTest` uses `@WebMvcTest`. The [testing notes](TESTING-NOTES.md) record the test evidence. |
| LO4 – Design and evaluation | Not sure | The rationale explains the storage trade-off. I still need to check the sustainability and ethics discussion against Lecture 10 and the assessment brief. |
| LO5 – Documentation and professional practice | Not sure | Figures 1–5 and my [AI-use record](docs/AI-USE.md) document the work. I still need to check the peer feedback, commit history and links on GitHub. |

## Personal reflection

The most useful part of drawing the sequence diagram was working out where the product ID comes from. I had to follow the call from `createDigitalProduct()` to `addProduct()` and then to `save()`. Seeing ID `3` in the Swagger response helped me connect those steps to what the client actually receives.

I also learned to check the generated API documentation when Swagger looks out of date. When the summaries were missing, I looked at `/v3/api-docs` and found that the descriptions were missing there too. That gave me a better starting point for troubleshooting than refreshing the browser again.

## Still to do

1. **25 December 2026** – Ask a classmate to trace the six messages in my sequence diagram and review the rationale. Record their feedback and revise the diagram or text where needed.
2. **26 December 2026** – Review Lecture 10 and check the sustainability and ethics requirements for my report. Ask my tutor the question below.
3. **27 December 2026** – Verify the remaining endpoint responses against the assessment brief, then check that the diagrams, screenshots and supporting files open on GitHub.

**Question for my tutor**

When I compare in-memory storage with a database, should I include measurements of resource use, or is a reasoned comparison enough for the sustainability section?
