import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CashTransactionDAO implements GenericDAO<CashTransaction> {
    private String errorMessage;

    public CashTransactionDAO() {
        this.errorMessage = null;
    }

    public String getErrorMessage() {
        return this.errorMessage;
    }

    @Override
    public boolean insert(CashTransaction tx) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            insert(conn, tx);
            return true;
        } catch (SQLException e) {
            this.errorMessage = e.getMessage();
            return false;
        }
    }

    // dipakai di dalam transaksi StoreService
    public void insert(Connection conn, CashTransaction tx) throws SQLException {
        if (tx.getCreatedAt() == null) {
            tx.setCreatedAt(LocalDateTime.now());
        }
        String sql = "INSERT INTO cash_transactions (created_at, type, amount, notes) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setTimestamp(1, Timestamp.valueOf(tx.getCreatedAt()));
            stmt.setString(2, tx.getType());
            stmt.setDouble(3, tx.getAmount());
            stmt.setString(4, tx.getNotes());
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    tx.setId(keys.getInt(1));
                }
            }
        }
    }

    @Override
    public CashTransaction findById(int id) {
        String sql = "SELECT * FROM cash_transactions WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResult(rs);
                }
            }
            return null;
        } catch (SQLException e) {
            this.errorMessage = e.getMessage();
            return null;
        }
    }

    @Override
    public List<CashTransaction> findAll() {
        List<CashTransaction> list = new ArrayList<>();
        String sql = "SELECT * FROM cash_transactions ORDER BY id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapResult(rs));
            }
        } catch (SQLException e) {
            this.errorMessage = e.getMessage();
        }
        return list;
    }

    @Override
    public boolean update(CashTransaction tx) {
        String sql = "UPDATE cash_transactions SET type = ?, amount = ?, notes = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, tx.getType());
            stmt.setDouble(2, tx.getAmount());
            stmt.setString(3, tx.getNotes());
            stmt.setInt(4, tx.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            this.errorMessage = e.getMessage();
            return false;
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM cash_transactions WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            this.errorMessage = e.getMessage();
            return false;
        }
    }

    // saldo kas saat ini = semua pemasukan dikurangi pengeluaran (termasuk modal
    // awal)
    public double getBalance() {
        return queryScalar("SELECT COALESCE(SUM(amount), 0) FROM cash_transactions");
    }

    public double getBalance(Connection conn) throws SQLException {
        return queryScalar(conn, "SELECT COALESCE(SUM(amount), 0) FROM cash_transactions");
    }

    // pemasukan hasil usaha, modal awal tidak dihitung sebagai pemasukan
    public double getTotalIncome() {
        return queryScalar("SELECT COALESCE(SUM(amount), 0) FROM cash_transactions "
                + "WHERE amount > 0 AND type <> 'MODAL_AWAL'");
    }

    public double getTotalExpense() {
        return queryScalar("SELECT COALESCE(SUM(-amount), 0) FROM cash_transactions WHERE amount < 0");
    }

    public double getNetProfit() {
        return getTotalIncome() - getTotalExpense();
    }

    private double queryScalar(String sql) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return queryScalar(conn, sql);
        } catch (SQLException e) {
            this.errorMessage = e.getMessage();
            return 0;
        }
    }

    private double queryScalar(Connection conn, String sql) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
            return 0;
        }
    }

    private CashTransaction mapResult(ResultSet rs) throws SQLException {
        CashTransaction tx = new CashTransaction(rs.getString("type"), rs.getDouble("amount"),
                rs.getString("notes"));
        tx.setId(rs.getInt("id"));
        Timestamp created = rs.getTimestamp("created_at");
        if (created == null) {
            tx.setCreatedAt(null);
        } else {
            tx.setCreatedAt(created.toLocalDateTime());
        }
        return tx;
    }
}
