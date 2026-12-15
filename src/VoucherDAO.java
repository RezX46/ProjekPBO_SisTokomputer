import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VoucherDAO implements GenericDAO<Voucher> {
    private String errorMessage;

    public String getErrorMessage() {
        return errorMessage;
    }

    @Override
    public boolean insert(Voucher voucher) {
        String sql = "INSERT INTO vouchers (code, discount_percent, expires_at, active) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            fill(stmt, voucher);
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    voucher.setId(keys.getInt(1));
                }
            }
            return true;
        } catch (SQLException e) {
            errorMessage = e.getMessage();
            return false;
        }
    }

    @Override
    public Voucher findById(int id) {
        String sql = "SELECT * FROM vouchers WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            errorMessage = e.getMessage();
            return null;
        }
    }

    public Voucher findByCode(String code) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return findByCode(conn, code, false);
        } catch (SQLException e) {
            errorMessage = e.getMessage();
            return null;
        }
    }

    public Voucher findByCode(Connection conn, String code, boolean forUpdate) throws SQLException {
        String sql = "SELECT * FROM vouchers WHERE code = ?" + (forUpdate ? " FOR UPDATE" : "");
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, code == null ? "" : code.trim().toUpperCase());
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    @Override
    public List<Voucher> findAll() {
        List<Voucher> list = new ArrayList<>();
        String sql = "SELECT * FROM vouchers ORDER BY id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            errorMessage = e.getMessage();
        }
        return list;
    }

    @Override
    public boolean update(Voucher voucher) {
        String sql = "UPDATE vouchers SET code = ?, discount_percent = ?, expires_at = ?, active = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            fill(stmt, voucher);
            stmt.setInt(5, voucher.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            errorMessage = e.getMessage();
            return false;
        }
    }

    // soft delete: dinonaktifkan agar riwayat pesanan lama tetap aman
    @Override
    public boolean delete(int id) {
        String sql = "UPDATE vouchers SET active = FALSE WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            errorMessage = e.getMessage();
            return false;
        }
    }

    // menonaktifkan semua voucher yang waktunya sudah lewat (siap dipakai Thread timer)
    public int deactivateExpired() {
        String sql = "UPDATE vouchers SET active = FALSE WHERE active = TRUE AND expires_at IS NOT NULL AND expires_at <= NOW()";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            return stmt.executeUpdate();
        } catch (SQLException e) {
            errorMessage = e.getMessage();
            return 0;
        }
    }

    private void fill(PreparedStatement stmt, Voucher v) throws SQLException {
        stmt.setString(1, v.getCode());
        stmt.setDouble(2, v.getDiscountPercent());
        if (v.getExpiresAt() == null) {
            stmt.setNull(3, Types.TIMESTAMP);
        } else {
            stmt.setTimestamp(3, Timestamp.valueOf(v.getExpiresAt()));
        }
        stmt.setBoolean(4, v.isActive());
    }

    private Voucher map(ResultSet rs) throws SQLException {
        Voucher v = new Voucher();
        v.setId(rs.getInt("id"));
        v.setCode(rs.getString("code"));
        v.setDiscountPercent(rs.getDouble("discount_percent"));
        Timestamp expiry = rs.getTimestamp("expires_at");
        v.setExpiresAt(expiry == null ? null : expiry.toLocalDateTime());
        v.setActive(rs.getBoolean("active"));
        return v;
    }
}
