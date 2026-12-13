import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// CRUD produk: Laptop, PrebuiltPC, Peripheral (dukungan PCPart menyusul)
public class ProductDAO implements GenericDAO<Product> {
    private static final String COLUMNS = "category, name, description, item_condition, "
            + "selling_price, cost_price, stock, discount_percent, active";

    private String errorMessage;

    public String getErrorMessage() {
        return errorMessage;
    }

    @Override
    public boolean insert(Product product) {
        if (!isSupported(product)) {
            return false;
        }
        String sql = "INSERT INTO products (" + COLUMNS + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            fill(stmt, product);
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    product.setId(keys.getInt(1));
                }
            }
            return true;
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
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            errorMessage = e.getMessage();
            return null;
        }
    }

    // hanya produk yang masih aktif
    @Override
    public List<Product> findAll() {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT * FROM products WHERE active = TRUE AND category <> 'PC_PART' ORDER BY id";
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
    public boolean update(Product product) {
        if (!isSupported(product)) {
            return false;
        }
        String sql = "UPDATE products SET " + COLUMNS.replace(", ", " = ?, ") + " = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            fill(stmt, product);
            stmt.setInt(10, product.getId());
            return stmt.executeUpdate() > 0;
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

    private boolean isSupported(Product p) {
        if (p instanceof Laptop || p instanceof PrebuiltPC || p instanceof Peripheral) {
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
        } else {
            stmt.setString(1, "PERIPHERAL");
        }
        stmt.setString(2, p.getName());
        stmt.setString(3, p.getDescription());
        stmt.setString(4, p.getCondition());
        stmt.setDouble(5, p.getSellingPrice());
        stmt.setDouble(6, p.getCostPrice());
        stmt.setInt(7, p.getStock());
        stmt.setDouble(8, p.getDiscountPercent());
        stmt.setBoolean(9, p.isActive());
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
}
