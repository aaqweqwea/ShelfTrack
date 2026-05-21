package shelftrack.service;

import java.util.List;
import shelftrack.model.Product;
import shelftrack.model.StockOperation;
import shelftrack.repository.CategoryRepository;
import shelftrack.repository.ProductRepository;
import shelftrack.repository.StockOperationRepository;
import shelftrack.repository.SupplierRepository;
import shelftrack.service.exception.EntityNotFoundException;
import shelftrack.service.exception.ValidationException;

public class ProductService {

    private static final String PRODUCT_NAME_REQUIRED = "Назва товару є обов’язковою";
    private static final String CATEGORY_REQUIRED = "Категорія є обов’язковою";
    private static final String PRICE_NEGATIVE = "Ціна не може бути від’ємною";
    private static final String QUANTITY_NEGATIVE = "Кількість не може бути від’ємною";
    private static final String RECORD_NOT_FOUND = "Запис не знайдено";

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;
    private final StockOperationRepository stockOperationRepository;
    private final StockOperationService stockOperationService;

    public ProductService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            SupplierRepository supplierRepository,
            StockOperationRepository stockOperationRepository
    ) {
        this(productRepository, categoryRepository, supplierRepository, stockOperationRepository,
                new StockOperationService(stockOperationRepository));
    }

    public ProductService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            SupplierRepository supplierRepository,
            StockOperationRepository stockOperationRepository,
            StockOperationService stockOperationService
    ) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.supplierRepository = supplierRepository;
        this.stockOperationRepository = stockOperationRepository;
        this.stockOperationService = stockOperationService;
    }

    public Product createProduct(Product product) {
        validateProduct(product);
        return productRepository.save(product);
    }

    public Product updateProduct(Product product) {
        validateProduct(product);
        requireExistingProduct(product.getId());

        if (!productRepository.update(product)) {
            throw new EntityNotFoundException(RECORD_NOT_FOUND);
        }
        return product;
    }

    public void deleteProduct(int productId) {
        requireExistingProduct(productId);

        for (StockOperation operation : stockOperationRepository.findByProductId(productId)) {
            stockOperationRepository.deleteById(operation.getId());
        }

        if (!productRepository.deleteById(productId)) {
            throw new EntityNotFoundException(RECORD_NOT_FOUND);
        }
    }

    public Product getProductById(int productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new EntityNotFoundException(RECORD_NOT_FOUND));
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product changeQuantity(int productId, int newQuantity, String reason) {
        Product product = getProductById(productId);

        if (newQuantity < 0) {
            throw new ValidationException(QUANTITY_NEGATIVE);
        }

        int difference = newQuantity - product.getQuantity();
        product.setQuantity(newQuantity);

        if (!productRepository.update(product)) {
            throw new EntityNotFoundException(RECORD_NOT_FOUND);
        }

        if (difference != 0) {
            stockOperationService.addOperation(productId, difference, reason);
        }

        return product;
    }

    public List<Product> searchProducts(String keyword) {
        return productRepository.searchByKeyword(normalizeKeyword(keyword));
    }

    public List<Product> sortByName() {
        return productRepository.findAllSortedByName();
    }

    public List<Product> sortByBrand() {
        return productRepository.findAllSortedByBrand();
    }

    public List<Product> sortByPrice() {
        return productRepository.findAllSortedByPrice();
    }

    private void validateProduct(Product product) {
        if (product == null || isBlank(product.getName())) {
            throw new ValidationException(PRODUCT_NAME_REQUIRED);
        }
        if (product.getCategoryId() <= 0) {
            throw new ValidationException(CATEGORY_REQUIRED);
        }
        if (categoryRepository.findById(product.getCategoryId()).isEmpty()) {
            throw new EntityNotFoundException(RECORD_NOT_FOUND);
        }
        if (product.getSupplierId() != null && supplierRepository.findById(product.getSupplierId()).isEmpty()) {
            throw new EntityNotFoundException(RECORD_NOT_FOUND);
        }
        if (product.getPrice() < 0) {
            throw new ValidationException(PRICE_NEGATIVE);
        }
        if (product.getQuantity() < 0) {
            throw new ValidationException(QUANTITY_NEGATIVE);
        }
    }

    private void requireExistingProduct(Integer productId) {
        if (productId == null || productRepository.findById(productId).isEmpty()) {
            throw new EntityNotFoundException(RECORD_NOT_FOUND);
        }
    }

    private String normalizeKeyword(String keyword) {
        return keyword == null ? "" : keyword.trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
