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
        String sql = "INSERT INTO vouchers (code, discount_type, discount_value, min_purchase, "
                + "expiry_date, remaining_quota, active) VALUES (?, ?, ?, ?, ?, ?, ?)";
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

    // versi untuk dipakai di dalam transaksi (forUpdate mengunci barisnya)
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
        String sql = "SELECT * FROM vouchers ORDER BY id";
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
        String sql = "UPDATE vouchers SET code = ?, discount_type = ?, discount_value = ?, min_purchase = ?, "
                + "expiry_date = ?, remaining_quota = ?, active = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            fill(stmt, voucher);
            stmt.setInt(8, voucher.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            errorMessage = e.getMessage();
            return false;
        }
    }

    // soft delete: voucher dinonaktifkan supaya pesanan lama yang memakainya tetap aman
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

    // kuota dikurangi hanya jika masih tersisa, jadi tidak bisa menjadi negatif
    public boolean decrementQuota(Connection conn, String code) throws SQLException {
        String sql = "UPDATE vouchers SET remaining_quota = remaining_quota - 1 "
                + "WHERE code = ? AND remaining_quota > 0";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, code);
            return stmt.executeUpdate() > 0;
        }
    }

    private void fill(PreparedStatement stmt, Voucher v) throws SQLException {
        stmt.setString(1, v.getCode());
        stmt.setString(2, v.getDiscountType());
        stmt.setDouble(3, v.getDiscountValue());
        stmt.setDouble(4, v.getMinPurchase());
        if (v.getExpiryDate() == null) {
            stmt.setNull(5, Types.DATE);
        } else {
            stmt.setDate(5, Date.valueOf(v.getExpiryDate()));
        }
        stmt.setInt(6, v.getRemainingQuota());
        stmt.setBoolean(7, v.isActive());
    }

    private Voucher map(ResultSet rs) throws SQLException {
        Voucher v = new Voucher();
        v.setId(rs.getInt("id"));
        v.setCode(rs.getString("code"));
        v.setDiscountType(rs.getString("discount_type"));
        v.setDiscountValue(rs.getDouble("discount_value"));
        v.setMinPurchase(rs.getDouble("min_purchase"));
        Date expiry = rs.getDate("expiry_date");
        v.setExpiryDate(expiry == null ? null : expiry.toLocalDate());
        v.setRemainingQuota(rs.getInt("remaining_quota"));
        v.setActive(rs.getBoolean("active"));
        return v;
    }
}
