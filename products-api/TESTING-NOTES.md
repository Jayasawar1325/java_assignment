# Testing Notes — Tutorial 8

DigitalProductTest identified missing negative price validation, while InMemoryProductRepositoryTest checks product storage and deletion and ProductControllerTest verifies HTTP 200 and 404 responses.

ProductServiceTest uses Mockito to mock ProductRepository, allowing business logic to be tested independently without starting a server or using real storage.

IntelliJ coverage showed 100% line and method coverage for ProductService during its individual test run, while the earlier full-suite coverage report showed that some PhysicalProduct methods remain untested.