package util;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
public final class DBConnection {
    private DBConnection() {}
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(PropertyReader.jdbcUrl(), PropertyReader.get("db.username"), PropertyReader.get("db.password"));
    }
}
