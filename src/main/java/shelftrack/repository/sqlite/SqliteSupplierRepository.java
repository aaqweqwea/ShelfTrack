package shelftrack.repository.sqlite;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import shelftrack.model.Supplier;
import shelftrack.repository.SupplierRepository;

public class SqliteSupplierRepository extends AbstractSqliteRepository implements SupplierRepository {

    @Override
    public Supplier save(Supplier supplier) {
        String sql = """
                INSERT INTO suppliers(first_name, last_name, company_name, phone, email, note)
                VALUES(?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement statement = getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            fillStatement(statement, supplier);
            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    supplier.setId(generatedKeys.getInt(1));
                }
            }
            return supplier;
        } catch (SQLException exception) {
            throw new IllegalStateException("Помилка збереження постачальника", exception);
        }
    }

    @Override
    public boolean update(Supplier supplier) {
        String sql = """
                UPDATE suppliers
                SET first_name = ?, last_name = ?, company_name = ?, phone = ?, email = ?, note = ?
                WHERE id = ?
                """;

        try (PreparedStatement statement = getConnection().prepareStatement(sql)) {
            fillStatement(statement, supplier);
            statement.setInt(7, supplier.getId());
            return statement.executeUpdate() > 0;
        } catch (SQLException exception) {
            throw new IllegalStateException("Помилка оновлення постачальника", exception);
        }
    }

    @Override
    public boolean deleteById(int id) {
        String sql = "DELETE FROM suppliers WHERE id = ?";

        try (PreparedStatement statement = getConnection().prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException exception) {
            throw new IllegalStateException("Помилка видалення постачальника", exception);
        }
    }

    @Override
    public Optional<Supplier> findById(int id) {
        String sql = """
                SELECT id, first_name, last_name, company_name, phone, email, note
                FROM suppliers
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
            throw new IllegalStateException("Помилка пошуку постачальника", exception);
        }
    }

    @Override
    public List<Supplier> findAll() {
        return findByQuery("""
                SELECT id, first_name, last_name, company_name, phone, email, note
                FROM suppliers
                ORDER BY id
                """);
    }

    @Override
    public List<Supplier> searchByKeyword(String keyword) {
        String sql = """
                SELECT id, first_name, last_name, company_name, phone, email, note
                FROM suppliers
                WHERE lower(first_name) LIKE lower(?)
                   OR lower(last_name) LIKE lower(?)
                   OR lower(COALESCE(company_name, '')) LIKE lower(?)
                   OR lower(COALESCE(phone, '')) LIKE lower(?)
                   OR lower(COALESCE(email, '')) LIKE lower(?)
                   OR lower(COALESCE(note, '')) LIKE lower(?)
                ORDER BY last_name, first_name
                """;

        try (PreparedStatement statement = getConnection().prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            for (int index = 1; index <= 6; index++) {
                statement.setString(index, pattern);
            }
            return executeListQuery(statement);
        } catch (SQLException exception) {
            throw new IllegalStateException("Помилка пошуку постачальників", exception);
        }
    }

    @Override
    public List<Supplier> findAllSortedByFirstName() {
        return findByQuery("""
                SELECT id, first_name, last_name, company_name, phone, email, note
                FROM suppliers
                ORDER BY first_name, last_name
                """);
    }

    @Override
    public List<Supplier> findAllSortedByLastName() {
        return findByQuery("""
                SELECT id, first_name, last_name, company_name, phone, email, note
                FROM suppliers
                ORDER BY last_name, first_name
                """);
    }

    private void fillStatement(PreparedStatement statement, Supplier supplier) throws SQLException {
        statement.setString(1, supplier.getFirstName());
        statement.setString(2, supplier.getLastName());
        statement.setString(3, supplier.getCompanyName());
        statement.setString(4, supplier.getPhone());
        statement.setString(5, supplier.getEmail());
        statement.setString(6, supplier.getNote());
    }

    private List<Supplier> findByQuery(String sql) {
        try (PreparedStatement statement = getConnection().prepareStatement(sql)) {
            return executeListQuery(statement);
        } catch (SQLException exception) {
            throw new IllegalStateException("Помилка завантаження постачальників", exception);
        }
    }

    private List<Supplier> executeListQuery(PreparedStatement statement) throws SQLException {
        List<Supplier> suppliers = new ArrayList<>();

        try (ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                suppliers.add(mapRow(resultSet));
            }
        }
        return suppliers;
    }

    private Supplier mapRow(ResultSet resultSet) throws SQLException {
        return new Supplier(
                resultSet.getInt("id"),
                resultSet.getString("first_name"),
                resultSet.getString("last_name"),
                resultSet.getString("company_name"),
                resultSet.getString("phone"),
                resultSet.getString("email"),
                resultSet.getString("note")
        );
    }
}
