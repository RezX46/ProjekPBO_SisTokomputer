import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

// Dashboard Admin: 4 Tab (Produk & Restock, Pesanan, Voucher, Kas Toko)
public class AdminFrame extends BaseFrame {
    private static final String[] PRODUCT_TYPES = {
            "Laptop", "PC Pre-built", "Peripheral",
            "CPU", "Motherboard", "CPU Cooler", "RAM", "GPU", "Storage", "PSU", "Casing"
    };

    private Admin admin;
    private CashTransactionDAO cashDAO = new CashTransactionDAO();
    private VoucherTimerThread voucherTimerThread = null;

    private JLabel headerCashLabel = new JLabel("Kas Toko: Rp 0");
    private JTabbedPane tabs = new JTabbedPane();

    private ArrayList<Product> allProducts = new ArrayList<>();
    private ArrayList<Product> filteredProducts = new ArrayList<>();
    private ArrayList<CustomerOrder> allOrders = new ArrayList<>();
    private ArrayList<CustomerOrder> filteredOrders = new ArrayList<>();
    private ArrayList<User> allUsers = new ArrayList<>();
    private ArrayList<Voucher> allVouchers = new ArrayList<>();
    private ArrayList<CashTransaction> allCashTx = new ArrayList<>();

    private JTextField searchField = new JTextField(14);
    private JComboBox<String> catFilter = new JComboBox<>(CATEGORY_FILTERS);
    private JComboBox<String> condFilter = new JComboBox<>(new String[] { "Semua", "BARU", "BEKAS" });
    private DefaultTableModel prodModel;
    private JTable prodTable;

    private JComboBox<String> orderFilter = new JComboBox<>(new String[] { "Semua", "DIPROSES", "DITERIMA", "DITOLAK" });
    private DefaultTableModel orderModel;
    private JTable orderTable;

    private DefaultTableModel voucherModel;
    private JTable voucherTable;

    private JLabel cashSummaryLabel = new JLabel("Saldo Kas: Rp 0");
    private DefaultTableModel cashModel;
    private JTable cashTable;

    public AdminFrame(Admin admin) {
        super("SisTokomputer - Admin");
        this.admin = admin;

        this.prodModel = createTableModel(new String[] {
                "ID", "Nama Produk", "Kategori", "Kondisi", "Harga Modal", "Harga Jual", "Stok"
        });
        this.prodTable = new JTable(this.prodModel);
        setColumnWidths(this.prodTable, 45, 260, 165, 70, 115, 115, 55);
        this.prodTable.getColumnModel().getColumn(0).setMaxWidth(60);

        this.orderModel = createTableModel(new String[] { "No.", "Customer", "Tanggal", "Total", "Status" });
        this.orderTable = new JTable(this.orderModel);
        this.voucherModel = createTableModel(new String[] {
                "Kode Voucher", "Diskon", "Batas Waktu", "Sisa Waktu", "Status"
        });
        this.voucherTable = new JTable(this.voucherModel);
        this.cashModel = createTableModel(new String[] { "ID", "Tanggal", "Tipe", "Nominal", "Catatan" });
        this.cashTable = new JTable(this.cashModel);

        add(buildHeader(), BorderLayout.NORTH);
        this.tabs.addTab("Produk & Restock", buildProductTab());
        this.tabs.addTab("Pesanan (0)", buildOrderTab());
        this.tabs.addTab("Voucher", buildVoucherTab());
        this.tabs.addTab("Kas Toko", buildCashTab());
        add(this.tabs, BorderLayout.CENTER);

        loadAllSync();
        startThreads();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> doLogout());
        header.add(new JLabel("Admin: " + this.admin.getFullName() + " |"));
        header.add(this.headerCashLabel);
        header.add(logoutBtn);
        return header;
    }

    private JPanel buildProductTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        addButton(bottom, "Tambah", () -> openProductForm(null));
        addButton(bottom, "Edit", this::editSelectedProduct);
        addButton(bottom, "Hapus", this::deleteSelectedProduct);
        addButton(bottom, "Restock Supplier", this::restockSelectedProduct);

        panel.add(buildFilterBar(this.searchField, this.catFilter, this.condFilter, this::applyProductFilter),
                BorderLayout.NORTH);
        panel.add(new JScrollPane(this.prodTable), BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildOrderTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        this.orderFilter.addActionListener(e -> applyOrderFilter());
        bar.add(new JLabel("Status:"));
        bar.add(this.orderFilter);
        addButton(bar, "Lihat Struk", this::showOrderDetail);
        addButton(bar, "Terima Pesanan", this::acceptSelectedOrder);
        addButton(bar, "Tolak Pesanan", this::rejectSelectedOrder);

        panel.add(bar, BorderLayout.NORTH);
        panel.add(new JScrollPane(this.orderTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildVoucherTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        addButton(top, "Buat Voucher", this::openCreateVoucherForm);
        addButton(top, "Nonaktifkan", this::deactivateSelectedVoucher);
        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(this.voucherTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildCashTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        top.add(this.cashSummaryLabel);
        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(this.cashTable), BorderLayout.CENTER);
        return panel;
    }

    private void addButton(JPanel panel, String text, Runnable action) {
        JButton btn = new JButton(text);
        btn.addActionListener(e -> action.run());
        panel.add(btn);
    }

    // ==================== PRODUK & RESTOCK ====================

    private void applyProductFilter() {
        Product prev = getSelected(this.prodTable, this.filteredProducts, null);
        int prevId = prev != null ? prev.getId() : -1;

        String query = this.searchField.getText();
        String cat = (String) this.catFilter.getSelectedItem();
        String cond = (String) this.condFilter.getSelectedItem();

        this.filteredProducts = new ArrayList<>();
        this.prodModel.setRowCount(0);
        int selectedRow = -1;
        for (Product p : this.allProducts) {
            if (p.matchesFilter(query, cat, cond)) {
                this.filteredProducts.add(p);
                this.prodModel.addRow(new Object[] {
                        p.getId(), p.getName(), p.getDisplayCategory(), p.getCondition(),
                        CurrencyFormatter.formatRupiah(p.getCostPrice()),
                        CurrencyFormatter.formatRupiah(p.getSellingPrice()), p.getStock()
                });
                if (p.getId() == prevId) selectedRow = this.filteredProducts.size() - 1;
            }
        }
        restoreSelection(this.prodTable, selectedRow);
    }

    private void editSelectedProduct() {
        Product p = getSelected(this.prodTable, this.filteredProducts, "Pilih produk yang ingin diedit.");
        if (p != null) openProductForm(p);
    }

    private void deleteSelectedProduct() {
        Product p = getSelected(this.prodTable, this.filteredProducts, "Pilih produk yang ingin dihapus.");
        if (p == null) return;
        int confirm = JOptionPane.showConfirmDialog(this, "Hapus \"" + p.getName() + "\"?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (this.productDAO.delete(p.getId())) loadAllSync();
            else JOptionPane.showMessageDialog(this, this.productDAO.getErrorMessage());
        }
    }

    private void restockSelectedProduct() {
        Product p = getSelected(this.prodTable, this.filteredProducts, "Pilih produk BARU untuk di-restock.");
        if (p == null) return;
        if (p.isUsed()) {
            JOptionPane.showMessageDialog(this, "Restock supplier hanya untuk produk BARU.");
            return;
        }
        String input = JOptionPane.showInputDialog(this, "Produk: " + p.getName() + "\nHarga modal: "
                + CurrencyFormatter.formatRupiah(p.getCostPrice()) + "\nJumlah unit restock:");
        if (input == null || input.trim().isEmpty()) return;
        try {
            int qty = Integer.parseInt(input.trim());
            if (this.service.restockFromSupplier(p.getId(), qty)) {
                loadAllSync();
                JOptionPane.showMessageDialog(this, "Restock berhasil! +" + qty + " unit.");
            } else {
                JOptionPane.showMessageDialog(this, this.service.getErrorMessage());
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Masukkan angka bulat yang valid.");
        }
    }

    private void openProductForm(Product existing) {
        boolean isEdit = existing != null;
        JComboBox<String> typeCb = new JComboBox<>(PRODUCT_TYPES);
        JTextField nameField = new JTextField();
        JTextField descField = new JTextField();
        JComboBox<String> condCb = new JComboBox<>(new String[] { "BARU", "BEKAS" });
        JTextField costField = new JTextField("0");
        JTextField sellField = new JTextField("0");
        JTextField stockField = new JTextField("0");
        JTextField tdpField = new JTextField("0");

        if (isEdit) {
            if (existing instanceof PCPart) {
                typeCb.setSelectedItem(((PCPart) existing).getPartType());
                tdpField.setText(String.valueOf(((PCPart) existing).getTdpWatt()));
            } else {
                typeCb.setSelectedItem(existing.getCategory());
            }
            typeCb.setEnabled(false);
            nameField.setText(existing.getName());
            descField.setText(existing.getDescription());
            condCb.setSelectedItem(existing.getCondition());
            costField.setText(String.format("%.0f", existing.getCostPrice()));
            sellField.setText(String.format("%.0f", existing.getSellingPrice()));
            stockField.setText(String.valueOf(existing.getStock()));
        }

        JPanel form = new JPanel(new GridLayout(8, 2, 6, 6));
        addFormRow(form, "Jenis Produk:", typeCb);
        addFormRow(form, "Nama Produk:", nameField);
        addFormRow(form, "Deskripsi:", descField);
        addFormRow(form, "Kondisi:", condCb);
        addFormRow(form, "Harga Modal:", costField);
        addFormRow(form, "Harga Jual:", sellField);
        addFormRow(form, "Stok:", stockField);
        addFormRow(form, "Watt (khusus PC Part):", tdpField);

        int res = JOptionPane.showConfirmDialog(this, form, isEdit ? "Edit Produk" : "Tambah Produk",
                JOptionPane.OK_CANCEL_OPTION);
        if (res != JOptionPane.OK_OPTION) return;
        try {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nama produk wajib diisi.");
                return;
            }
            Product product = buildProduct(isEdit ? existing.getId() : 0, (String) typeCb.getSelectedItem(), name,
                    descField.getText().trim(), (String) condCb.getSelectedItem(),
                    Double.parseDouble(sellField.getText().trim()), Double.parseDouble(costField.getText().trim()),
                    Integer.parseInt(stockField.getText().trim()), Integer.parseInt(tdpField.getText().trim()));
            if (isEdit ? this.productDAO.update(product) : this.productDAO.insert(product)) loadAllSync();
            else JOptionPane.showMessageDialog(this, this.productDAO.getErrorMessage());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Pastikan angka harga, stok, dan watt valid.");
        }
    }

    private Product buildProduct(int id, String type, String name, String desc, String cond, double sell, double cost,
            int stock, int tdp) {
        if ("Laptop".equals(type)) return new Laptop(id, name, desc, cond, sell, cost, stock);
        if ("PC Pre-built".equals(type)) return new PrebuiltPC(id, name, desc, cond, sell, cost, stock);
        if ("Peripheral".equals(type)) return new Peripheral(id, name, desc, cond, sell, cost, stock);
        return new PCPart(id, type, name, desc, cond, sell, cost, stock, tdp);
    }

    // ==================== PESANAN, VOUCHER, & KAS ====================

    private void applyOrderFilter() {
        CustomerOrder prev = getSelected(this.orderTable, this.filteredOrders, null);
        int prevId = prev != null ? prev.getId() : -1;

        String filter = (String) this.orderFilter.getSelectedItem();
        this.filteredOrders = new ArrayList<>();
        this.orderModel.setRowCount(0);
        int pendingCount = 0;
        int selectedRow = -1;

        for (CustomerOrder o : this.allOrders) {
            if (CustomerOrder.STATUS_DIPROSES.equals(o.getStatus())) pendingCount++;
            if ("Semua".equals(filter) || o.getStatus().equalsIgnoreCase(filter)) {
                this.filteredOrders.add(o);
                this.orderModel.addRow(new Object[] {
                        "#" + o.getId(), findCustomerName(o.getCustomerId()),
                        formatDate(o.getCreatedAt()), CurrencyFormatter.formatRupiah(o.getTotalAmount()), o.getStatus()
                });
                if (o.getId() == prevId) selectedRow = this.filteredOrders.size() - 1;
            }
        }
        this.tabs.setTitleAt(1, "Pesanan (" + pendingCount + ")");
        restoreSelection(this.orderTable, selectedRow);
    }

    private void showOrderDetail() {
        CustomerOrder o = getSelected(this.orderTable, this.filteredOrders, "Pilih pesanan terlebih dahulu.");
        if (o == null) return;
        showTextDialog("Detail Pesanan #" + o.getId(),
                "Customer: " + findCustomerName(o.getCustomerId()) + "\n\n" + o.generateSimpleReceipt());
    }

    private void acceptSelectedOrder() {
        CustomerOrder o = getSelected(this.orderTable, this.filteredOrders, "Pilih pesanan terlebih dahulu.");
        if (o == null) return;
        String result = this.service.acceptOrder(o.getId());
        if (StoreService.OK.equals(result)) {
            loadAllSync();
            JOptionPane.showMessageDialog(this, "Pesanan #" + o.getId() + " DITERIMA.");
        } else {
            JOptionPane.showMessageDialog(this, result);
        }
    }

    private void rejectSelectedOrder() {
        CustomerOrder o = getSelected(this.orderTable, this.filteredOrders, "Pilih pesanan terlebih dahulu.");
        if (o == null) return;
        String reason = JOptionPane.showInputDialog(this, "Alasan penolakan pesanan #" + o.getId() + " (opsional):");
        if (reason == null) return;
        if (this.service.rejectOrder(o.getId(), reason)) {
            loadAllSync();
            JOptionPane.showMessageDialog(this, "Pesanan #" + o.getId() + " DITOLAK dan saldo dikembalikan.");
        } else {
            JOptionPane.showMessageDialog(this, this.service.getErrorMessage());
        }
    }

    private void refreshVoucherTable() {
        Voucher prev = getSelected(this.voucherTable, this.allVouchers, null);
        int prevId = prev != null ? prev.getId() : -1;

        this.voucherModel.setRowCount(0);
        int selectedRow = -1;
        for (int i = 0; i < this.allVouchers.size(); i++) {
            Voucher v = this.allVouchers.get(i);
            boolean expired = !v.isActive() || v.isExpired();
            String expText = v.getExpiresAt() != null ? formatDate(v.getExpiresAt(), FULL_FMT) : "Tanpa batas";
            String remText = expired ? "0 dtk" : (v.getExpiresAt() == null ? "-" : v.getRemainingSeconds() + " dtk");
            this.voucherModel.addRow(new Object[] {
                    v.getCode(), String.format("%.0f%%", v.getDiscountPercent()),
                    expText, remText, expired ? "HABIS" : "AKTIF"
            });
            if (v.getId() == prevId) selectedRow = i;
        }
        restoreSelection(this.voucherTable, selectedRow);
    }

    private void openCreateVoucherForm() {
        JTextField codeField = new JTextField();
        JTextField pctField = new JTextField("15");
        JTextField durField = new JTextField("60");

        JPanel form = new JPanel(new GridLayout(3, 2, 6, 6));
        addFormRow(form, "Kode Voucher:", codeField);
        addFormRow(form, "Diskon (%):", pctField);
        addFormRow(form, "Durasi (detik, 0=tanpa batas):", durField);

        if (JOptionPane.showConfirmDialog(this, form, "Buat Voucher",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            String code = codeField.getText().trim().toUpperCase();
            double pct = Double.parseDouble(pctField.getText().trim());
            int dur = Integer.parseInt(durField.getText().trim());
            if (code.isEmpty() || pct <= 0 || pct > 100) {
                JOptionPane.showMessageDialog(this, "Kode wajib diisi dan diskon harus 1 - 100%.");
                return;
            }
            if (this.voucherDAO.insert(Voucher.createWithDuration(code, pct, dur))) loadAllSync();
            else JOptionPane.showMessageDialog(this, this.voucherDAO.getErrorMessage());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Masukkan angka yang valid.");
        }
    }

    private void deactivateSelectedVoucher() {
        Voucher v = getSelected(this.voucherTable, this.allVouchers, null);
        if (v != null && this.voucherDAO.delete(v.getId())) loadAllSync();
    }

    private void refreshCash(double balance, double income, double expense, double profit) {
        this.headerCashLabel.setText("Kas Toko: " + CurrencyFormatter.formatRupiah(balance));
        this.cashSummaryLabel.setText("Saldo Kas: " + CurrencyFormatter.formatRupiah(balance)
                + " | Pemasukan: " + CurrencyFormatter.formatRupiah(income)
                + " | Pengeluaran: " + CurrencyFormatter.formatRupiah(expense)
                + " | Laba Bersih: " + CurrencyFormatter.formatRupiah(profit));
        this.cashModel.setRowCount(0);
        for (CashTransaction tx : this.allCashTx) {
            this.cashModel.addRow(new Object[] {
                    "#" + tx.getId(), formatDate(tx.getCreatedAt()), tx.getType(),
                    CurrencyFormatter.formatRupiah(tx.getAmount()), tx.getNotes()
            });
        }
    }

    // ==================== SYNC & THREADS ====================

    private void loadAllSync() {
        applyAll(this.productDAO.findAll(), this.orderDAO.findAll(), this.userDAO.findAll(),
                this.voucherDAO.findAll(), this.cashDAO.findAll(),
                this.service.getStoreCashBalance(), this.service.getTotalIncome(),
                this.service.getTotalExpense(), this.service.getNetProfit());
    }

    private void startThreads() {
        this.voucherTimerThread = new VoucherTimerThread(() -> {
            for (Voucher v : this.allVouchers) {
                if (v.isActive() && v.isExpired()) v.setActive(false);
            }
            refreshVoucherTable();
        });
        this.voucherTimerThread.start();

        this.autoSyncThread = new AutoSyncThread(4000, () -> {
            List<Product> products = this.productDAO.findAll();
            List<CustomerOrder> orders = this.orderDAO.findAll();
            List<User> users = this.userDAO.findAll();
            List<Voucher> vouchers = this.voucherDAO.findAll();
            List<CashTransaction> cashTx = this.cashDAO.findAll();
            double bal = this.service.getStoreCashBalance();
            double inc = this.service.getTotalIncome();
            double exp = this.service.getTotalExpense();
            double prof = this.service.getNetProfit();
            SwingUtilities.invokeLater(() -> applyAll(products, orders, users, vouchers, cashTx, bal, inc, exp, prof));
        });
        this.autoSyncThread.start();
    }

    private void applyAll(List<Product> products, List<CustomerOrder> orders, List<User> users,
            List<Voucher> vouchers, List<CashTransaction> cashTx,
            double balance, double income, double expense, double profit) {
        this.allProducts = new ArrayList<>(products);
        this.allOrders = new ArrayList<>(orders);
        this.allUsers = new ArrayList<>(users);
        this.allVouchers = new ArrayList<>(vouchers);
        this.allCashTx = new ArrayList<>(cashTx);
        applyProductFilter();
        applyOrderFilter();
        refreshVoucherTable();
        refreshCash(balance, income, expense, profit);
    }

    @Override
    protected void stopThreads() {
        if (this.voucherTimerThread != null) this.voucherTimerThread.stopTimer();
        super.stopThreads();
    }

    private String findCustomerName(int id) {
        for (User u : this.allUsers) {
            if (u.getId() == id) return u.getFullName() + " (" + u.getUsername() + ")";
        }
        return "Customer #" + id;
    }
}
