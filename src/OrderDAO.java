import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// menyimpan pesanan beserta item-itemnya (tabel orders + order_items)
public class OrderDAO implements GenericDAO<CustomerOrder> {
    private String errorMessage;

    public String getErrorMessage() {
        return errorMessage;
    }

    @Override
    public boolean insert(CustomerOrder order) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                insert(conn, order);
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
    public void insert(Connection conn, CustomerOrder order) throws SQLException {
        if (order.getCreatedAt() == null) {
            order.setCreatedAt(LocalDateTime.now());
        }
        String sql = "INSERT INTO orders (customer_id, created_at, total_amount, discount_amount, voucher_code, "
                + "include_assembly, has_compatibility_warning, status, notes) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, order.getCustomerId());
            stmt.setTimestamp(2, Timestamp.valueOf(order.getCreatedAt()));
            stmt.setDouble(3, order.getTotalAmount());
            stmt.setDouble(4, order.getDiscountAmount());
            if (order.getVoucherCode() == null) {
                stmt.setNull(5, Types.VARCHAR);
            } else {
                stmt.setString(5, order.getVoucherCode());
            }
            stmt.setBoolean(6, order.isIncludeAssembly());
            stmt.setBoolean(7, order.isHasCompatibilityWarning());
            stmt.setString(8, order.getStatus());
            stmt.setString(9, order.getNotes());
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    order.setId(keys.getInt(1));
                }
            }
        }
        insertItems(conn, order);
    }

    private void insertItems(Connection conn, CustomerOrder order) throws SQLException {
        String sql = "INSERT INTO order_items (order_id, product_id, product_name, quantity, unit_price) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (OrderItem item : order.getItems()) {
                stmt.setInt(1, order.getId());
                stmt.setInt(2, item.getProductId());
                stmt.setString(3, item.getProductName());
                stmt.setInt(4, item.getQuantity());
                stmt.setDouble(5, item.getUnitPrice());
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }

    @Override
    public CustomerOrder findById(int id) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return findById(conn, id, false);
        } catch (SQLException e) {
            errorMessage = e.getMessage();
            return null;
        }
    }

    // forUpdate = true mengunci baris pesanan sampai transaksi selesai
    public CustomerOrder findById(Connection conn, int id, boolean forUpdate) throws SQLException {
        String sql = "SELECT * FROM orders WHERE id = ?" + (forUpdate ? " FOR UPDATE" : "");
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            List<CustomerOrder> list = readOrders(conn, stmt);
            return list.isEmpty() ? null : list.get(0);
        }
    }

    // terbaru di atas
    @Override
    public List<CustomerOrder> findAll() {
        return query("SELECT * FROM orders ORDER BY id DESC", null, 0);
    }

    // riwayat pesanan milik satu customer
    public List<CustomerOrder> findByCustomerId(int customerId) {
        return query("SELECT * FROM orders WHERE customer_id = ? ORDER BY id DESC", null, customerId);
    }

    // antrean admin, mis. status DIPROSES
    public List<CustomerOrder> findByStatus(String status) {
        return query("SELECT * FROM orders WHERE status = ? ORDER BY id DESC", status, 0);
    }

    private List<CustomerOrder> query(String sql, String textParam, int intParam) {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (textParam != null) {
                stmt.setString(1, textParam);
            } else if (sql.contains("?")) {
                stmt.setInt(1, intParam);
            }
            return readOrders(conn, stmt);
        } catch (SQLException e) {
            errorMessage = e.getMessage();
            return new ArrayList<>();
        }
    }

    // hanya header pesanan, item tidak diubah
    @Override
    public boolean update(CustomerOrder order) {
        String sql = "UPDATE orders SET customer_id = ?, total_amount = ?, discount_amount = ?, voucher_code = ?, "
                + "include_assembly = ?, has_compatibility_warning = ?, status = ?, notes = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, order.getCustomerId());
            stmt.setDouble(2, order.getTotalAmount());
            stmt.setDouble(3, order.getDiscountAmount());
            if (order.getVoucherCode() == null) {
                stmt.setNull(4, Types.VARCHAR);
            } else {
                stmt.setString(4, order.getVoucherCode());
            }
            stmt.setBoolean(5, order.isIncludeAssembly());
            stmt.setBoolean(6, order.isHasCompatibilityWarning());
            stmt.setString(7, order.getStatus());
            stmt.setString(8, order.getNotes());
            stmt.setInt(9, order.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            errorMessage = e.getMessage();
            return false;
        }
    }

    // item ikut terhapus (ON DELETE CASCADE)
    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM orders WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            errorMessage = e.getMessage();
            return false;
        }
    }

    // mengubah status hanya jika pesanan masih berstatus DIPROSES
    public boolean updateStatus(Connection conn, int orderId, String newStatus) throws SQLException {
        String sql = "UPDATE orders SET status = ? WHERE id = ? AND status = 'DIPROSES'";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newStatus);
            stmt.setInt(2, orderId);
            return stmt.executeUpdate() > 0;
        }
    }

    private List<CustomerOrder> readOrders(Connection conn, PreparedStatement stmt) throws SQLException {
        List<CustomerOrder> list = new ArrayList<>();
        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        for (CustomerOrder order : list) {
            loadItems(conn, order);
        }
        return list;
    }

    private void loadItems(Connection conn, CustomerOrder order) throws SQLException {
        String sql = "SELECT product_id, product_name, quantity, unit_price FROM order_items "
                + "WHERE order_id = ? ORDER BY id";
        ArrayList<OrderItem> items = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, order.getId());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    items.add(new OrderItem(rs.getInt("product_id"), rs.getString("product_name"),
                            rs.getInt("quantity"), rs.getDouble("unit_price")));
                }
            }
        }
        order.setItems(items);
    }

    private CustomerOrder map(ResultSet rs) throws SQLException {
        CustomerOrder o = new CustomerOrder();
        o.setId(rs.getInt("id"));
        o.setCustomerId(rs.getInt("customer_id"));
        Timestamp created = rs.getTimestamp("created_at");
        o.setCreatedAt(created == null ? null : created.toLocalDateTime());
        o.setTotalAmount(rs.getDouble("total_amount"));
        o.setDiscountAmount(rs.getDouble("discount_amount"));
        o.setVoucherCode(rs.getString("voucher_code"));
        o.setIncludeAssembly(rs.getBoolean("include_assembly"));
        o.setHasCompatibilityWarning(rs.getBoolean("has_compatibility_warning"));
        o.setStatus(rs.getString("status"));
        o.setNotes(rs.getString("notes"));
        return o;
    }

    private void rollbackQuietly(Connection conn) {
        try {
            conn.rollback();
        } catch (SQLException ignored) {
        }
    }
}
