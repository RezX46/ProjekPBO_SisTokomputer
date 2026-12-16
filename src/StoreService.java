import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;

// layer logika bisnis: menyatukan alur lintas DAO untuk GUI
public class StoreService {
    public static final String OK = "OK";

    private UserDAO userDAO;
    private ProductDAO productDAO;
    private VoucherDAO voucherDAO;
    private OrderDAO orderDAO;
    private CashTransactionDAO cashDAO;
    private String errorMessage;

    public StoreService() {
        this.userDAO = new UserDAO();
        this.productDAO = new ProductDAO();
        this.voucherDAO = new VoucherDAO();
        this.orderDAO = new OrderDAO();
        this.cashDAO = new CashTransactionDAO();
        this.errorMessage = null;
    }

    public String getErrorMessage() {
        return this.errorMessage;
    }

    // ================= Akun =================

    public User login(String username, String password) {
        this.errorMessage = null;
        if (isBlank(username) || isBlank(password)) {
            this.errorMessage = "Username dan password wajib diisi.";
            return null;
        }
        User user = this.userDAO.login(username.trim(), password);
        if (user == null) {
            this.errorMessage = "Username atau password salah.";
        }
        return user;
    }

    public boolean register(String username, String password, String fullName) {
        this.errorMessage = null;
        if (isBlank(username) || isBlank(password) || isBlank(fullName)) {
            this.errorMessage = "Username, password, dan nama lengkap wajib diisi.";
            return false;
        }
        if (this.userDAO.usernameExists(username.trim())) {
            this.errorMessage = "Username sudah dipakai.";
            return false;
        }
        Customer customer = new Customer(0, username.trim(), password, fullName.trim(), 0);
        if (!this.userDAO.insert(customer)) {
            this.errorMessage = this.userDAO.getErrorMessage();
            return false;
        }
        return true;
    }

    public boolean topUp(Customer customer, double amount) {
        this.errorMessage = null;
        if (customer == null || customer.getId() <= 0) {
            this.errorMessage = "Customer tidak valid.";
            return false;
        }
        if (amount <= 0) {
            this.errorMessage = "Nominal top-up harus lebih dari 0.";
            return false;
        }
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);
            if (!this.userDAO.addBalance(conn, customer.getId(), amount)) {
                return fail(conn, "Customer tidak ditemukan.");
            }
            double newBalance = this.userDAO.getBalance(conn, customer.getId());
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

    // Checkout: harga diambil ulang dari database, voucher divalidasi, saldo dipotong,
    // pesanan disimpan berstatus DIPROSES. Stok baru dikurangi saat Admin menerima pesanan.
    public boolean checkoutOrder(Customer customer, CustomerOrder order, Voucher voucher) {
        this.errorMessage = null;
        if (customer == null || customer.getId() <= 0) {
            this.errorMessage = "Customer tidak valid.";
            return false;
        }
        if (order == null || order.getItems().isEmpty()) {
            this.errorMessage = "Keranjang masih kosong.";
            return false;
        }

        ArrayList<OrderItem> items = new ArrayList<>();
        for (OrderItem item : order.getItems()) {
            if (item.getQuantity() <= 0) {
                this.errorMessage = "Jumlah item harus lebih dari 0.";
                return false;
            }
            Product product = this.productDAO.findById(item.getProductId());
            if (product == null) {
                this.errorMessage = "Produk tidak ditemukan.";
                return false;
            }
            if (!product.isActive()) {
                this.errorMessage = "Produk " + product.getName() + " sudah tidak tersedia.";
                return false;
            }
            OrderItem freshItem = new OrderItem(
                    product.getId(),
                    product.getName(),
                    item.getQuantity(),
                    product.calculateFinalPrice());
            items.add(freshItem);
        }

        double itemsSubtotal = 0;
        for (OrderItem item : items) {
            itemsSubtotal = itemsSubtotal + item.getSubtotal();
        }
        double assemblyFee = 0;
        if (order.isIncludeAssembly()) {
            assemblyFee = CustomPCBuild.DEFAULT_ASSEMBLY_FEE;
        }
        double subtotal = itemsSubtotal + assemblyFee;

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            String voucherCode = null;
            double discount = 0;
            if (voucher != null) {
                Voucher freshVoucher = this.voucherDAO.findByCode(conn, voucher.getCode(), false);
                if (freshVoucher == null) {
                    return fail(conn, "Voucher tidak ditemukan.");
                }
                String reason = freshVoucher.getInvalidReason();
                if (reason != null) {
                    return fail(conn, reason);
                }
                discount = freshVoucher.calculateDiscount(subtotal);
                voucherCode = freshVoucher.getCode();
            }

            double total = subtotal - discount;
            if (total < 0) {
                total = 0;
            }
            if (!this.userDAO.deductBalance(conn, customer.getId(), total)) {
                return fail(conn, "Saldo tidak cukup.");
            }

            order.setCustomerId(customer.getId());
            order.setItems(items);
            order.setTotalAmount(total);
            order.setDiscountAmount(discount);
            order.setVoucherCode(voucherCode);
            order.setStatus(CustomerOrder.STATUS_DIPROSES);
            this.orderDAO.insert(conn, order);

            double newBalance = this.userDAO.getBalance(conn, customer.getId());
            conn.commit();
            customer.setBalance(newBalance);
            return true;
        } catch (SQLException e) {
            return fail(conn, e.getMessage());
        } finally {
            closeQuietly(conn);
        }
    }

    // Admin menerima pesanan: stok berkurang, pemasukan dicatat di kas toko
    public String acceptOrder(int orderId) {
        this.errorMessage = null;
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            CustomerOrder order = this.orderDAO.findById(conn, orderId, true);
            if (order == null) {
                fail(conn, "Pesanan tidak ditemukan.");
                return this.errorMessage;
            }
            if (!CustomerOrder.STATUS_DIPROSES.equals(order.getStatus())) {
                fail(conn, "Pesanan ini sudah diproses.");
                return this.errorMessage;
            }
            for (OrderItem item : order.getItems()) {
                if (!this.productDAO.reduceStock(conn, item.getProductId(), item.getQuantity())) {
                    fail(conn, "Stok tidak mencukupi: " + item.getProductName());
                    return this.errorMessage;
                }
            }
            this.orderDAO.updateStatus(conn, orderId, CustomerOrder.STATUS_DITERIMA);
            CashTransaction income = new CashTransaction(
                    CashTransaction.ORDER_INCOME,
                    order.getTotalAmount(),
                    "Pesanan #" + orderId);
            this.cashDAO.insert(conn, income);
            conn.commit();
            return OK;
        } catch (SQLException e) {
            fail(conn, e.getMessage());
            return this.errorMessage;
        } finally {
            closeQuietly(conn);
        }
    }

    // Admin menolak pesanan tanpa alasan khusus
    public boolean rejectOrder(int orderId) {
        return rejectOrder(orderId, "");
    }

    // Admin menolak pesanan beserta alasan penolakan, saldo customer dikembalikan
    public boolean rejectOrder(int orderId, String reason) {
        this.errorMessage = null;
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            CustomerOrder order = this.orderDAO.findById(conn, orderId, true);
            if (order == null) {
                return fail(conn, "Pesanan tidak ditemukan.");
            }
            if (!CustomerOrder.STATUS_DIPROSES.equals(order.getStatus())) {
                return fail(conn, "Pesanan ini sudah diproses.");
            }

            String updatedNotes = order.getNotes();
            if (reason != null && !reason.trim().isEmpty()) {
                String cleanReason = reason.trim();
                if (updatedNotes == null || updatedNotes.isEmpty()) {
                    updatedNotes = "Alasan ditolak: " + cleanReason;
                } else {
                    updatedNotes = updatedNotes + " | Alasan ditolak: " + cleanReason;
                }
            }

            this.orderDAO.updateStatusAndNotes(conn, orderId, CustomerOrder.STATUS_DITOLAK, updatedNotes);
            if (!this.userDAO.addBalance(conn, order.getCustomerId(), order.getTotalAmount())) {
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

    public boolean restockFromSupplier(int productId, int quantity) {
        this.errorMessage = null;
        if (quantity <= 0) {
            this.errorMessage = "Jumlah restock harus lebih dari 0.";
            return false;
        }
        Product product = this.productDAO.findById(productId);
        if (product == null || !product.isActive()) {
            this.errorMessage = "Produk tidak ditemukan.";
            return false;
        }
        if (product.isUsed()) {
            this.errorMessage = "Restock dari supplier hanya berlaku untuk produk kondisi BARU.";
            return false;
        }

        double total = product.getCostPrice() * quantity;
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            if (this.cashDAO.getBalance(conn) < total) {
                return fail(conn, "Kas toko tidak mencukupi.");
            }
            if (!this.productDAO.addStock(conn, productId, quantity)) {
                return fail(conn, "Gagal menambah stok produk.");
            }
            CashTransaction expense = new CashTransaction(
                    CashTransaction.SUPPLIER_RESTOCK,
                    -total,
                    "Restock supplier: " + quantity + "x " + product.getName());
            this.cashDAO.insert(conn, expense);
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
        return this.cashDAO.getBalance();
    }

    public double getTotalIncome() {
        return this.cashDAO.getTotalIncome();
    }

    public double getTotalExpense() {
        return this.cashDAO.getTotalExpense();
    }

    public double getNetProfit() {
        return this.cashDAO.getNetProfit();
    }

    // ================= Helper =================

    private boolean isBlank(String text) {
        if (text == null) {
            return true;
        }
        return text.trim().isEmpty();
    }

    private boolean fail(Connection conn, String message) {
        this.errorMessage = message;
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
