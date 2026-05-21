package shelftrack.repository.sqlite;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import shelftrack.model.StockOperation;
import shelftrack.repository.StockOperationRepository;

public class SqliteStockOperationRepository extends AbstractSqliteRepository implements StockOperationRepository {

    @Override
    public StockOperation save(StockOperation stockOperation) {
        String sql = """
                INSERT INTO stock_operations(product_id, change_value, reason, operation_date)
                VALUES(?, ?, ?, ?)
                """;

        try (PreparedStatement statement = getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            fillStatement(statement, stockOperation);
            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    stockOperation.setId(generatedKeys.getInt(1));
                }
            }
            return stockOperation;
        } catch (SQLException exception) {
            throw new IllegalStateException("Помилка збереження складської операції", exception);
        }
    }

    @Override
    public boolean update(StockOperation stockOperation) {
        String sql = """
                UPDATE stock_operations
                SET product_id = ?, change_value = ?, reason = ?, operation_date = ?
                WHERE id = ?
                """;

        try (PreparedStatement statement = getConnection().prepareStatement(sql)) {
            fillStatement(statement, stockOperation);
            statement.setInt(5, stockOperation.getId());
            return statement.executeUpdate() > 0;
        } catch (SQLException exception) {
            throw new IllegalStateException("Помилка оновлення складської операції", exception);
        }
    }

    @Override
    public boolean deleteById(int id) {
        String sql = "DELETE FROM stock_operations WHERE id = ?";

        try (PreparedStatement statement = getConnection().prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException exception) {
            throw new IllegalStateException("Помилка видалення складської операції", exception);
        }
    }

    @Override
    public Optional<StockOperation> findById(int id) {
        String sql = """
                SELECT id, product_id, change_value, reason, operation_date
                FROM stock_operations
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
            throw new IllegalStateException("Помилка пошуку складської операції", exception);
        }
    }

    @Override
    public List<StockOperation> findAll() {
        return findByQuery("""
                SELECT id, product_id, change_value, reason, operation_date
                FROM stock_operations
                ORDER BY operation_date DESC, id DESC
                """);
    }

    @Override
    public List<StockOperation> findByProductId(int productId) {
        String sql = """
                SELECT id, product_id, change_value, reason, operation_date
                FROM stock_operations
                WHERE product_id = ?
                ORDER BY operation_date DESC, id DESC
                """;

        try (PreparedStatement statement = getConnection().prepareStatement(sql)) {
            statement.setInt(1, productId);
            return executeListQuery(statement);
        } catch (SQLException exception) {
            throw new IllegalStateException("Помилка пошуку складських операцій за товаром", exception);
        }
    }

    @Override
    public List<StockOperation> findAllWithProductName() {
        String sql = """
                SELECT so.id, so.product_id, so.change_value, so.reason, so.operation_date, p.name AS product_name
                FROM stock_operations so
                JOIN products p ON p.id = so.product_id
                ORDER BY so.operation_date DESC, so.id DESC
                """;

        List<StockOperation> operations = new ArrayList<>();

        try (PreparedStatement statement = getConnection().prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                operations.add(mapRowWithProductName(resultSet));
            }
            return operations;
        } catch (SQLException exception) {
            throw new IllegalStateException("Помилка завантаження складських операцій", exception);
        }
    }

    private void fillStatement(PreparedStatement statement, StockOperation stockOperation) throws SQLException {
        statement.setInt(1, stockOperation.getProductId());
        statement.setInt(2, stockOperation.getChangeValue());
        statement.setString(3, stockOperation.getReason());
        statement.setString(4, stockOperation.getOperationDate());
    }

    private List<StockOperation> findByQuery(String sql) {
        try (PreparedStatement statement = getConnection().prepareStatement(sql)) {
            return executeListQuery(statement);
        } catch (SQLException exception) {
            throw new IllegalStateException("Помилка завантаження складських операцій", exception);
        }
    }

    private List<StockOperation> executeListQuery(PreparedStatement statement) throws SQLException {
        List<StockOperation> operations = new ArrayList<>();

        try (ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                operations.add(mapRow(resultSet));
            }
        }
        return operations;
    }

    private StockOperation mapRow(ResultSet resultSet) throws SQLException {
        return new StockOperation(
                resultSet.getInt("id"),
                resultSet.getInt("product_id"),
                resultSet.getInt("change_value"),
                resultSet.getString("reason"),
                resultSet.getString("operation_date")
        );
    }

    private StockOperation mapRowWithProductName(ResultSet resultSet) throws SQLException {
        return new StockOperation(
                resultSet.getInt("id"),
                resultSet.getInt("product_id"),
                resultSet.getInt("change_value"),
                resultSet.getString("reason"),
                resultSet.getString("operation_date"),
                resultSet.getString("product_name")
        );
    }
}
