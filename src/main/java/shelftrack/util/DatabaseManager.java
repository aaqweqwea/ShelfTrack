package shelftrack.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseManager {

    private static final String DATABASE_URL = "jdbc:sqlite:warehouse.db";
    private static Connection connection;

    private DatabaseManager() {
    }

    public static synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(DATABASE_URL);
            enableForeignKeys(connection);
        }
        return connection;
    }

    public static void initializeDatabase() {
        try {
            createTables();
        } catch (SQLException exception) {
            throw new IllegalStateException("Помилка ініціалізації бази даних", exception);
        }
    }

    private static void enableForeignKeys(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }
    }

    private static void createTables() throws SQLException {
        try (Statement statement = getConnection().createStatement()) {
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS categories (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        name TEXT NOT NULL UNIQUE,
                        description TEXT
                    )
                    """);

            statement.execute("""
                    CREATE TABLE IF NOT EXISTS suppliers (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        first_name TEXT NOT NULL,
                        last_name TEXT NOT NULL,
                        company_name TEXT,
                        phone TEXT,
                        email TEXT,
                        note TEXT
                    )
                    """);

            statement.execute("""
                    CREATE TABLE IF NOT EXISTS products (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        category_id INTEGER NOT NULL,
                        supplier_id INTEGER,
                        name TEXT NOT NULL,
                        brand TEXT,
                        price REAL NOT NULL CHECK(price >= 0),
                        quantity INTEGER NOT NULL CHECK(quantity >= 0),
                        description TEXT,
                        FOREIGN KEY(category_id) REFERENCES categories(id),
                        FOREIGN KEY(supplier_id) REFERENCES suppliers(id)
                    )
                    """);

            statement.execute("""
                    CREATE TABLE IF NOT EXISTS stock_operations (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        product_id INTEGER NOT NULL,
                        change_value INTEGER NOT NULL,
                        reason TEXT,
                        operation_date TEXT NOT NULL,
                        FOREIGN KEY(product_id) REFERENCES products(id)
                    )
                    """);
        }
    }
}
