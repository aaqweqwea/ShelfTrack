package shelftrack.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import shelftrack.model.Category;
import shelftrack.model.Product;
import shelftrack.service.exception.DeleteRestrictedException;
import shelftrack.service.exception.ValidationException;
import shelftrack.service.fake.FakeCategoryRepository;
import shelftrack.service.fake.FakeProductRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CategoryServiceTest {

    private FakeCategoryRepository categoryRepository;
    private FakeProductRepository productRepository;
    private CategoryService categoryService;

    @BeforeEach
    void setUp() {
        categoryRepository = new FakeCategoryRepository();
        productRepository = new FakeProductRepository();
        categoryService = new CategoryService(categoryRepository, productRepository);
    }

    @Test
    void shouldCreateCategorySuccessfully() {
        Category category = new Category(null, "Ноутбуки", "Мобільна техніка");

        Category savedCategory = categoryService.createCategory(category);

        assertNotNull(savedCategory.getId());
        assertEquals("Ноутбуки", savedCategory.getName());
    }

    @Test
    void shouldRejectBlankCategoryName() {
        Category category = new Category(null, "   ", "Опис");

        ValidationException exception = assertThrows(ValidationException.class,
                () -> categoryService.createCategory(category));

        assertEquals("Назва категорії є обов’язковою", exception.getMessage());
    }

    @Test
    void shouldRestrictCategoryDeletionWhenProductsExist() {
        Category category = categoryService.createCategory(new Category(null, "Смартфони", null));
        productRepository.save(new Product(null, category.getId(), null, "Pixel", "Google", 20000, 4, null));

        DeleteRestrictedException exception = assertThrows(DeleteRestrictedException.class,
                () -> categoryService.deleteCategory(category.getId()));

        assertEquals("Категорія має пов’язані товари", exception.getMessage());
    }
}
