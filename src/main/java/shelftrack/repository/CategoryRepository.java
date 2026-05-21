package shelftrack.repository;

import java.util.List;
import java.util.Optional;
import shelftrack.model.Category;

public interface CategoryRepository {

    Category save(Category category);

    boolean update(Category category);

    boolean deleteById(int id);

    Optional<Category> findById(int id);

    List<Category> findAll();
}
