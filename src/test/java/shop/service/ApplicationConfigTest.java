package shop;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ApplicationConfigTest {

    @Test
    void shouldLoadValidConfig() {
        ApplicationConfig config = new ApplicationConfig("config/dev.properties");
        assertEquals("dev", config.getEnvironment());
        assertEquals(5, config.getMaxOrderQuantity());
    }

    @Test
    void shouldThrowExceptionIfFileNotFound() {
        assertThrows(IllegalArgumentException.class, () -> {
            new ApplicationConfig("config/non_existent.properties");
        });
    }
}