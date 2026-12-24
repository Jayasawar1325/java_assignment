package uk.ac.westminster.products_api;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.ac.westminster.products_api.exception.ProductNotFoundException;
import uk.ac.westminster.products_api.repository.ProductRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {
    @Mock
    private ProductRepository repository;

    @InjectMocks
    private ProductService service;

    private final Product ebook =
            new DigitalProduct(1L, "E-book", 9.99, "/dl/1", 4.2);
    private final Product monitor =
            new PhysicalProduct(2L, "Monitor", 249.99, 5.4, "60x40");

    @Test
    void shouldReturnAllProducts() {
        when(repository.findAll()).thenReturn(List.of(ebook, monitor));

        List<Product> result = service.findAll();

        assertEquals(2, result.size());
        assertEquals("E-book", result.get(0).getName());
        assertSame(monitor, result.get(1));
    }

    @Test
    void shouldReturnProductById() {
        when(repository.findById(1L)).thenReturn(Optional.of(ebook));

        Product result = service.findById(1L);

        assertEquals("E-book", result.getName());
        assertEquals(9.99, result.getPrice(), 0.001);
    }

    @Test
    void shouldThrowExceptionWhenProductNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ProductNotFoundException error = assertThrows(
                ProductNotFoundException.class, () -> service.findById(99L));

        assertEquals("Product not found with id: 99", error.getMessage());
        verify(repository).findById(99L);
    }

    @Test
    void shouldSaveNewProduct() {
        Product notes = new DigitalProduct(null, "Course notes", 4.99, "/dl/2", 1.1);
        when(repository.save(notes)).thenReturn(notes);

        Product result = service.addProduct(notes);

        assertEquals("Course notes", result.getName());
        verify(repository).save(notes);
    }

    @Test
    void shouldDeleteProductWhenFound() {
        when(repository.findById(1L)).thenReturn(Optional.of(ebook));

        service.deleteProduct(1L);

        verify(repository).delete(1L);
    }

    @Test
    void shouldNotDeleteWhenProductMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class,
                () -> service.deleteProduct(99L));

        verify(repository, never()).delete(any());
    }

    @Test
    void shouldFindOnlyMatchingNamesWhenSearching() {
        Product unnamed = new DigitalProduct();
        when(repository.findAll()).thenReturn(List.of(ebook, monitor, unnamed));

        List<Product> matches = service.findByName("book");

        assertEquals(List.of(ebook), matches);
    }

    @Test
    void shouldReturnBothSummariesWhenTypesDiffer() {
        when(repository.findAll()).thenReturn(List.of(ebook, monitor));

        List<String> result = service.getAllSummaries();

        assertEquals(List.of("Digital: E-book | Download: /dl/1",
                "Physical: Monitor | Weight: 5.4 kg"), result);
    }

    @Test
    void shouldClearClientIdWhenCreatingDigitalProduct() {
        DigitalProduct notes = new DigitalProduct(55L, "Notes", 4.99, "/dl/2", 1.1);
        when(repository.save(notes)).thenAnswer(call -> {
            assertNull(notes.getId());
            notes.setId(3L);
            return notes;
        });

        Product saved = service.createDigitalProduct(notes);

        assertEquals(3L, saved.getId());
        verify(repository).save(notes);
    }
}
