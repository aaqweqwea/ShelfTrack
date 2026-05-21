package shelftrack.repository.sqlite;

import java.sql.Connection;
import java.sql.SQLException;
import shelftrack.util.DatabaseManager;

public abstract class AbstractSqliteRepository {

    protected Connection getConnection() throws SQLException {
        return DatabaseManager.getConnection();
    }
}
