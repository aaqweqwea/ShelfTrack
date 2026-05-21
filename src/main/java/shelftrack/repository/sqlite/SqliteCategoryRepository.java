package shelftrack.repository.sqlite;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import shelftrack.model.Category;
import shelftrack.repository.CategoryRepository;

public class SqliteCategoryRepository extends AbstractSqliteRepository implements CategoryRepository {

    @Override
    public Category save(Category category) {
        String sql = "INSERT INTO categories(name, description) VALUES(?, ?)";

        try (PreparedStatement statement = getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, category.getName());
            statement.setString(2, category.getDescription());
            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    category.setId(generatedKeys.getInt(1));
                }
            }
            return category;
        } catch (SQLException exception) {
            throw new IllegalStateException("Помилка збереження категорії", exception);
        }
    }

    @Override
    public boolean update(Category category) {
        String sql = "UPDATE categories SET name = ?, description = ? WHERE id = ?";

        try (PreparedStatement statement = getConnection().prepareStatement(sql)) {
            statement.setString(1, category.getName());
            statement.setString(2, category.getDescription());
            statement.setInt(3, category.getId());
            return statement.executeUpdate() > 0;
        } catch (SQLException exception) {
            throw new IllegalStateException("Помилка оновлення категорії", exception);
        }
    }

    @Override
    public boolean deleteById(int id) {
        String sql = "DELETE FROM categories WHERE id = ?";

        try (PreparedStatement statement = getConnection().prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException exception) {
            throw new IllegalStateException("Помилка видалення категорії", exception);
        }
    }

    @Override
    public Optional<Category> findById(int id) {
        String sql = "SELECT id, name, description FROM categories WHERE id = ?";

        try (PreparedStatement statement = getConnection().prepareStatement(sql)) {
            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapRow(resultSet));
                }
            }
            return Optional.empty();
        } catch (SQLException exception) {
            throw new IllegalStateException("Помилка пошуку категорії", exception);
        }
    }

    @Override
    public List<Category> findAll() {
        String sql = "SELECT id, name, description FROM categories ORDER BY name";
        List<Category> categories = new ArrayList<>();

        try (PreparedStatement statement = getConnection().prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                categories.add(mapRow(resultSet));
            }
            return categories;
        } catch (SQLException exception) {
            throw new IllegalStateException("Помилка завантаження категорій", exception);
        }
    }

    private Category mapRow(ResultSet resultSet) throws SQLException {
        return new Category(
                resultSet.getInt("id"),
                resultSet.getString("name"),
                resultSet.getString("description")
        );
    }
}
