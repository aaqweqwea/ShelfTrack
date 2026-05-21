package shelftrack.service.fake;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import shelftrack.model.Category;
import shelftrack.repository.CategoryRepository;

public class FakeCategoryRepository implements CategoryRepository {

    private final Map<Integer, Category> storage = new LinkedHashMap<>();
    private int nextId = 1;

    @Override
    public Category save(Category category) {
        Category storedCategory = copy(category);
        storedCategory.setId(nextId++);
        storage.put(storedCategory.getId(), storedCategory);
        return copy(storedCategory);
    }

    @Override
    public boolean update(Category category) {
        if (category.getId() == null || !storage.containsKey(category.getId())) {
            return false;
        }
        storage.put(category.getId(), copy(category));
        return true;
    }

    @Override
    public boolean deleteById(int id) {
        return storage.remove(id) != null;
    }

    @Override
    public Optional<Category> findById(int id) {
        return Optional.ofNullable(storage.get(id)).map(this::copy);
    }

    @Override
    public List<Category> findAll() {
        return storage.values().stream().map(this::copy).toList();
    }

    private Category copy(Category category) {
        return new Category(category.getId(), category.getName(), category.getDescription());
    }
}
