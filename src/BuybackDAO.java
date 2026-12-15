import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class BuybackDAO implements GenericDAO<BuybackRequest> {
    private String errorMessage;

    public String getErrorMessage() {
        return errorMessage;
    }

    @Override
    public boolean insert(BuybackRequest req) {
        if (req.getCreatedAt() == null) {
            req.setCreatedAt(LocalDateTime.now());
        }
        String sql = "INSERT INTO buyback_requests (customer_id, product_id, created_at, condition_notes, "
                + "proposed_price, status, rejection_reason) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, req.getCustomerId());
            stmt.setInt(2, req.getReferenceProductId());
            stmt.setTimestamp(3, Timestamp.valueOf(req.getCreatedAt()));
            stmt.setString(4, req.getConditionNotes());
            stmt.setDouble(5, req.getProposedPrice());
            stmt.setString(6, req.getStatus());
            if (req.getRejectionReason() == null) {
                stmt.setNull(7, Types.VARCHAR);
            } else {
                stmt.setString(7, req.getRejectionReason());
            }
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    req.setId(keys.getInt(1));
                }
            }
            return true;
        } catch (SQLException e) {
            errorMessage = e.getMessage();
            return false;
        }
    }

    @Override
    public BuybackRequest findById(int id) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return findById(conn, id, false);
        } catch (SQLException e) {
            errorMessage = e.getMessage();
            return null;
        }
    }

    // forUpdate = true mengunci baris pengajuan sampai transaksi selesai
    public BuybackRequest findById(Connection conn, int id, boolean forUpdate) throws SQLException {
        String sql = "SELECT * FROM buyback_requests WHERE id = ?" + (forUpdate ? " FOR UPDATE" : "");
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    // terbaru di atas
    @Override
    public List<BuybackRequest> findAll() {
        return query("SELECT * FROM buyback_requests ORDER BY id DESC", null, 0);
    }

    // riwayat pengajuan satu customer (termasuk alasan penolakan)
    public List<BuybackRequest> findByCustomerId(int customerId) {
        return query("SELECT * FROM buyback_requests WHERE customer_id = ? ORDER BY id DESC", null, customerId);
    }

    // antrean admin, mis. status MENUNGGU
    public List<BuybackRequest> findByStatus(String status) {
        return query("SELECT * FROM buyback_requests WHERE status = ? ORDER BY id DESC", status, 0);
    }

    private List<BuybackRequest> query(String sql, String textParam, int intParam) {
        List<BuybackRequest> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (textParam != null) {
                stmt.setString(1, textParam);
            } else if (sql.contains("?")) {
                stmt.setInt(1, intParam);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            errorMessage = e.getMessage();
        }
        return list;
    }

    @Override
    public boolean update(BuybackRequest req) {
        String sql = "UPDATE buyback_requests SET customer_id = ?, product_id = ?, condition_notes = ?, "
                + "proposed_price = ?, status = ?, rejection_reason = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, req.getCustomerId());
            stmt.setInt(2, req.getReferenceProductId());
            stmt.setString(3, req.getConditionNotes());
            stmt.setDouble(4, req.getProposedPrice());
            stmt.setString(5, req.getStatus());
            if (req.getRejectionReason() == null) {
                stmt.setNull(6, Types.VARCHAR);
            } else {
                stmt.setString(6, req.getRejectionReason());
            }
            stmt.setInt(7, req.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            errorMessage = e.getMessage();
            return false;
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM buyback_requests WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            errorMessage = e.getMessage();
            return false;
        }
    }

    // hanya berhasil jika pengajuan masih MENUNGGU
    public boolean markAccepted(Connection conn, int requestId) throws SQLException {
        String sql = "UPDATE buyback_requests SET status = 'DITERIMA' WHERE id = ? AND status = 'MENUNGGU'";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, requestId);
            return stmt.executeUpdate() > 0;
        }
    }

    // hanya berhasil jika pengajuan masih MENUNGGU
    public boolean markRejected(Connection conn, int requestId, String reason) throws SQLException {
        String sql = "UPDATE buyback_requests SET status = 'DITOLAK', rejection_reason = ? "
                + "WHERE id = ? AND status = 'MENUNGGU'";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, reason);
            stmt.setInt(2, requestId);
            return stmt.executeUpdate() > 0;
        }
    }

    // membuat 1 baris produk [BEKAS] baru dari produk acuan (kategori, nama, part_type, tdp_watt,
    // dan seluruh part_specs ikut disalin supaya tetap bisa dipakai cek kompatibilitas)
    public int createUsedProduct(Connection conn, BuybackRequest req, double sellingPrice) throws SQLException {
        String sql = "INSERT INTO products (category, name, description, item_condition, selling_price, "
                + "cost_price, stock, discount_percent, active, part_type, tdp_watt) "
                + "SELECT category, name, ?, 'BEKAS', ?, ?, 1, 0, TRUE, part_type, tdp_watt "
                + "FROM products WHERE id = ?";
        int newId = 0;
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, req.getConditionNotes());
            stmt.setDouble(2, sellingPrice);
            stmt.setDouble(3, req.getProposedPrice());
            stmt.setInt(4, req.getReferenceProductId());
            if (stmt.executeUpdate() == 0) {
                throw new SQLException("Produk acuan tidak ditemukan.");
            }
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    newId = keys.getInt(1);
                }
            }
        }
        String specSql = "INSERT INTO part_specs (product_id, spec_key, spec_value) "
                + "SELECT ?, spec_key, spec_value FROM part_specs WHERE product_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(specSql)) {
            stmt.setInt(1, newId);
            stmt.setInt(2, req.getReferenceProductId());
            stmt.executeUpdate();
        }
        return newId;
    }

    private BuybackRequest map(ResultSet rs) throws SQLException {
        BuybackRequest r = new BuybackRequest();
        r.setId(rs.getInt("id"));
        r.setCustomerId(rs.getInt("customer_id"));
        r.setReferenceProductId(rs.getInt("product_id"));
        Timestamp created = rs.getTimestamp("created_at");
        r.setCreatedAt(created == null ? null : created.toLocalDateTime());
        r.setConditionNotes(rs.getString("condition_notes"));
        r.setProposedPrice(rs.getDouble("proposed_price"));
        r.setStatus(rs.getString("status"));
        r.setRejectionReason(rs.getString("rejection_reason"));
        return r;
    }
}
