import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// CRUD produk: Laptop, PrebuiltPC, Peripheral, dan PCPart
public class ProductDAO implements GenericDAO<Product> {
    private static final String COLUMNS = "category, name, description, item_condition, "
            + "selling_price, cost_price, stock, active, part_type, tdp_watt";
    private String errorMessage;

    public String getErrorMessage() { return this.errorMessage; }

    @Override
    public boolean insert(Product product) {
        if (!isSupported(product)) return false;
        String sql = "INSERT INTO products (" + COLUMNS + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            fillStatement(stmt, product);
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) product.setId(keys.getInt(1));
            }
            return true;
        } catch (SQLException e) {
            this.errorMessage = e.getMessage();
            return false;
        }
    }

    @Override
    public Product findById(int id) {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement("SELECT * FROM products WHERE id = ?")) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapResult(rs) : null;
            }
        } catch (SQLException e) {
            this.errorMessage = e.getMessage();
            return null;
        }
    }

    @Override
    public List<Product> findAll() {
        return queryProducts("SELECT * FROM products WHERE active = TRUE ORDER BY id");
    }

    public List<PCPart> findAllPCParts() {
        List<PCPart> parts = new ArrayList<>();
        for (Product p : queryProducts("SELECT * FROM products WHERE active = TRUE AND category = 'PC_PART' ORDER BY id")) {
            if (p instanceof PCPart) parts.add((PCPart) p);
        }
        return parts;
    }

    @Override
    public boolean update(Product product) {
        if (!isSupported(product)) return false;
        String sql = "UPDATE products SET category = ?, name = ?, description = ?, item_condition = ?, "
                + "selling_price = ?, cost_price = ?, stock = ?, active = ?, part_type = ?, tdp_watt = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            fillStatement(stmt, product);
            stmt.setInt(11, product.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            this.errorMessage = e.getMessage();
            return false;
        }
    }

    @Override
    public boolean delete(int id) {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement("UPDATE products SET active = FALSE WHERE id = ?")) {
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
                if (p != null) list.add(p);
            }
        } catch (SQLException e) {
            this.errorMessage = e.getMessage();
        }
        return list;
    }

    private boolean isSupported(Product p) {
        if (p instanceof Laptop || p instanceof PrebuiltPC || p instanceof Peripheral || p instanceof PCPart) return true;
        this.errorMessage = "Jenis produk belum didukung ProductDAO.";
        return false;
    }

    private void fillStatement(PreparedStatement stmt, Product p) throws SQLException {
        String cat = p instanceof Laptop ? "LAPTOP"
                : p instanceof PrebuiltPC ? "PREBUILT"
                : p instanceof Peripheral ? "PERIPHERAL" : "PC_PART";
        stmt.setString(1, cat);
        stmt.setString(2, p.getName());
        stmt.setString(3, p.getDescription());
        stmt.setString(4, p.getCondition());
        stmt.setDouble(5, p.getSellingPrice());
        stmt.setDouble(6, p.getCostPrice());
        stmt.setInt(7, p.getStock());
        stmt.setBoolean(8, p.isActive());
        if (p instanceof PCPart) {
            PCPart part = (PCPart) p;
            stmt.setString(9, part.getPartType());
            stmt.setInt(10, part.getTdpWatt());
        } else {
            stmt.setNull(9, Types.VARCHAR);
            stmt.setNull(10, Types.INTEGER);
        }
    }

    private Product mapResult(ResultSet rs) throws SQLException {
        String category = rs.getString("category");
        Product p;
        if ("LAPTOP".equals(category)) p = new Laptop();
        else if ("PREBUILT".equals(category)) p = new PrebuiltPC();
        else if ("PERIPHERAL".equals(category)) p = new Peripheral();
        else if ("PC_PART".equals(category)) {
            String partType = rs.getString("part_type");
            if (partType == null || partType.trim().isEmpty()) return null;
            PCPart part = new PCPart();
            part.setPartType(partType);
            part.setTdpWatt(rs.getInt("tdp_watt"));
            p = part;
        } else return null;

        p.setId(rs.getInt("id"));
        p.setName(rs.getString("name"));
        p.setDescription(rs.getString("description"));
        p.setCondition(rs.getString("item_condition"));
        p.setSellingPrice(rs.getDouble("selling_price"));
        p.setCostPrice(rs.getDouble("cost_price"));
        p.setStock(rs.getInt("stock"));
        p.setActive(rs.getBoolean("active"));
        return p;
    }

    public boolean reduceStock(Connection conn, int productId, int quantity) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(
                "UPDATE products SET stock = stock - ? WHERE id = ? AND stock >= ?")) {
            stmt.setInt(1, quantity);
            stmt.setInt(2, productId);
            stmt.setInt(3, quantity);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean addStock(Connection conn, int productId, int quantity) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(
                "UPDATE products SET stock = stock + ? WHERE id = ?")) {
            stmt.setInt(1, quantity);
            stmt.setInt(2, productId);
            return stmt.executeUpdate() > 0;
        }
    }
}
