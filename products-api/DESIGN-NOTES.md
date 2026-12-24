# Design Notes — Tutorial 7

ProductService applies the Dependency Inversion Principle by depending on the ProductRepository interface through constructor injection.

ProductService can now be tested independently using a mock repository without starting the Spring Boot application.

If the application moves to a database, a new implementation of ProductRepository can replace InMemoryProductRepository without changing ProductService or ProductController.