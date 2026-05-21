package shelftrack.service;

import java.util.List;
import shelftrack.model.Category;
import shelftrack.repository.CategoryRepository;
import shelftrack.repository.ProductRepository;
import shelftrack.service.exception.DeleteRestrictedException;
import shelftrack.service.exception.EntityNotFoundException;
import shelftrack.service.exception.ValidationException;

public class CategoryService {

    private static final String CATEGORY_NAME_REQUIRED = "Назва категорії є обов’язковою";
    private static final String CATEGORY_HAS_PRODUCTS = "Категорія має пов’язані товари";
    private static final String RECORD_NOT_FOUND = "Запис не знайдено";

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryService(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    public Category createCategory(Category category) {
        validateCategory(category);
        return categoryRepository.save(category);
    }

    public Category updateCategory(Category category) {
        validateCategory(category);
        requireExistingCategory(category.getId());

        if (!categoryRepository.update(category)) {
            throw new EntityNotFoundException(RECORD_NOT_FOUND);
        }
        return category;
    }

    public void deleteCategory(int categoryId) {
        requireExistingCategory(categoryId);

        if (!productRepository.findByCategoryId(categoryId).isEmpty()) {
            throw new DeleteRestrictedException(CATEGORY_HAS_PRODUCTS);
        }

        if (!categoryRepository.deleteById(categoryId)) {
            throw new EntityNotFoundException(RECORD_NOT_FOUND);
        }
    }

    public Category getCategoryById(int categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new EntityNotFoundException(RECORD_NOT_FOUND));
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    private void validateCategory(Category category) {
        if (category == null || isBlank(category.getName())) {
            throw new ValidationException(CATEGORY_NAME_REQUIRED);
        }
    }

    private void requireExistingCategory(Integer categoryId) {
        if (categoryId == null || categoryRepository.findById(categoryId).isEmpty()) {
            throw new EntityNotFoundException(RECORD_NOT_FOUND);
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
