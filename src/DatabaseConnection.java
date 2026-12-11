import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// class koneksi JDBC ke MySQL
public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/db_sistokomputer";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
