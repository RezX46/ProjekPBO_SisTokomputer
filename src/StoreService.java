import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;

// layer logika bisnis: menyatukan alur lintas DAO supaya GUI cukup memanggil method di sini.
// Setiap alur yang mengubah lebih dari satu tabel dijalankan dalam SATU transaksi
// (semua berhasil, atau semua dibatalkan).
public class StoreService {
    public static final String OK = "OK";

    private final UserDAO userDAO = new UserDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final VoucherDAO voucherDAO = new VoucherDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final CashTransactionDAO cashDAO = new CashTransactionDAO();
    private final CompatibilityEngine compatibilityEngine = new CompatibilityEngine();

    private String errorMessage;

    // pesan kesalahan dari method boolean terakhir yang gagal
    public String getErrorMessage() {
        return errorMessage;
    }

    // ================= Akun =================

    // null jika username/password salah
    public User login(String username, String password) {
        errorMessage = null;
        if (isBlank(username) || isBlank(password)) {
            errorMessage = "Username dan password wajib diisi.";
            return null;
        }
        User user = userDAO.login(username.trim(), password);
        if (user == null) {
            errorMessage = "Username atau password salah.";
        }
        return user;
    }

    // mendaftarkan akun Customer baru (saldo awal 0)
    public boolean register(String username, String password, String fullName) {
        errorMessage = null;
        if (isBlank(username) || isBlank(password) || isBlank(fullName)) {
            errorMessage = "Username, password, dan nama lengkap wajib diisi.";
            return false;
        }
        if (userDAO.usernameExists(username.trim())) {
            errorMessage = "Username sudah dipakai.";
            return false;
        }
        Customer customer = new Customer(0, username.trim(), password, fullName.trim(), 0);
        if (!userDAO.insert(customer)) {
            errorMessage = userDAO.getErrorMessage();
            return false;
        }
        return true;
    }

    // top-up saldo instan (simulasi), saldo di object Customer ikut diperbarui
    public boolean topUp(Customer customer, double amount) {
        errorMessage = null;
        if (customer == null || customer.getId() <= 0) {
            errorMessage = "Customer tidak valid.";
            return false;
        }
        if (amount <= 0) {
            errorMessage = "Nominal top-up harus lebih dari 0.";
            return false;
        }
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);
            if (!userDAO.addBalance(conn, customer.getId(), amount)) {
                return fail(conn, "Customer tidak ditemukan.");
            }
            double newBalance = userDAO.getBalance(conn, customer.getId());
            conn.commit();
            customer.setBalance(newBalance);
            return true;
        } catch (SQLException e) {
            return fail(conn, e.getMessage());
        } finally {
            closeQuietly(conn);
        }
    }

    // ================= Pesanan =================

    // Checkout: harga diambil ulang dari database, voucher divalidasi, saldo langsung dipotong,
    // pesanan disimpan berstatus DIPROSES. Stok BELUM dikurangi (dicek saat Admin menerima).
    // Pesanan tetap bisa dibuat walau ada part yang tidak kompatibel, hanya diberi flag peringatan.
    public boolean checkoutOrder(Customer customer, CustomerOrder order, Voucher voucher) {
        errorMessage = null;
        if (customer == null || customer.getId() <= 0) {
            errorMessage = "Customer tidak valid.";
            return false;
        }
        if (order == null || order.getItems().isEmpty()) {
            errorMessage = "Keranjang masih kosong.";
            return false;
        }

        ArrayList<OrderItem> items = new ArrayList<>();
        ArrayList<PCPart> parts = new ArrayList<>();
        for (OrderItem item : order.getItems()) {
            if (item.getQuantity() <= 0) {
                errorMessage = "Jumlah item harus lebih dari 0.";
                return false;
            }
            Product product = productDAO.findById(item.getProductId());
            if (product == null) {
                errorMessage = "Produk tidak ditemukan.";
                return false;
            }
            if (!product.isActive()) {
                errorMessage = "Produk " + product.getName() + " sudah tidak tersedia.";
                return false;
            }
            items.add(new OrderItem(product.getId(), product.getName(), item.getQuantity(),
                    product.calculateFinalPrice()));
            if (product instanceof PCPart) {
                parts.add((PCPart) product);
            }
        }

        double itemsSubtotal = 0;
        for (OrderItem item : items) {
            itemsSubtotal += item.getSubtotal();
        }
        double assemblyFee = order.isIncludeAssembly() ? CustomPCBuild.DEFAULT_ASSEMBLY_FEE : 0;
        double subtotal = itemsSubtotal + assemblyFee;
        boolean hasWarning = !compatibilityEngine.evaluate(parts).isEmpty();

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            String voucherCode = null;
            double discount = 0;
            if (voucher != null) {
                Voucher fresh = voucherDAO.findByCode(conn, voucher.getCode(), false);
                if (fresh == null) {
                    return fail(conn, "Voucher tidak ditemukan.");
                }
                String reason = fresh.getInvalidReason();
                if (reason != null) {
                    return fail(conn, reason);
                }
                discount = fresh.calculateDiscount(subtotal);
                voucherCode = fresh.getCode();
            }

            double total = Math.max(0, subtotal - discount);
            if (!userDAO.deductBalance(conn, customer.getId(), total)) {
                return fail(conn, "Saldo tidak cukup.");
            }

            order.setCustomerId(customer.getId());
            order.setItems(items);
            order.setTotalAmount(total);
            order.setDiscountAmount(discount);
            order.setVoucherCode(voucherCode);
            order.setHasCompatibilityWarning(hasWarning);
            order.setStatus(CustomerOrder.STATUS_DIPROSES);
            orderDAO.insert(conn, order);

            double newBalance = userDAO.getBalance(conn, customer.getId());
            conn.commit();
            customer.setBalance(newBalance);
            return true;
        } catch (SQLException e) {
            return fail(conn, e.getMessage());
        } finally {
            closeQuietly(conn);
        }
    }

    // Admin menerima pesanan. Mengembalikan OK jika berhasil, selain itu pesan kesalahan
    // (mis. "Stok tidak mencukupi: ..."). Jika ada 1 item saja yang stoknya kurang, tidak ada
    // perubahan apa pun yang tersimpan.
    public String acceptOrder(int orderId) {
        errorMessage = null;
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            CustomerOrder order = orderDAO.findById(conn, orderId, true);
            if (order == null) {
                fail(conn, "Pesanan tidak ditemukan.");
                return errorMessage;
            }
            if (!CustomerOrder.STATUS_DIPROSES.equals(order.getStatus())) {
                fail(conn, "Pesanan ini sudah diproses.");
                return errorMessage;
            }
            for (OrderItem item : order.getItems()) {
                if (!productDAO.reduceStock(conn, item.getProductId(), item.getQuantity())) {
                    fail(conn, "Stok tidak mencukupi: " + item.getProductName());
                    return errorMessage;
                }
            }
            orderDAO.updateStatus(conn, orderId, CustomerOrder.STATUS_DITERIMA);
            cashDAO.insert(conn, new CashTransaction(CashTransaction.ORDER_INCOME,
                    order.getTotalAmount(), "Pesanan #" + orderId));
            conn.commit();
            return OK;
        } catch (SQLException e) {
            fail(conn, e.getMessage());
            return errorMessage;
        } finally {
            closeQuietly(conn);
        }
    }

    // Admin menolak pesanan: saldo customer dikembalikan, stok tidak disentuh
    public boolean rejectOrder(int orderId) {
        errorMessage = null;
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            CustomerOrder order = orderDAO.findById(conn, orderId, true);
            if (order == null) {
                return fail(conn, "Pesanan tidak ditemukan.");
            }
            if (!CustomerOrder.STATUS_DIPROSES.equals(order.getStatus())) {
                return fail(conn, "Pesanan ini sudah diproses.");
            }
            orderDAO.updateStatus(conn, orderId, CustomerOrder.STATUS_DITOLAK);
            if (!userDAO.addBalance(conn, order.getCustomerId(), order.getTotalAmount())) {
                return fail(conn, "Customer tidak ditemukan.");
            }
            conn.commit();
            return true;
        } catch (SQLException e) {
            return fail(conn, e.getMessage());
        } finally {
            closeQuietly(conn);
        }
    }

    // ================= Restock dari Supplier =================

    // Restock resmi dari supplier (tanpa objek Supplier, stok supplier dianggap unlimited):
    // khusus produk BARU, biaya dihitung pakai harga modal (costPrice * quantity),
    // kas toko berkurang, dan stok produk bertambah.
    public boolean restockFromSupplier(int productId, int quantity) {
        errorMessage = null;
        if (quantity <= 0) {
            errorMessage = "Jumlah restock harus lebih dari 0.";
            return false;
        }
        Product product = productDAO.findById(productId);
        if (product == null || !product.isActive()) {
            errorMessage = "Produk tidak ditemukan.";
            return false;
        }
        if (product.isUsed()) {
            errorMessage = "Restock dari supplier hanya berlaku untuk produk kondisi BARU.";
            return false;
        }

        double total = product.getCostPrice() * quantity;
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            if (cashDAO.getBalance(conn) < total) {
                return fail(conn, "Kas toko tidak mencukupi.");
            }
            if (!productDAO.addStock(conn, productId, quantity)) {
                return fail(conn, "Gagal menambah stok produk.");
            }
            cashDAO.insert(conn, new CashTransaction(CashTransaction.SUPPLIER_RESTOCK, -total,
                    "Restock supplier: " + quantity + "x " + product.getName()));
            conn.commit();
            return true;
        } catch (SQLException e) {
            return fail(conn, e.getMessage());
        } finally {
            closeQuietly(conn);
        }
    }

    // ================= Kas toko =================

    public double getStoreCashBalance() {
        return cashDAO.getBalance();
    }

    public double getTotalIncome() {
        return cashDAO.getTotalIncome();
    }

    public double getTotalExpense() {
        return cashDAO.getTotalExpense();
    }

    public double getNetProfit() {
        return cashDAO.getNetProfit();
    }

    // ================= Helper =================

    private boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }

    // membatalkan transaksi, mencatat pesan kesalahan, dan mengembalikan false
    private boolean fail(Connection conn, String message) {
        errorMessage = message;
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
        }
        return false;
    }

    private void closeQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException ignored) {
            }
        }
    }
}
