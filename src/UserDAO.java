import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO implements GenericDAO<User> {
    private String errorMessage;

    public String getErrorMessage() { return this.errorMessage; }

    @Override
    public boolean insert(User user) {
        String sql = "INSERT INTO users (username, password, full_name, role, balance) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            fillStatement(stmt, user);
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) user.setId(keys.getInt(1));
            }
            return true;
        } catch (SQLException e) {
            this.errorMessage = e.getMessage();
            return false;
        }
    }

    @Override
    public User findById(int id) {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement("SELECT * FROM users WHERE id = ?")) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapResult(rs) : null;
            }
        } catch (SQLException e) {
            this.errorMessage = e.getMessage();
            return null;
        }
    }

    public User login(String username, String password) {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement("SELECT * FROM users WHERE username = ? AND password = ?")) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapResult(rs) : null;
            }
        } catch (SQLException e) {
            this.errorMessage = e.getMessage();
            return null;
        }
    }

    @Override
    public List<User> findAll() {
        List<User> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement("SELECT * FROM users ORDER BY id");
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) list.add(mapResult(rs));
        } catch (SQLException e) {
            this.errorMessage = e.getMessage();
        }
        return list;
    }

    @Override
    public boolean update(User user) {
        String sql = "UPDATE users SET username = ?, password = ?, full_name = ?, role = ?, balance = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            fillStatement(stmt, user);
            stmt.setInt(6, user.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            this.errorMessage = e.getMessage();
            return false;
        }
    }

    @Override
    public boolean delete(int id) {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement("DELETE FROM users WHERE id = ?")) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            this.errorMessage = e.getMessage();
            return false;
        }
    }

    private void fillStatement(PreparedStatement stmt, User user) throws SQLException {
        stmt.setString(1, user.getUsername());
        stmt.setString(2, user.getPassword());
        stmt.setString(3, user.getFullName());
        stmt.setString(4, user.getRole());
        stmt.setDouble(5, user instanceof Customer ? ((Customer) user).getBalance() : 0);
    }

    private User mapResult(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String u = rs.getString("username"), p = rs.getString("password"), n = rs.getString("full_name");
        return "ADMIN".equals(rs.getString("role"))
                ? new Admin(id, u, p, n)
                : new Customer(id, u, p, n, rs.getDouble("balance"));
    }

    public boolean deductBalance(Connection conn, int userId, double amount) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(
                "UPDATE users SET balance = balance - ? WHERE id = ? AND role = 'CUSTOMER' AND balance >= ?")) {
            stmt.setDouble(1, amount);
            stmt.setInt(2, userId);
            stmt.setDouble(3, amount);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean addBalance(Connection conn, int userId, double amount) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(
                "UPDATE users SET balance = balance + ? WHERE id = ? AND role = 'CUSTOMER'")) {
            stmt.setDouble(1, amount);
            stmt.setInt(2, userId);
            return stmt.executeUpdate() > 0;
        }
    }

    public double getBalance(Connection conn, int userId) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(
                "SELECT balance FROM users WHERE id = ? AND role = 'CUSTOMER'")) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getDouble("balance") : -1;
            }
        }
    }

    public boolean usernameExists(String username) {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement("SELECT 1 FROM users WHERE username = ?")) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) { return rs.next(); }
        } catch (SQLException e) {
            this.errorMessage = e.getMessage();
            return false;
        }
    }
}
