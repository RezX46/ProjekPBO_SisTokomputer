import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// CRUD produk: Laptop, PrebuiltPC, Peripheral, dan PCPart
public class ProductDAO implements GenericDAO<Product> {
    private static final String COLUMNS = "category, name, description, item_condition, "
            + "selling_price, cost_price, stock, discount_percent, active, part_type, tdp_watt";

    private String errorMessage;

    public ProductDAO() {
        this.errorMessage = null;
    }

    public String getErrorMessage() {
        return this.errorMessage;
    }

    @Override
    public boolean insert(Product product) {
        if (!isSupported(product)) {
            return false;
        }
        String sql = "INSERT INTO products (" + COLUMNS + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            fillStatement(stmt, product);
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    product.setId(keys.getInt(1));
                }
            }
            return true;
        } catch (SQLException e) {
            this.errorMessage = e.getMessage();
            return false;
        }
    }

    @Override
    public Product findById(int id) {
        String sql = "SELECT * FROM products WHERE id = ?";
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
        String sql = "UPDATE products SET category = ?, name = ?, description = ?, item_condition = ?, "
                + "selling_price = ?, cost_price = ?, stock = ?, discount_percent = ?, active = ?, "
                + "part_type = ?, tdp_watt = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            fillStatement(stmt, product);
            stmt.setInt(12, product.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            this.errorMessage = e.getMessage();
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
            this.errorMessage = e.getMessage();
            return false;
        }
    }

    private List<Product> queryProducts(String sql) {
        List<Product> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Product p = mapResult(rs);
                if (p != null) {
                    list.add(p);
                }
            }
        } catch (SQLException e) {
            this.errorMessage = e.getMessage();
        }
        return list;
    }

    private boolean isSupported(Product p) {
        if (p instanceof Laptop || p instanceof PrebuiltPC || p instanceof Peripheral || p instanceof PCPart) {
            return true;
        }
        this.errorMessage = "Jenis produk belum didukung ProductDAO.";
        return false;
    }

    private void fillStatement(PreparedStatement stmt, Product p) throws SQLException {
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

    private Product mapResult(ResultSet rs) throws SQLException {
        String category = rs.getString("category");
        Product p;
        if ("LAPTOP".equals(category)) {
            p = new Laptop();
        } else if ("PREBUILT".equals(category)) {
            p = new PrebuiltPC();
        } else if ("PERIPHERAL".equals(category)) {
            p = new Peripheral();
        } else if ("PC_PART".equals(category)) {
            PCPart part = createPCPart(rs.getString("part_type"));
            if (part == null) {
                return null;
            }
            part.setTdpWatt(rs.getInt("tdp_watt"));
            p = part;
        } else {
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
        String type = partType.trim().toUpperCase();
        if ("CPU".equals(type)) {
            return new CPU();
        } else if ("MOTHERBOARD".equals(type)) {
            return new Motherboard();
        } else if ("RAM".equals(type)) {
            return new RAM();
        } else if ("GPU".equals(type)) {
            return new GPU();
        } else if ("STORAGE".equals(type)) {
            return new Storage();
        } else if ("PSU".equals(type)) {
            return new PSU();
        } else if ("CASING".equals(type)) {
            return new Casing();
        } else if ("CPU COOLER".equals(type) || "CPUCOOLER".equals(type) || "CPU_COOLER".equals(type)) {
            return new CPUCooler();
        }
        return null;
    }

    // operasi stok, dipakai StoreService di dalam satu transaksi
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
