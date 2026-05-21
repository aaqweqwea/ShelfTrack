package shelftrack.service;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import shelftrack.model.Category;
import shelftrack.model.Product;
import shelftrack.model.StockOperation;
import shelftrack.service.exception.ValidationException;
import shelftrack.service.fake.FakeCategoryRepository;
import shelftrack.service.fake.FakeProductRepository;
import shelftrack.service.fake.FakeStockOperationRepository;
import shelftrack.service.fake.FakeSupplierRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProductServiceTest {

    private FakeCategoryRepository categoryRepository;
    private FakeProductRepository productRepository;
    private FakeSupplierRepository supplierRepository;
    private FakeStockOperationRepository stockOperationRepository;
    private ProductService productService;
    private StockOperationService stockOperationService;
    private Category savedCategory;

    @BeforeEach
    void setUp() {
        categoryRepository = new FakeCategoryRepository();
        productRepository = new FakeProductRepository();
        supplierRepository = new FakeSupplierRepository();
        stockOperationRepository = new FakeStockOperationRepository();
        stockOperationService = new StockOperationService(stockOperationRepository);
        productService = new ProductService(
                productRepository,
                categoryRepository,
                supplierRepository,
                stockOperationRepository,
                stockOperationService
        );
        savedCategory = categoryRepository.save(new Category(null, "Аксесуари", null));
    }

    @Test
    void shouldCreateProductSuccessfully() {
        Product product = new Product(null, savedCategory.getId(), null, "Миша", "Logitech", 950, 12, "Бездротова");

        Product savedProduct = productService.createProduct(product);

        assertNotNull(savedProduct.getId());
        assertEquals("Миша", savedProduct.getName());
    }

    @Test
    void shouldRejectBlankProductName() {
        Product product = new Product(null, savedCategory.getId(), null, " ", "Logitech", 950, 12, null);

        ValidationException exception = assertThrows(ValidationException.class,
                () -> productService.createProduct(product));

        assertEquals("Назва товару є обов’язковою", exception.getMessage());
    }

    @Test
    void shouldRejectNegativePrice() {
        Product product = new Product(null, savedCategory.getId(), null, "Клавіатура", "A4Tech", -1, 5, null);

        ValidationException exception = assertThrows(ValidationException.class,
                () -> productService.createProduct(product));

        assertEquals("Ціна не може бути від’ємною", exception.getMessage());
    }

    @Test
    void shouldRejectNegativeQuantity() {
        Product product = new Product(null, savedCategory.getId(), null, "Клавіатура", "A4Tech", 1000, -5, null);

        ValidationException exception = assertThrows(ValidationException.class,
                () -> productService.createProduct(product));

        assertEquals("Кількість не може бути від’ємною", exception.getMessage());
    }

    @Test
    void shouldChangeQuantityAndCreateOperation() {
        Product savedProduct = productService.createProduct(
                new Product(null, savedCategory.getId(), null, "Монітор", "Dell", 8500, 3, null)
        );

        Product updatedProduct = productService.changeQuantity(savedProduct.getId(), 8, "Надходження");
        List<StockOperation> operations = stockOperationService.getOperationsByProduct(savedProduct.getId());

        assertEquals(8, updatedProduct.getQuantity());
        assertEquals(1, operations.size());
        assertEquals(5, operations.getFirst().getChangeValue());
        assertEquals("Надходження", operations.getFirst().getReason());
        assertNotNull(operations.getFirst().getOperationDate());
    }

    @Test
    void shouldSearchProductsByKeyword() {
        productService.createProduct(new Product(null, savedCategory.getId(), null, "SSD 1TB", "Kingston", 3200, 7, "NVMe"));
        productService.createProduct(new Product(null, savedCategory.getId(), null, "Кабель HDMI", "Ugreen", 300, 20, "2 метри"));

        List<Product> results = productService.searchProducts("ssd");

        assertEquals(1, results.size());
        assertEquals("SSD 1TB", results.getFirst().getName());
    }

    @Test
    void shouldSortProductsByName() {
        productService.createProduct(new Product(null, savedCategory.getId(), null, "Монітор", "Dell", 8500, 3, null));
        productService.createProduct(new Product(null, savedCategory.getId(), null, "Адаптер", "Baseus", 650, 10, null));
        productService.createProduct(new Product(null, savedCategory.getId(), null, "Клавіатура", "Logitech", 2100, 4, null));

        List<Product> sortedProducts = productService.sortByName();

        assertEquals("Адаптер", sortedProducts.get(0).getName());
        assertEquals("Клавіатура", sortedProducts.get(1).getName());
        assertEquals("Монітор", sortedProducts.get(2).getName());
    }

    @Test
    void shouldSortProductsByBrand() {
        productService.createProduct(new Product(null, savedCategory.getId(), null, "Товар C", "Zeta", 1200, 3, null));
        productService.createProduct(new Product(null, savedCategory.getId(), null, "Товар A", "Apple", 5400, 2, null));
        productService.createProduct(new Product(null, savedCategory.getId(), null, "Товар B", "Dell", 3100, 5, null));

        List<Product> sortedProducts = productService.sortByBrand();

        assertEquals("Apple", sortedProducts.get(0).getBrand());
        assertEquals("Dell", sortedProducts.get(1).getBrand());
        assertEquals("Zeta", sortedProducts.get(2).getBrand());
    }

    @Test
    void shouldSortProductsByPrice() {
        productService.createProduct(new Product(null, savedCategory.getId(), null, "Товар A", "Brand A", 1200, 4, null));
        productService.createProduct(new Product(null, savedCategory.getId(), null, "Товар B", "Brand B", 800, 6, null));
        productService.createProduct(new Product(null, savedCategory.getId(), null, "Товар C", "Brand C", 1500, 2, null));

        List<Product> sortedProducts = productService.sortByPrice();

        assertEquals("Товар B", sortedProducts.get(0).getName());
        assertEquals("Товар A", sortedProducts.get(1).getName());
        assertEquals("Товар C", sortedProducts.get(2).getName());
    }
}
