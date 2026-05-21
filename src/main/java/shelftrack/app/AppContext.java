package shelftrack.app;

import shelftrack.repository.CategoryRepository;
import shelftrack.repository.ProductRepository;
import shelftrack.repository.StockOperationRepository;
import shelftrack.repository.SupplierRepository;
import shelftrack.repository.sqlite.SqliteCategoryRepository;
import shelftrack.repository.sqlite.SqliteProductRepository;
import shelftrack.repository.sqlite.SqliteStockOperationRepository;
import shelftrack.repository.sqlite.SqliteSupplierRepository;
import shelftrack.service.CategoryService;
import shelftrack.service.ProductService;
import shelftrack.service.StockOperationService;
import shelftrack.service.SupplierService;

public class AppContext {

    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final StockOperationRepository stockOperationRepository;
    private final CategoryService categoryService;
    private final SupplierService supplierService;
    private final StockOperationService stockOperationService;
    private final ProductService productService;

    public AppContext() {
        this.categoryRepository = new SqliteCategoryRepository();
        this.supplierRepository = new SqliteSupplierRepository();
        this.productRepository = new SqliteProductRepository();
        this.stockOperationRepository = new SqliteStockOperationRepository();
        this.categoryService = new CategoryService(categoryRepository, productRepository);
        this.supplierService = new SupplierService(supplierRepository, productRepository);
        this.stockOperationService = new StockOperationService(stockOperationRepository);
        this.productService = new ProductService(
                productRepository,
                categoryRepository,
                supplierRepository,
                stockOperationRepository,
                stockOperationService
        );
    }

    public CategoryRepository getCategoryRepository() {
        return categoryRepository;
    }

    public SupplierRepository getSupplierRepository() {
        return supplierRepository;
    }

    public ProductRepository getProductRepository() {
        return productRepository;
    }

    public StockOperationRepository getStockOperationRepository() {
        return stockOperationRepository;
    }

    public CategoryService getCategoryService() {
        return categoryService;
    }

    public SupplierService getSupplierService() {
        return supplierService;
    }

    public StockOperationService getStockOperationService() {
        return stockOperationService;
    }

    public ProductService getProductService() {
        return productService;
    }
}
