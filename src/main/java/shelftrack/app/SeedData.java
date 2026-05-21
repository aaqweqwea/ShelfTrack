package shelftrack.app;

import shelftrack.model.Category;
import shelftrack.model.Product;
import shelftrack.model.Supplier;
import shelftrack.service.CategoryService;
import shelftrack.service.ProductService;
import shelftrack.service.SupplierService;

public final class SeedData {

    private SeedData() {
    }

    public static void populateIfNeeded(AppContext appContext) {
        if (!appContext.getCategoryService().getAllCategories().isEmpty()
                || !appContext.getSupplierService().getAllSuppliers().isEmpty()
                || !appContext.getProductService().getAllProducts().isEmpty()) {
            return;
        }

        CategoryService categoryService = appContext.getCategoryService();
        SupplierService supplierService = appContext.getSupplierService();
        ProductService productService = appContext.getProductService();

        Category laptops = categoryService.createCategory(new Category(null, "Ноутбуки", "Портативна комп’ютерна техніка"));
        Category accessories = categoryService.createCategory(new Category(null, "Аксесуари", "Додаткове обладнання"));
        Category monitors = categoryService.createCategory(new Category(null, "Монітори", "Екрани та дисплеї"));

        Supplier supplierOne = supplierService.createSupplier(
                new Supplier(null, "Ірина", "Коваль", "TechSupply", "+380501112233", "office@techsupply.ua", "Основний постачальник")
        );
        Supplier supplierTwo = supplierService.createSupplier(
                new Supplier(null, "Олег", "Марченко", "Digital Trade", "+380671234567", "sales@digitaltrade.ua", "Періодичні поставки")
        );

        productService.createProduct(new Product(
                null,
                laptops.getId(),
                supplierOne.getId(),
                "ThinkPad E14",
                "Lenovo",
                32999.0,
                8,
                "Офісна модель"
        ));
        productService.createProduct(new Product(
                null,
                accessories.getId(),
                supplierTwo.getId(),
                "MX Master 3S",
                "Logitech",
                4299.0,
                15,
                "Бездротова миша"
        ));
        productService.createProduct(new Product(
                null,
                monitors.getId(),
                supplierOne.getId(),
                "UltraWide 34",
                "LG",
                18999.0,
                5,
                "Широкоформатний дисплей"
        ));
    }
}
