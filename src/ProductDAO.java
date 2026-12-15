import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// CRUD produk: Laptop, PrebuiltPC, Peripheral, dan 8 subclass PCPart
public class ProductDAO implements GenericDAO<Product> {
    private static final String COLUMNS = "category, name, description, item_condition, "
            + "selling_price, cost_price, stock, discount_percent, active, part_type, tdp_watt";

    private String errorMessage;

    public String getErrorMessage() {
        return errorMessage;
    }

    @Override
    public boolean insert(Product product) {
        if (!isSupported(product)) {
            return false;
        }
        String sql = "INSERT INTO products (" + COLUMNS + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                fill(stmt, product);
                stmt.executeUpdate();
                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        product.setId(keys.getInt(1));
                    }
                }
                if (product instanceof PCPart) {
                    insertPartSpecs(conn, (PCPart) product);
                }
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

    @Override
    public Product findById(int id) {
        String sql = "SELECT * FROM products WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            Product product = null;
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    product = map(rs);
                }
            }
            if (product instanceof PCPart) {
                loadPartSpecs(conn, (PCPart) product);
            }
            return product;
        } catch (SQLException e) {
            errorMessage = e.getMessage();
            return null;
        }
    }

    // hanya produk yang masih aktif
    @Override
    public List<Product> findAll() {
        return queryProducts("SELECT * FROM products WHERE active = TRUE ORDER BY id");
    }

    public List<PCPart> findAllPCParts() {
        List<Product> products = queryProducts(
                "SELECT * FROM products WHERE active = TRUE AND category = 'PC_PART' ORDER BY id");
        List<PCPart> parts = new ArrayList<>();
        for (Product product : products) {
            if (product instanceof PCPart) {
                parts.add((PCPart) product);
            }
        }
        return parts;
    }

    @Override
    public boolean update(Product product) {
        if (!isSupported(product)) {
            return false;
        }
        String sql = "UPDATE products SET " + COLUMNS.replace(", ", " = ?, ") + " = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                fill(stmt, product);
                stmt.setInt(12, product.getId());
                int updated = stmt.executeUpdate();
                if (updated == 0) {
                    conn.rollback();
                    return false;
                }
                deletePartSpecs(conn, product.getId());
                if (product instanceof PCPart) {
                    insertPartSpecs(conn, (PCPart) product);
                }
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

    // soft delete, supaya riwayat pesanan tidak rusak
    @Override
    public boolean delete(int id) {
        String sql = "UPDATE products SET active = FALSE WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            errorMessage = e.getMessage();
            return false;
        }
    }

    private List<Product> queryProducts(String sql) {
        List<Product> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Product p = map(rs);
                    if (p != null) {
                        list.add(p);
                    }
                }
            }
            for (Product p : list) {
                if (p instanceof PCPart) {
                    loadPartSpecs(conn, (PCPart) p);
                }
            }
        } catch (SQLException e) {
            errorMessage = e.getMessage();
        }
        return list;
    }

    private boolean isSupported(Product p) {
        if (p instanceof Laptop || p instanceof PrebuiltPC || p instanceof Peripheral || p instanceof PCPart) {
            return true;
        }
        errorMessage = "Jenis produk belum didukung ProductDAO.";
        return false;
    }

    private void fill(PreparedStatement stmt, Product p) throws SQLException {
        if (p instanceof Laptop) {
            stmt.setString(1, "LAPTOP");
        } else if (p instanceof PrebuiltPC) {
            stmt.setString(1, "PREBUILT");
        } else if (p instanceof Peripheral) {
            stmt.setString(1, "PERIPHERAL");
        } else {
            stmt.setString(1, "PC_PART");
        }
        stmt.setString(2, p.getName());
        stmt.setString(3, p.getDescription());
        stmt.setString(4, p.getCondition());
        stmt.setDouble(5, p.getSellingPrice());
        stmt.setDouble(6, p.getCostPrice());
        stmt.setInt(7, p.getStock());
        stmt.setDouble(8, p.getDiscountPercent());
        stmt.setBoolean(9, p.isActive());

        if (p instanceof PCPart) {
            PCPart part = (PCPart) p;
            stmt.setString(10, part.getPartType());
            stmt.setInt(11, part.getTdpWatt());
        } else {
            stmt.setNull(10, Types.VARCHAR);
            stmt.setNull(11, Types.INTEGER);
        }
    }

    private Product map(ResultSet rs) throws SQLException {
        Product p;
        switch (rs.getString("category")) {
            case "LAPTOP":
                p = new Laptop();
                break;
            case "PREBUILT":
                p = new PrebuiltPC();
                break;
            case "PERIPHERAL":
                p = new Peripheral();
                break;
            case "PC_PART":
                PCPart part = createPCPart(rs.getString("part_type"));
                if (part == null) {
                    return null;
                }
                part.setTdpWatt(rs.getInt("tdp_watt"));
                p = part;
                break;
            default:
                return null;
        }
        p.setId(rs.getInt("id"));
        p.setName(rs.getString("name"));
        p.setDescription(rs.getString("description"));
        p.setCondition(rs.getString("item_condition"));
        p.setSellingPrice(rs.getDouble("selling_price"));
        p.setCostPrice(rs.getDouble("cost_price"));
        p.setStock(rs.getInt("stock"));
        p.setDiscountPercent(rs.getDouble("discount_percent"));
        p.setActive(rs.getBoolean("active"));
        return p;
    }

    private PCPart createPCPart(String partType) {
        if (partType == null) {
            return null;
        }
        switch (partType.trim().toUpperCase()) {
            case "CPU":
                return new CPU();
            case "MOTHERBOARD":
                return new Motherboard();
            case "RAM":
                return new RAM();
            case "GPU":
                return new GPU();
            case "STORAGE":
                return new Storage();
            case "PSU":
                return new PSU();
            case "CASING":
                return new Casing();
            case "CPU COOLER":
            case "CPUCOOLER":
            case "CPU_COOLER":
                return new CPUCooler();
            default:
                return null;
        }
    }

    private void insertPartSpecs(Connection conn, PCPart part) throws SQLException {
        ArrayList<String> specs = part.getCompatibilitySpecs();
        if (specs == null || specs.isEmpty()) {
            return;
        }
        String sql = "INSERT INTO part_specs (product_id, spec_key, spec_value) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            boolean hasBatch = false;
            for (String entry : specs) {
                if (entry == null) {
                    continue;
                }
                int eq = entry.indexOf('=');
                if (eq <= 0 || eq >= entry.length() - 1) {
                    continue;
                }
                String key = entry.substring(0, eq).trim().toLowerCase();
                String value = entry.substring(eq + 1).trim();
                if (key.isEmpty() || value.isEmpty()) {
                    continue;
                }
                stmt.setInt(1, part.getId());
                stmt.setString(2, key);
                stmt.setString(3, value);
                stmt.addBatch();
                hasBatch = true;
            }
            if (hasBatch) {
                stmt.executeBatch();
            }
        }
    }

    private void deletePartSpecs(Connection conn, int productId) throws SQLException {
        String sql = "DELETE FROM part_specs WHERE product_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, productId);
            stmt.executeUpdate();
        }
    }

    private void loadPartSpecs(Connection conn, PCPart part) throws SQLException {
        String sql = "SELECT spec_key, spec_value FROM part_specs WHERE product_id = ? ORDER BY id";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, part.getId());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    applyPartSpec(part, rs.getString("spec_key"), rs.getString("spec_value"));
                }
            }
        }
    }

    private void applyPartSpec(PCPart part, String key, String value) {
        if (key == null || value == null) {
            return;
        }
        String normalizedKey = key.trim().toLowerCase();
        if (part instanceof CPU && "socket".equals(normalizedKey)) {
            ((CPU) part).setSocket(value);
        } else if (part instanceof Motherboard) {
            Motherboard mobo = (Motherboard) part;
            if ("socket".equals(normalizedKey)) {
                mobo.addSupportedSocket(value);
            } else if ("ramtype".equals(normalizedKey)) {
                mobo.addSupportedRamType(value);
            } else if ("formfactor".equals(normalizedKey)) {
                mobo.addSupportedFormFactor(value);
            }
        } else if (part instanceof RAM && "ramtype".equals(normalizedKey)) {
            ((RAM) part).setRamType(value);
        } else if (part instanceof Casing && "formfactor".equals(normalizedKey)) {
            ((Casing) part).addSupportedFormFactor(value);
        } else if (part instanceof CPUCooler && "socket".equals(normalizedKey)) {
            ((CPUCooler) part).addSupportedSocket(value);
        }
    }

    private void rollbackQuietly(Connection conn) {
        try {
            if (conn != null && !conn.getAutoCommit()) {
                conn.rollback();
            }
        } catch (SQLException ignored) {
        }
    }

    // ---- operasi stok, dipakai StoreService di dalam satu transaksi ----

    // stok dikurangi hanya jika cukup, jadi tidak bisa menjadi negatif
    public boolean reduceStock(Connection conn, int productId, int quantity) throws SQLException {
        String sql = "UPDATE products SET stock = stock - ? WHERE id = ? AND stock >= ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, quantity);
            stmt.setInt(2, productId);
            stmt.setInt(3, quantity);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean addStock(Connection conn, int productId, int quantity) throws SQLException {
        String sql = "UPDATE products SET stock = stock + ? WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, quantity);
            stmt.setInt(2, productId);
            return stmt.executeUpdate() > 0;
        }
    }
}
