package shop.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import shop.ApplicationConfig;
import shop.model.Customer;
import shop.model.Order;
import shop.model.Product;
import shop.repository.InMemoryProductRepository;
import shop.repository.ProductRepository;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderServiceTest {

    private ApplicationConfig config;

    @BeforeEach
    void setUp() {
        // Создаем тестовую конфигурацию прямо в памяти
        Properties props = new Properties();
        props.setProperty("app.environment", "test");
        props.setProperty("max.order.quantity", "10"); // Лимит 10, чтобы старые тесты проходили
        config = new ApplicationConfig(props);
    }

    @Test
    void createOrderSuccessfully() {
        ProductRepository repository = new InMemoryProductRepository();
        Product product = new Product(1, "Ноутбук", 2500.0, 5);
        repository.save(product);

        Customer customer = new Customer(1, "Анна");
        OrderService orderService = new OrderService(repository, config); // Передаем config

        Order order = orderService.createOrder(1, customer, 1, 2);

        assertNotNull(order);
        assertEquals(2, order.getQuantity());
        assertEquals(5000.0, order.getTotalPrice());
        assertEquals(3, product.getStockQuantity());
    }

    @Test
    void cannotCreateOrderWithInvalidQuantity() {
        ProductRepository repository = new InMemoryProductRepository();
        Product product = new Product(1, "Ноутбук", 2500.0, 5);
        repository.save(product);

        Customer customer = new Customer(1, "Анна");
        OrderService orderService = new OrderService(repository, config); // Передаем config

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.createOrder(1, customer, 1, 0)
        );
    }

    @Test
    void cannotCreateOrderWhenStockIsInsufficient() {
        ProductRepository repository = new InMemoryProductRepository();
        Product product = new Product(1, "Ноутбук", 2500.0, 5);
        repository.save(product);

        Customer customer = new Customer(1, "Анна");
        OrderService orderService = new OrderService(repository, config); // Передаем config

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> orderService.createOrder(1, customer, 1, 10)
        );

        assertEquals("Недостаточное кол-во товара на складе.", exception.getMessage());
        assertEquals(5, product.getStockQuantity());
    }

    @Test
    void testGetPriceWithDiscountValidDiscount() {
        Product product = new Product(1, "Ноутбук", 1000.0, 10);
        double finalPrice = product.getPriceWithDiscount(20.0);
        assertEquals(800.0, finalPrice, 0.01);
    }

    @Test
    void testGetPriceWithDiscountInvalidDiscount() {
        Product product = new Product(1, "Ноутбук", 1000.0, 10);
        assertThrows(IllegalArgumentException.class, () -> {
            product.getPriceWithDiscount(1000.0);
        });
    }
}