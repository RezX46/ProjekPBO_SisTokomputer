import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// CRUD produk: Laptop, PrebuiltPC, Peripheral (PCPart menyusul di Sesi 3)
public class ProductDAO implements GenericDAO<Product> {
    private static final String COLUMNS = "category, name, item_condition, selling_price, cost_price, stock, "
            + "warranty_months, discount_percent, active, cpu_spec, ram_spec, storage_spec, gpu_spec, "
            + "screen_size, spec_description, case_info, psu_info, peripheral_type, connection_type";

    private String errorMessage;

    public String getErrorMessage() {
        return errorMessage;
    }

    @Override
    public boolean insert(Product product) {
        if (!isSupported(product)) {
            return false;
        }
        String sql = "INSERT INTO products (" + COLUMNS + ") "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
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
            stmt.setInt(20, product.getId());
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
        stmt.setString(2, p.getName());
        stmt.setString(3, p.getCondition().name());
        stmt.setDouble(4, p.getSellingPrice());
        stmt.setDouble(5, p.getCostPrice());
        stmt.setInt(6, p.getStock());
        stmt.setInt(7, p.getWarrantyMonths());
        stmt.setDouble(8, p.getDiscountPercent());
        stmt.setBoolean(9, p.isActive());

        // kolom khusus diisi NULL dulu, lalu ditimpa sesuai jenisnya
        for (int i = 10; i <= 19; i++) {
            stmt.setNull(i, Types.NULL);
        }

        if (p instanceof Laptop) {
            Laptop l = (Laptop) p;
            stmt.setString(1, "LAPTOP");
            stmt.setString(10, l.getCpuSpec());
            stmt.setString(11, l.getRamSpec());
            stmt.setString(12, l.getStorageSpec());
            stmt.setString(13, l.getGpuSpec());
            stmt.setDouble(14, l.getScreenSizeInch());
        } else if (p instanceof PrebuiltPC) {
            PrebuiltPC pc = (PrebuiltPC) p;
            stmt.setString(1, "PREBUILT");
            stmt.setString(15, pc.getSpecDescription());
            stmt.setString(16, pc.getCaseInfo());
            stmt.setString(17, pc.getPsuInfo());
        } else {
            Peripheral per = (Peripheral) p;
            stmt.setString(1, "PERIPHERAL");
            stmt.setString(18, per.getPeripheralType());
            stmt.setString(19, per.getConnectionType());
        }
    }

    private Product map(ResultSet rs) throws SQLException {
        Product p;
        switch (rs.getString("category")) {
            case "LAPTOP":
                Laptop l = new Laptop();
                l.setCpuSpec(rs.getString("cpu_spec"));
                l.setRamSpec(rs.getString("ram_spec"));
                l.setStorageSpec(rs.getString("storage_spec"));
                l.setGpuSpec(rs.getString("gpu_spec"));
                l.setScreenSizeInch(rs.getDouble("screen_size"));
                p = l;
                break;
            case "PREBUILT":
                PrebuiltPC pc = new PrebuiltPC();
                pc.setSpecDescription(rs.getString("spec_description"));
                pc.setCaseInfo(rs.getString("case_info"));
                pc.setPsuInfo(rs.getString("psu_info"));
                p = pc;
                break;
            case "PERIPHERAL":
                Peripheral per = new Peripheral();
                per.setPeripheralType(rs.getString("peripheral_type"));
                per.setConnectionType(rs.getString("connection_type"));
                p = per;
                break;
            default:
                return null;
        }
        p.setId(rs.getInt("id"));
        p.setName(rs.getString("name"));
        p.setCondition(ProductCondition.valueOf(rs.getString("item_condition")));
        p.setSellingPrice(rs.getDouble("selling_price"));
        p.setCostPrice(rs.getDouble("cost_price"));
        p.setStock(rs.getInt("stock"));
        p.setWarrantyMonths(rs.getInt("warranty_months"));
        p.setDiscountPercent(rs.getDouble("discount_percent"));
        p.setActive(rs.getBoolean("active"));
        return p;
    }
}
