package shelftrack.repository.sqlite;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import shelftrack.model.Product;
import shelftrack.repository.ProductRepository;

public class SqliteProductRepository extends AbstractSqliteRepository implements ProductRepository {

    @Override
    public Product save(Product product) {
        String sql = """
                INSERT INTO products(category_id, supplier_id, name, brand, price, quantity, description)
                VALUES(?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement statement = getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            fillStatement(statement, product);
            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    product.setId(generatedKeys.getInt(1));
                }
            }
            return product;
        } catch (SQLException exception) {
            throw new IllegalStateException("Помилка збереження товару", exception);
        }
    }

    @Override
    public boolean update(Product product) {
        String sql = """
                UPDATE products
                SET category_id = ?, supplier_id = ?, name = ?, brand = ?, price = ?, quantity = ?, description = ?
                WHERE id = ?
                """;

        try (PreparedStatement statement = getConnection().prepareStatement(sql)) {
            fillStatement(statement, product);
            statement.setInt(8, product.getId());
            return statement.executeUpdate() > 0;
        } catch (SQLException exception) {
            throw new IllegalStateException("Помилка оновлення товару", exception);
        }
    }

    @Override
    public boolean deleteById(int id) {
        String sql = "DELETE FROM products WHERE id = ?";

        try (PreparedStatement statement = getConnection().prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException exception) {
            throw new IllegalStateException("Помилка видалення товару", exception);
        }
    }

    @Override
    public Optional<Product> findById(int id) {
        String sql = """
                SELECT id, category_id, supplier_id, name, brand, price, quantity, description
                FROM products
                WHERE id = ?
                """;

        try (PreparedStatement statement = getConnection().prepareStatement(sql)) {
            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapRow(resultSet));
                }
            }
            return Optional.empty();
        } catch (SQLException exception) {
            throw new IllegalStateException("Помилка пошуку товару", exception);
        }
    }

    @Override
    public List<Product> findAll() {
        return findByQuery("""
                SELECT id, category_id, supplier_id, name, brand, price, quantity, description
                FROM products
                ORDER BY id
                """);
    }

    @Override
    public List<Product> findByCategoryId(int categoryId) {
        String sql = """
                SELECT id, category_id, supplier_id, name, brand, price, quantity, description
                FROM products
                WHERE category_id = ?
                ORDER BY name
                """;

        try (PreparedStatement statement = getConnection().prepareStatement(sql)) {
            statement.setInt(1, categoryId);
            return executeListQuery(statement);
        } catch (SQLException exception) {
            throw new IllegalStateException("Помилка пошуку товарів за категорією", exception);
        }
    }

    @Override
    public List<Product> findBySupplierId(int supplierId) {
        String sql = """
                SELECT id, category_id, supplier_id, name, brand, price, quantity, description
                FROM products
                WHERE supplier_id = ?
                ORDER BY name
                """;

        try (PreparedStatement statement = getConnection().prepareStatement(sql)) {
            statement.setInt(1, supplierId);
            return executeListQuery(statement);
        } catch (SQLException exception) {
            throw new IllegalStateException("Помилка пошуку товарів за постачальником", exception);
        }
    }

    @Override
    public List<Product> searchByKeyword(String keyword) {
        String sql = """
                SELECT id, category_id, supplier_id, name, brand, price, quantity, description
                FROM products
                WHERE lower(name) LIKE lower(?) OR lower(COALESCE(brand, '')) LIKE lower(?) OR lower(COALESCE(description, '')) LIKE lower(?)
                ORDER BY name
                """;

        try (PreparedStatement statement = getConnection().prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            statement.setString(1, pattern);
            statement.setString(2, pattern);
            statement.setString(3, pattern);
            return executeListQuery(statement);
        } catch (SQLException exception) {
            throw new IllegalStateException("Помилка пошуку товарів", exception);
        }
    }

    @Override
    public List<Product> findAllSortedByName() {
        return findByQuery("""
                SELECT id, category_id, supplier_id, name, brand, price, quantity, description
                FROM products
                ORDER BY name
                """);
    }

    @Override
    public List<Product> findAllSortedByBrand() {
        return findByQuery("""
                SELECT id, category_id, supplier_id, name, brand, price, quantity, description
                FROM products
                ORDER BY brand, name
                """);
    }

    @Override
    public List<Product> findAllSortedByPrice() {
        return findByQuery("""
                SELECT id, category_id, supplier_id, name, brand, price, quantity, description
                FROM products
                ORDER BY price, name
                """);
    }

    private void fillStatement(PreparedStatement statement, Product product) throws SQLException {
        statement.setInt(1, product.getCategoryId());
        if (product.getSupplierId() == null) {
            statement.setNull(2, java.sql.Types.INTEGER);
        } else {
            statement.setInt(2, product.getSupplierId());
        }
        statement.setString(3, product.getName());
        statement.setString(4, product.getBrand());
        statement.setDouble(5, product.getPrice());
        statement.setInt(6, product.getQuantity());
        statement.setString(7, product.getDescription());
    }

    private List<Product> findByQuery(String sql) {
        try (PreparedStatement statement = getConnection().prepareStatement(sql)) {
            return executeListQuery(statement);
        } catch (SQLException exception) {
            throw new IllegalStateException("Помилка завантаження товарів", exception);
        }
    }

    private List<Product> executeListQuery(PreparedStatement statement) throws SQLException {
        List<Product> products = new ArrayList<>();

        try (ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                products.add(mapRow(resultSet));
            }
        }
        return products;
    }

    private Product mapRow(ResultSet resultSet) throws SQLException {
        Integer supplierId = resultSet.getObject("supplier_id", Integer.class);
        return new Product(
                resultSet.getInt("id"),
                resultSet.getInt("category_id"),
                supplierId,
                resultSet.getString("name"),
                resultSet.getString("brand"),
                resultSet.getDouble("price"),
                resultSet.getInt("quantity"),
                resultSet.getString("description")
        );
    }
}
