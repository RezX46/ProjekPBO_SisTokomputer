import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

// Dashboard Admin: 4 Tab (Produk & Restock, Pesanan, Voucher, Kas Toko)
public class AdminFrame extends JFrame {
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
    private static final DateTimeFormatter FULL_FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
    private static final String[] PRODUCT_TYPES = {
            "Laptop", "PC Pre-built", "Peripheral",
            "CPU", "Motherboard", "CPU Cooler", "RAM", "GPU", "Storage", "PSU", "Casing"
    };
    private static final String[] CATEGORY_FILTERS = {
            "Semua", "Laptop", "PC Pre-built", "Peripheral", "PC Part (Semua)",
            "CPU", "Motherboard", "CPU Cooler", "RAM", "GPU", "Storage", "PSU", "Casing"
    };

    private Admin admin;
    private StoreService service;
    private ProductDAO productDAO;
    private OrderDAO orderDAO;
    private UserDAO userDAO;
    private VoucherDAO voucherDAO;
    private CashTransactionDAO cashDAO;
    private VoucherTimerThread voucherTimerThread;
    private AutoSyncThread autoSyncThread;

    private JLabel headerCashLabel;
    private JTabbedPane tabs;

    private ArrayList<Product> allProducts;
    private ArrayList<Product> filteredProducts;
    private ArrayList<CustomerOrder> allOrders;
    private ArrayList<CustomerOrder> filteredOrders;
    private ArrayList<User> allUsers;
    private ArrayList<Voucher> allVouchers;
    private ArrayList<CashTransaction> allCashTx;

    private JTextField searchField;
    private JComboBox<String> catFilter;
    private JComboBox<String> condFilter;
    private DefaultTableModel prodModel;
    private JTable prodTable;

    private JComboBox<String> orderFilter;
    private DefaultTableModel orderModel;
    private JTable orderTable;

    private DefaultTableModel voucherModel;
    private JTable voucherTable;

    private JLabel cashSummaryLabel;
    private DefaultTableModel cashModel;
    private JTable cashTable;

    public AdminFrame(Admin admin) {
        this.admin = admin;
        this.service = new StoreService();
        this.productDAO = new ProductDAO();
        this.orderDAO = new OrderDAO();
        this.userDAO = new UserDAO();
        this.voucherDAO = new VoucherDAO();
        this.cashDAO = new CashTransactionDAO();
        this.voucherTimerThread = null;
        this.autoSyncThread = null;

        this.headerCashLabel = new JLabel("Kas Toko: Rp 0");
        this.tabs = new JTabbedPane();

        this.allProducts = new ArrayList<>();
        this.filteredProducts = new ArrayList<>();
        this.allOrders = new ArrayList<>();
        this.filteredOrders = new ArrayList<>();
        this.allUsers = new ArrayList<>();
        this.allVouchers = new ArrayList<>();
        this.allCashTx = new ArrayList<>();

        this.searchField = new JTextField(14);
        this.catFilter = new JComboBox<>(CATEGORY_FILTERS);
        this.condFilter = new JComboBox<>(new String[] { "Semua", "BARU", "BEKAS" });
        this.prodModel = createTableModel(new String[] {
                "ID", "Nama Produk", "Kategori", "Kondisi", "Harga Modal", "Harga Jual", "Stok"
        });
        this.prodTable = new JTable(this.prodModel);
        this.prodTable.getColumnModel().getColumn(0).setPreferredWidth(45);
        this.prodTable.getColumnModel().getColumn(0).setMaxWidth(60);
        this.prodTable.getColumnModel().getColumn(1).setPreferredWidth(260);
        this.prodTable.getColumnModel().getColumn(2).setPreferredWidth(165);
        this.prodTable.getColumnModel().getColumn(3).setPreferredWidth(70);
        this.prodTable.getColumnModel().getColumn(4).setPreferredWidth(115);
        this.prodTable.getColumnModel().getColumn(5).setPreferredWidth(115);
        this.prodTable.getColumnModel().getColumn(6).setPreferredWidth(55);

        this.orderFilter = new JComboBox<>(new String[] { "Semua", "DIPROSES", "DITERIMA", "DITOLAK" });
        this.orderModel = createTableModel(new String[] { "No.", "Customer", "Tanggal", "Total", "Status" });
        this.orderTable = new JTable(this.orderModel);

        this.voucherModel = createTableModel(new String[] {
                "Kode Voucher", "Diskon", "Batas Waktu", "Sisa Waktu", "Status"
        });
        this.voucherTable = new JTable(this.voucherModel);

        this.cashSummaryLabel = new JLabel("Saldo Kas: Rp 0");
        this.cashModel = createTableModel(new String[] { "ID", "Tanggal", "Tipe", "Nominal", "Catatan" });
        this.cashTable = new JTable(this.cashModel);

        setTitle("SisTokomputer - Admin");
        setIconImage(new ImageIcon("src/logo.png").getImage());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1020, 620);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(5, 5));

        add(buildHeader(), BorderLayout.NORTH);
        this.tabs.addTab("Produk & Restock", buildProductTab());
        this.tabs.addTab("Pesanan (0)", buildOrderTab());
        this.tabs.addTab("Voucher", buildVoucherTab());
        this.tabs.addTab("Kas Toko", buildCashTab());
        add(this.tabs, BorderLayout.CENTER);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                stopThreads();
            }
        });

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
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        JButton searchBtn = new JButton("Cari");
        this.searchField.addActionListener(e -> applyProductFilter());
        searchBtn.addActionListener(e -> applyProductFilter());
        this.catFilter.addActionListener(e -> applyProductFilter());
        this.condFilter.addActionListener(e -> applyProductFilter());

        top.add(new JLabel("Cari:"));
        top.add(this.searchField);
        top.add(searchBtn);
        top.add(new JLabel("Kategori/Part:"));
        top.add(this.catFilter);
        top.add(new JLabel("Kondisi:"));
        top.add(this.condFilter);

        JButton addBtn = new JButton("Tambah");
        addBtn.addActionListener(e -> openProductForm(null));
        JButton editBtn = new JButton("Edit");
        editBtn.addActionListener(e -> editSelectedProduct());
        JButton delBtn = new JButton("Hapus");
        delBtn.addActionListener(e -> deleteSelectedProduct());
        JButton restockBtn = new JButton("Restock Supplier");
        restockBtn.addActionListener(e -> restockSelectedProduct());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        bottom.add(addBtn);
        bottom.add(editBtn);
        bottom.add(delBtn);
        bottom.add(restockBtn);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(this.prodTable), BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildOrderTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        this.orderFilter.addActionListener(e -> applyOrderFilter());

        JButton detailBtn = new JButton("Lihat Struk");
        detailBtn.addActionListener(e -> showOrderDetail());
        JButton accBtn = new JButton("Terima Pesanan");
        accBtn.addActionListener(e -> acceptSelectedOrder());
        JButton rejBtn = new JButton("Tolak Pesanan");
        rejBtn.addActionListener(e -> rejectSelectedOrder());

        bar.add(new JLabel("Status:"));
        bar.add(this.orderFilter);
        bar.add(detailBtn);
        bar.add(accBtn);
        bar.add(rejBtn);

        panel.add(bar, BorderLayout.NORTH);
        panel.add(new JScrollPane(this.orderTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildVoucherTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        JButton addBtn = new JButton("Buat Voucher");
        addBtn.addActionListener(e -> openCreateVoucherForm());
        JButton offBtn = new JButton("Nonaktifkan");
        offBtn.addActionListener(e -> deactivateSelectedVoucher());
        top.add(addBtn);
        top.add(offBtn);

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

    // ==================== PRODUK & RESTOCK ====================

    private void applyProductFilter() {
        int prevId = -1;
        int currentRow = this.prodTable.getSelectedRow();
        if (currentRow >= 0 && currentRow < this.filteredProducts.size()) {
            prevId = this.filteredProducts.get(currentRow).getId();
        }

        String query = this.searchField.getText();
        String cat = (String) this.catFilter.getSelectedItem();
        String cond = (String) this.condFilter.getSelectedItem();

        this.filteredProducts = new ArrayList<>();
        this.prodModel.setRowCount(0);
        int selectedRow = -1;
        for (Product product : this.allProducts) {
            if (product.matchesFilter(query, cat, cond)) {
                this.filteredProducts.add(product);
                this.prodModel.addRow(new Object[] {
                        product.getId(), product.getName(), product.getDisplayCategory(), product.getCondition(),
                        CurrencyFormatter.formatRupiah(product.getCostPrice()),
                        CurrencyFormatter.formatRupiah(product.getSellingPrice()),
                        product.getStock()
                });
                if (product.getId() == prevId) {
                    selectedRow = this.filteredProducts.size() - 1;
                }
            }
        }
        if (selectedRow >= 0) {
            this.prodTable.setRowSelectionInterval(selectedRow, selectedRow);
        }
    }

    private void editSelectedProduct() {
        int row = this.prodTable.getSelectedRow();
        if (row < 0 || row >= this.filteredProducts.size()) {
            JOptionPane.showMessageDialog(this, "Pilih produk yang ingin diedit.");
            return;
        }
        openProductForm(this.filteredProducts.get(row));
    }

    private void deleteSelectedProduct() {
        int row = this.prodTable.getSelectedRow();
        if (row < 0 || row >= this.filteredProducts.size()) {
            JOptionPane.showMessageDialog(this, "Pilih produk yang ingin dihapus.");
            return;
        }
        Product product = this.filteredProducts.get(row);
        int confirm = JOptionPane.showConfirmDialog(this, "Hapus \"" + product.getName() + "\"?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (this.productDAO.delete(product.getId())) {
                loadAllSync();
            } else {
                JOptionPane.showMessageDialog(this, this.productDAO.getErrorMessage());
            }
        }
    }

    private void restockSelectedProduct() {
        int row = this.prodTable.getSelectedRow();
        if (row < 0 || row >= this.filteredProducts.size()) {
            JOptionPane.showMessageDialog(this, "Pilih produk BARU untuk di-restock.");
            return;
        }
        Product product = this.filteredProducts.get(row);
        if (product.isUsed()) {
            JOptionPane.showMessageDialog(this, "Restock supplier hanya untuk produk BARU.");
            return;
        }
        String input = JOptionPane.showInputDialog(this,
                "Produk: " + product.getName() + "\nHarga modal: "
                        + CurrencyFormatter.formatRupiah(product.getCostPrice())
                        + "\nJumlah unit restock:");
        if (input == null || input.trim().isEmpty()) {
            return;
        }
        try {
            int qty = Integer.parseInt(input.trim());
            if (this.service.restockFromSupplier(product.getId(), qty)) {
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
        form.add(new JLabel("Jenis Produk:"));
        form.add(typeCb);
        form.add(new JLabel("Nama Produk:"));
        form.add(nameField);
        form.add(new JLabel("Deskripsi:"));
        form.add(descField);
        form.add(new JLabel("Kondisi:"));
        form.add(condCb);
        form.add(new JLabel("Harga Modal:"));
        form.add(costField);
        form.add(new JLabel("Harga Jual:"));
        form.add(sellField);
        form.add(new JLabel("Stok:"));
        form.add(stockField);
        form.add(new JLabel("Watt (khusus PC Part):"));
        form.add(tdpField);

        String title = "Tambah Produk";
        if (isEdit) {
            title = "Edit Produk";
        }
        int res = JOptionPane.showConfirmDialog(this, form, title, JOptionPane.OK_CANCEL_OPTION);
        if (res != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nama produk wajib diisi.");
                return;
            }
            int productId = 0;
            if (isEdit) {
                productId = existing.getId();
            }
            Product product = buildProduct(productId, (String) typeCb.getSelectedItem(), name,
                    descField.getText().trim(), (String) condCb.getSelectedItem(),
                    Double.parseDouble(sellField.getText().trim()), Double.parseDouble(costField.getText().trim()),
                    Integer.parseInt(stockField.getText().trim()), Integer.parseInt(tdpField.getText().trim()));
            boolean saved;
            if (isEdit) {
                saved = this.productDAO.update(product);
            } else {
                saved = this.productDAO.insert(product);
            }
            if (saved) {
                loadAllSync();
            } else {
                JOptionPane.showMessageDialog(this, this.productDAO.getErrorMessage());
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Pastikan angka harga, stok, dan watt valid.");
        }
    }

    private Product buildProduct(int id, String type, String name, String desc, String cond, double sell, double cost,
            int stock, int tdp) {
        if ("Laptop".equals(type)) {
            return new Laptop(id, name, desc, cond, sell, cost, stock);
        } else if ("PC Pre-built".equals(type)) {
            return new PrebuiltPC(id, name, desc, cond, sell, cost, stock);
        } else if ("Peripheral".equals(type)) {
            return new Peripheral(id, name, desc, cond, sell, cost, stock);
        } else if ("CPU".equals(type)) {
            return new CPU(id, name, desc, cond, sell, cost, stock, tdp);
        } else if ("Motherboard".equals(type)) {
            return new Motherboard(id, name, desc, cond, sell, cost, stock, tdp);
        } else if ("CPU Cooler".equals(type)) {
            return new CPUCooler(id, name, desc, cond, sell, cost, stock, tdp);
        } else if ("RAM".equals(type)) {
            return new RAM(id, name, desc, cond, sell, cost, stock, tdp);
        } else if ("GPU".equals(type)) {
            return new GPU(id, name, desc, cond, sell, cost, stock, tdp);
        } else if ("Storage".equals(type)) {
            return new Storage(id, name, desc, cond, sell, cost, stock, tdp);
        } else if ("PSU".equals(type)) {
            return new PSU(id, name, desc, cond, sell, cost, stock, tdp);
        }
        return new Casing(id, name, desc, cond, sell, cost, stock, tdp);
    }

    // ==================== PESANAN, VOUCHER, & KAS ====================

    private void applyOrderFilter() {
        int prevId = -1;
        int currentRow = this.orderTable.getSelectedRow();
        if (currentRow >= 0 && currentRow < this.filteredOrders.size()) {
            prevId = this.filteredOrders.get(currentRow).getId();
        }

        String filter = (String) this.orderFilter.getSelectedItem();
        this.filteredOrders = new ArrayList<>();
        this.orderModel.setRowCount(0);
        int pendingCount = 0;
        int selectedRow = -1;

        for (CustomerOrder order : this.allOrders) {
            if (CustomerOrder.STATUS_DIPROSES.equals(order.getStatus())) {
                pendingCount = pendingCount + 1;
            }
            if ("Semua".equals(filter) || order.getStatus().equalsIgnoreCase(filter)) {
                this.filteredOrders.add(order);
                String dateText = "-";
                if (order.getCreatedAt() != null) {
                    dateText = order.getCreatedAt().format(DATE_FMT);
                }
                this.orderModel.addRow(new Object[] {
                        "#" + order.getId(), findCustomerName(order.getCustomerId()),
                        dateText, CurrencyFormatter.formatRupiah(order.getTotalAmount()), order.getStatus()
                });
                if (order.getId() == prevId) {
                    selectedRow = this.filteredOrders.size() - 1;
                }
            }
        }
        this.tabs.setTitleAt(1, "Pesanan (" + pendingCount + ")");
        if (selectedRow >= 0) {
            this.orderTable.setRowSelectionInterval(selectedRow, selectedRow);
        }
    }

    private void showOrderDetail() {
        int row = this.orderTable.getSelectedRow();
        if (row < 0 || row >= this.filteredOrders.size()) {
            JOptionPane.showMessageDialog(this, "Pilih pesanan terlebih dahulu.");
            return;
        }
        CustomerOrder order = this.filteredOrders.get(row);
        String text = "Customer: " + findCustomerName(order.getCustomerId()) + "\n\n" + order.generateSimpleReceipt();
        JTextArea area = new JTextArea(text, 16, 40);
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Detail Pesanan #" + order.getId(),
                JOptionPane.PLAIN_MESSAGE);
    }

    private void acceptSelectedOrder() {
        int row = this.orderTable.getSelectedRow();
        if (row < 0 || row >= this.filteredOrders.size()) {
            JOptionPane.showMessageDialog(this, "Pilih pesanan terlebih dahulu.");
            return;
        }
        CustomerOrder order = this.filteredOrders.get(row);
        String result = this.service.acceptOrder(order.getId());
        if (StoreService.OK.equals(result)) {
            loadAllSync();
            JOptionPane.showMessageDialog(this, "Pesanan #" + order.getId() + " DITERIMA.");
        } else {
            JOptionPane.showMessageDialog(this, result);
        }
    }

    private void rejectSelectedOrder() {
        int row = this.orderTable.getSelectedRow();
        if (row < 0 || row >= this.filteredOrders.size()) {
            JOptionPane.showMessageDialog(this, "Pilih pesanan terlebih dahulu.");
            return;
        }
        CustomerOrder order = this.filteredOrders.get(row);
        String reason = JOptionPane.showInputDialog(this,
                "Alasan penolakan pesanan #" + order.getId() + " (opsional):");
        if (reason == null) {
            return;
        }
        if (this.service.rejectOrder(order.getId(), reason)) {
            loadAllSync();
            JOptionPane.showMessageDialog(this, "Pesanan #" + order.getId() + " DITOLAK dan saldo dikembalikan.");
        } else {
            JOptionPane.showMessageDialog(this, this.service.getErrorMessage());
        }
    }

    private void refreshVoucherTable() {
        int prevId = -1;
        int currentRow = this.voucherTable.getSelectedRow();
        if (currentRow >= 0 && currentRow < this.allVouchers.size()) {
            prevId = this.allVouchers.get(currentRow).getId();
        }

        this.voucherModel.setRowCount(0);
        int selectedRow = -1;
        for (int i = 0; i < this.allVouchers.size(); i++) {
            Voucher voucher = this.allVouchers.get(i);
            boolean expired = !voucher.isActive() || voucher.isExpired();
            String expText = "Tanpa batas";
            if (voucher.getExpiresAt() != null) {
                expText = voucher.getExpiresAt().format(FULL_FMT);
            }
            String remText;
            if (expired) {
                remText = "0 dtk";
            } else if (voucher.getExpiresAt() == null) {
                remText = "-";
            } else {
                remText = voucher.getRemainingSeconds() + " dtk";
            }
            String statusText = "AKTIF";
            if (expired) {
                statusText = "HABIS";
            }
            this.voucherModel.addRow(new Object[] {
                    voucher.getCode(), String.format("%.0f%%", voucher.getDiscountPercent()),
                    expText, remText, statusText
            });
            if (voucher.getId() == prevId) {
                selectedRow = i;
            }
        }
        if (selectedRow >= 0) {
            this.voucherTable.setRowSelectionInterval(selectedRow, selectedRow);
        }
    }

    private void openCreateVoucherForm() {
        JTextField codeField = new JTextField();
        JTextField pctField = new JTextField("15");
        JTextField durField = new JTextField("60");

        JPanel form = new JPanel(new GridLayout(3, 2, 6, 6));
        form.add(new JLabel("Kode Voucher:"));
        form.add(codeField);
        form.add(new JLabel("Diskon (%):"));
        form.add(pctField);
        form.add(new JLabel("Durasi (detik, 0=tanpa batas):"));
        form.add(durField);

        int res = JOptionPane.showConfirmDialog(this, form, "Buat Voucher", JOptionPane.OK_CANCEL_OPTION);
        if (res != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            String code = codeField.getText().trim().toUpperCase();
            double pct = Double.parseDouble(pctField.getText().trim());
            int dur = Integer.parseInt(durField.getText().trim());
            if (code.isEmpty() || pct <= 0 || pct > 100) {
                JOptionPane.showMessageDialog(this, "Kode wajib diisi dan diskon harus 1 - 100%.");
                return;
            }
            if (this.voucherDAO.insert(Voucher.createWithDuration(code, pct, dur))) {
                loadAllSync();
            } else {
                JOptionPane.showMessageDialog(this, this.voucherDAO.getErrorMessage());
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Masukkan angka yang valid.");
        }
    }

    private void deactivateSelectedVoucher() {
        int row = this.voucherTable.getSelectedRow();
        if (row >= 0 && row < this.allVouchers.size()) {
            if (this.voucherDAO.delete(this.allVouchers.get(row).getId())) {
                loadAllSync();
            }
        }
    }

    private void refreshCash(double balance, double income, double expense, double profit) {
        this.headerCashLabel.setText("Kas Toko: " + CurrencyFormatter.formatRupiah(balance));
        this.cashSummaryLabel.setText("Saldo Kas: " + CurrencyFormatter.formatRupiah(balance)
                + " | Pemasukan: " + CurrencyFormatter.formatRupiah(income)
                + " | Pengeluaran: " + CurrencyFormatter.formatRupiah(expense)
                + " | Laba Bersih: " + CurrencyFormatter.formatRupiah(profit));

        this.cashModel.setRowCount(0);
        for (CashTransaction tx : this.allCashTx) {
            String dateText = "-";
            if (tx.getCreatedAt() != null) {
                dateText = tx.getCreatedAt().format(DATE_FMT);
            }
            this.cashModel.addRow(new Object[] {
                    "#" + tx.getId(), dateText, tx.getType(),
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
            for (Voucher voucher : this.allVouchers) {
                if (voucher.isActive() && voucher.isExpired()) {
                    voucher.setActive(false);
                }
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
            double balance = this.service.getStoreCashBalance();
            double income = this.service.getTotalIncome();
            double expense = this.service.getTotalExpense();
            double profit = this.service.getNetProfit();
            SwingUtilities.invokeLater(() -> applyAll(products, orders, users, vouchers, cashTx,
                    balance, income, expense, profit));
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

    private void doLogout() {
        stopThreads();
        dispose();
        new LoginFrame().setVisible(true);
    }

    private void stopThreads() {
        if (this.voucherTimerThread != null) {
            this.voucherTimerThread.stopTimer();
        }
        if (this.autoSyncThread != null) {
            this.autoSyncThread.stopSync();
        }
    }

    private String findCustomerName(int id) {
        for (User user : this.allUsers) {
            if (user.getId() == id) {
                return user.getFullName() + " (" + user.getUsername() + ")";
            }
        }
        return "Customer #" + id;
    }

    private DefaultTableModel createTableModel(String[] cols) {
        return new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
    }
}
