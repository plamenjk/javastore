package model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDateTime;

public class ProductTest {
    @Test
    public void testGetSellingPriceNoDiscount() {
        Product p = new Product("test1", "Test Product", 10.0, "food", LocalDateTime.now().plusDays(5), 100);
        assertEquals(12.0, p.getSellingPrice(), 0.01);
    }
    // ... additional tests ...
}
