import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// menyimpan transaksi restock supplier beserta item-itemnya
public class SupplierPurchaseDAO implements GenericDAO<SupplierPurchase> {
    private String errorMessage;

    public String getErrorMessage() {
        return errorMessage;
    }

    @Override
    public boolean insert(SupplierPurchase purchase) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                insert(conn, purchase);
                conn.commit();
                return true;
            } catch (SQLException e) {
                rollbackQuietly(conn);
                errorMessage = e.getMessage();
                return false;
            }
        } catch (SQLException e) {
            errorMessage = e.getMessage();
            return false;
        }
    }

    // versi untuk dipakai di dalam transaksi StoreService
    public void insert(Connection conn, SupplierPurchase purchase) throws SQLException {
        if (purchase.getCreatedAt() == null) {
            purchase.setCreatedAt(LocalDateTime.now());
        }
        String sql = "INSERT INTO supplier_purchases (supplier_id, created_at, total_amount, "
                + "delivery_progress, status) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, purchase.getSupplierId());
            stmt.setTimestamp(2, Timestamp.valueOf(purchase.getCreatedAt()));
            stmt.setDouble(3, purchase.getTotalAmount());
            stmt.setInt(4, purchase.getDeliveryProgress());
            stmt.setString(5, purchase.getStatus());
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    purchase.setId(keys.getInt(1));
                }
            }
        }
        String itemSql = "INSERT INTO supplier_purchase_items (purchase_id, product_id, quantity, unit_price) "
                + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(itemSql)) {
            for (OrderItem item : purchase.getItems()) {
                stmt.setInt(1, purchase.getId());
                stmt.setInt(2, item.getProductId());
                stmt.setInt(3, item.getQuantity());
                stmt.setDouble(4, item.getUnitPrice());
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }

    @Override
    public SupplierPurchase findById(int id) {
        String sql = "SELECT * FROM supplier_purchases WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            List<SupplierPurchase> list = readPurchases(conn, stmt);
            return list.isEmpty() ? null : list.get(0);
        } catch (SQLException e) {
            errorMessage = e.getMessage();
            return null;
        }
    }

    // terbaru di atas
    @Override
    public List<SupplierPurchase> findAll() {
        String sql = "SELECT * FROM supplier_purchases ORDER BY id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            return readPurchases(conn, stmt);
        } catch (SQLException e) {
            errorMessage = e.getMessage();
            return new ArrayList<>();
        }
    }

    // hanya header, item tidak diubah
    @Override
    public boolean update(SupplierPurchase purchase) {
        String sql = "UPDATE supplier_purchases SET supplier_id = ?, total_amount = ?, "
                + "delivery_progress = ?, status = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, purchase.getSupplierId());
            stmt.setDouble(2, purchase.getTotalAmount());
            stmt.setInt(3, purchase.getDeliveryProgress());
            stmt.setString(4, purchase.getStatus());
            stmt.setInt(5, purchase.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            errorMessage = e.getMessage();
            return false;
        }
    }

    // dipakai nanti oleh thread simulasi pengiriman supplier
    public boolean updateProgress(int purchaseId, int progress, String status) {
        String sql = "UPDATE supplier_purchases SET delivery_progress = ?, status = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, Math.max(0, Math.min(100, progress)));
            stmt.setString(2, status);
            stmt.setInt(3, purchaseId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            errorMessage = e.getMessage();
            return false;
        }
    }

    // item ikut terhapus (ON DELETE CASCADE)
    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM supplier_purchases WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            errorMessage = e.getMessage();
            return false;
        }
    }

    private List<SupplierPurchase> readPurchases(Connection conn, PreparedStatement stmt) throws SQLException {
        List<SupplierPurchase> list = new ArrayList<>();
        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        for (SupplierPurchase purchase : list) {
            loadItems(conn, purchase);
        }
        return list;
    }

    private void loadItems(Connection conn, SupplierPurchase purchase) throws SQLException {
        String sql = "SELECT i.product_id, p.name, i.quantity, i.unit_price "
                + "FROM supplier_purchase_items i JOIN products p ON p.id = i.product_id "
                + "WHERE i.purchase_id = ? ORDER BY i.id";
        ArrayList<OrderItem> items = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, purchase.getId());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    items.add(new OrderItem(rs.getInt("product_id"), rs.getString("name"),
                            rs.getInt("quantity"), rs.getDouble("unit_price")));
                }
            }
        }
        purchase.setItems(items);
    }

    private SupplierPurchase map(ResultSet rs) throws SQLException {
        SupplierPurchase p = new SupplierPurchase();
        p.setId(rs.getInt("id"));
        p.setSupplierId(rs.getInt("supplier_id"));
        Timestamp created = rs.getTimestamp("created_at");
        p.setCreatedAt(created == null ? null : created.toLocalDateTime());
        p.setTotalAmount(rs.getDouble("total_amount"));
        p.setDeliveryProgress(rs.getInt("delivery_progress"));
        p.setStatus(rs.getString("status"));
        return p;
    }

    private void rollbackQuietly(Connection conn) {
        try {
            conn.rollback();
        } catch (SQLException ignored) {
        }
    }
}
