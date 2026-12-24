package uk.ac.westminster.products_api;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DigitalProductTest {
    private final DigitalProduct ebook =
            new DigitalProduct(1L, "E-book", 9.99, "/dl/1", 4.2);

    @Test
    void shouldUpdatePriceWhenValid() {
        double newPrice = 7.49;

        ebook.setPrice(newPrice);

        assertEquals(7.49, ebook.getPrice(), 0.001);
    }

    @Test
    void shouldRejectNegativePrice() {
        double invalidPrice = -0.01;

        assertThrows(IllegalArgumentException.class,
                () -> ebook.setPrice(invalidPrice));

        assertEquals(9.99, ebook.getPrice(), 0.001);
    }

    @Test
    void shouldAcceptZeroPrice() {
        ebook.setPrice(0.0);

        assertEquals(0.0, ebook.getPrice(), 0.001);
    }

    @Test
    void shouldRejectNegativePriceWhenCreated() {
        assertThrows(IllegalArgumentException.class,
                () -> new DigitalProduct(1L, "Book", -0.01, "/dl/1", 4.2));
    }

    @Test
    void shouldReducePriceWhenRateIsTenPercent() {
        ebook.applyDiscount(0.10);

        assertEquals(8.991, ebook.getDiscountedPrice(), 0.001);
    }

    @Test
    void shouldKeepPriceWhenRateIsZero() {
        ebook.applyDiscount(0.0);

        assertEquals(9.99, ebook.getDiscountedPrice(), 0.001);
    }

    @Test
    void shouldAcceptRateWhenExactlyTwentyPercent() {
        ebook.applyDiscount(0.20);

        assertEquals(7.992, ebook.getDiscountedPrice(), 0.001);
    }

    @Test
    void shouldRejectRateWhenBelowZero() {
        assertThrows(IllegalArgumentException.class,
                () -> ebook.applyDiscount(-0.01));
    }

    @Test
    void shouldRejectRateWhenAboveTwentyPercent() {
        assertThrows(IllegalArgumentException.class,
                () -> ebook.applyDiscount(0.21));
    }

    @Test
    void shouldKeepPriceWhenDiscountIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> ebook.applyDiscount(0.21));

        assertEquals(9.99, ebook.getDiscountedPrice(), 0.001);
        assertEquals(9.99, ebook.getPrice(), 0.001);
    }
}
