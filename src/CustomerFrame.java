import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

// Dashboard Customer: 3 Tab (Katalog & Keranjang, Rakit PC, Riwayat)
public class CustomerFrame extends BaseFrame {
    private static final String[] PART_SLOTS = {
            "CPU", "Motherboard", "CPU Cooler", "RAM", "GPU", "Storage", "PSU", "Casing"
    };

    private Customer customer;
    private JLabel balanceLabel = new JLabel();
    private ArrayList<Product> allProducts = new ArrayList<>();
    private ArrayList<Product> filteredProducts = new ArrayList<>();
    private ArrayList<CustomerOrder> orders = new ArrayList<>();

    // Tab 1: Katalog & Keranjang
    private JTextField searchField = new JTextField(14);
    private JComboBox<String> catCombo = new JComboBox<>(CATEGORY_FILTERS);
    private JComboBox<String> condCombo = new JComboBox<>(new String[] { "Semua", "BARU", "BEKAS" });
    private DefaultTableModel catalogModel;
    private JTable catalogTable;

    private ArrayList<Product> cartProducts = new ArrayList<>();
    private ArrayList<Integer> cartQty = new ArrayList<>();
    private DefaultTableModel cartModel;
    private JTable cartTable;
    private JTextField cartVoucherField = new JTextField(10);
    private Voucher cartVoucher = null;
    private JLabel cartSummaryLabel = new JLabel("Total: Rp 0");

    // Tab 2: Rakit PC
    private ArrayList<JComboBox<PartChoice>> slotCombos = new ArrayList<>();
    private boolean updatingSlots = false;
    private JCheckBox jasaRakitCheck = new JCheckBox("Jasa Rakit (+Rp 150.000)");
    private JTextField rakitVoucherField = new JTextField(10);
    private Voucher rakitVoucher = null;
    private JLabel rakitSummaryLabel = new JLabel("Total Watt: 0W | Total: Rp 0");

    // Tab 3: Riwayat
    private DefaultTableModel historyModel;
    private JTable historyTable;

    public CustomerFrame(Customer customer) {
        super("SisTokomputer - Customer");
        this.customer = customer;

        this.catalogModel = createTableModel(new String[] { "Nama Produk", "Kategori", "Kondisi", "Harga", "Stok" });
        this.catalogTable = new JTable(this.catalogModel);
        setColumnWidths(this.catalogTable, 220, 150, 65, 105, 45);

        this.cartModel = createTableModel(new String[] { "Item", "Qty", "Subtotal" });
        this.cartTable = new JTable(this.cartModel);
        this.historyModel = createTableModel(new String[] { "No. Pesanan", "Tanggal", "Total Bayar", "Status" });
        this.historyTable = new JTable(this.historyModel);

        add(buildHeader(), BorderLayout.NORTH);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Katalog & Keranjang", buildCatalogTab());
        tabs.addTab("Rakit PC", buildRakitTab());
        tabs.addTab("Riwayat & Struk", buildHistoryTab());
        add(tabs, BorderLayout.CENTER);

        loadAllSync();
        startAutoSync();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        this.balanceLabel.setText("Saldo: " + CurrencyFormatter.formatRupiah(this.customer.getBalance()));
        JButton topUpBtn = new JButton("Top-Up");
        topUpBtn.addActionListener(e -> openTopUpDialog());
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> doLogout());
        header.add(new JLabel("Customer: " + this.customer.getFullName() + " |"));
        header.add(this.balanceLabel);
        header.add(topUpBtn);
        header.add(logoutBtn);
        return header;
    }

    private JPanel buildCatalogTab() {
        JPanel left = new JPanel(new BorderLayout(5, 5));
        JButton addCartBtn = new JButton("Tambah ke Keranjang");
        addCartBtn.addActionListener(e -> addSelectedToCart());
        JPanel leftBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        leftBottom.add(addCartBtn);
        left.add(buildFilterBar(this.searchField, this.catCombo, this.condCombo, this::applyCatalogFilter),
                BorderLayout.NORTH);
        left.add(new JScrollPane(this.catalogTable), BorderLayout.CENTER);
        left.add(leftBottom, BorderLayout.SOUTH);

        JPanel right = new JPanel(new BorderLayout(5, 5));
        right.add(new JLabel("Keranjang Belanja", SwingConstants.CENTER), BorderLayout.NORTH);
        right.add(new JScrollPane(this.cartTable), BorderLayout.CENTER);

        JPanel cartActionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 2));
        JButton decBtn = new JButton("-1 Qty");
        decBtn.addActionListener(e -> adjustCartQty(-1));
        JButton remBtn = new JButton("Hapus");
        remBtn.addActionListener(e -> adjustCartQty(0));
        cartActionPanel.add(decBtn);
        cartActionPanel.add(remBtn);

        JPanel voucherPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        addVoucherControls(voucherPanel, this.cartVoucherField, () -> {
            this.cartVoucher = validateVoucherInput(this.cartVoucherField);
            refreshCart();
        });

        JPanel checkoutPanel = new JPanel(new BorderLayout(6, 0));
        JButton checkoutBtn = new JButton("Checkout");
        checkoutBtn.addActionListener(e -> doCartCheckout());
        checkoutPanel.add(this.cartSummaryLabel, BorderLayout.CENTER);
        checkoutPanel.add(checkoutBtn, BorderLayout.EAST);

        JPanel cartBottom = new JPanel(new GridLayout(3, 1, 4, 4));
        cartBottom.add(cartActionPanel);
        cartBottom.add(voucherPanel);
        cartBottom.add(checkoutPanel);
        right.add(cartBottom, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        split.setResizeWeight(0.62);
        JPanel tab = new JPanel(new BorderLayout());
        tab.add(split, BorderLayout.CENTER);
        return tab;
    }

    private JPanel buildRakitTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JPanel slotsPanel = new JPanel(new GridLayout(PART_SLOTS.length, 2, 10, 8));
        for (String slot : PART_SLOTS) {
            JComboBox<PartChoice> combo = new JComboBox<>();
            combo.addActionListener(e -> {
                if (!this.updatingSlots) updateRakitSummary();
            });
            addFormRow(slotsPanel, slot + ":", combo);
            this.slotCombos.add(combo);
        }
        panel.add(slotsPanel, BorderLayout.CENTER);

        JPanel optRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        this.jasaRakitCheck.addActionListener(e -> updateRakitSummary());
        optRow.add(this.jasaRakitCheck);
        addVoucherControls(optRow, this.rakitVoucherField, () -> {
            this.rakitVoucher = validateVoucherInput(this.rakitVoucherField);
            updateRakitSummary();
        });

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 2));
        JButton resetBtn = new JButton("Reset");
        resetBtn.addActionListener(e -> resetRakit());
        JButton checkoutBtn = new JButton("Checkout Rakitan");
        checkoutBtn.addActionListener(e -> doRakitCheckout());
        btnRow.add(resetBtn);
        btnRow.add(checkoutBtn);

        JPanel bottom = new JPanel(new GridLayout(3, 1, 5, 5));
        bottom.add(optRow);
        bottom.add(this.rakitSummaryLabel);
        bottom.add(btnRow);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private void addVoucherControls(JPanel panel, JTextField field, Runnable onApply) {
        JButton btn = new JButton("Pakai Voucher");
        btn.addActionListener(e -> onApply.run());
        panel.add(new JLabel("Voucher:"));
        panel.add(field);
        panel.add(btn);
    }

    private JPanel buildHistoryTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        JButton receiptBtn = new JButton("Lihat Struk");
        receiptBtn.addActionListener(e -> showSelectedReceipt());
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadAllSync());
        top.add(receiptBtn);
        top.add(refreshBtn);
        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(this.historyTable), BorderLayout.CENTER);
        return panel;
    }

    // ==================== KATALOG, KERANJANG, & CHECKOUT ====================

    private void applyCatalogFilter() {
        String query = this.searchField.getText();
        String cat = (String) this.catCombo.getSelectedItem();
        String cond = (String) this.condCombo.getSelectedItem();
        this.filteredProducts = new ArrayList<>();
        this.catalogModel.setRowCount(0);
        for (Product p : this.allProducts) {
            if (p.matchesFilter(query, cat, cond)) {
                this.filteredProducts.add(p);
                this.catalogModel.addRow(new Object[] {
                        p.getName(), p.getDisplayCategory(), p.getCondition(),
                        CurrencyFormatter.formatRupiah(p.getSellingPrice()), p.getStock()
                });
            }
        }
    }

    private void addSelectedToCart() {
        Product product = getSelected(this.catalogTable, this.filteredProducts, "Pilih produk terlebih dahulu.");
        if (product == null) return;
        if (product.getStock() <= 0) {
            JOptionPane.showMessageDialog(this, "Stok produk habis.");
            return;
        }
        for (int i = 0; i < this.cartProducts.size(); i++) {
            if (this.cartProducts.get(i).getId() == product.getId()) {
                if (this.cartQty.get(i) + 1 > product.getStock()) {
                    JOptionPane.showMessageDialog(this, "Melebihi stok tersedia (" + product.getStock() + ").");
                    return;
                }
                this.cartQty.set(i, this.cartQty.get(i) + 1);
                refreshCart();
                return;
            }
        }
        this.cartProducts.add(product);
        this.cartQty.add(1);
        refreshCart();
    }

    private void adjustCartQty(int delta) {
        int row = this.cartTable.getSelectedRow();
        if (row < 0 || row >= this.cartProducts.size()) return;
        int nextQty = delta == 0 ? 0 : this.cartQty.get(row) + delta;
        if (nextQty <= 0) {
            this.cartProducts.remove(row);
            this.cartQty.remove(row);
        } else {
            this.cartQty.set(row, nextQty);
        }
        refreshCart();
    }

    private void refreshCart() {
        this.cartModel.setRowCount(0);
        double subtotal = 0;
        for (int i = 0; i < this.cartProducts.size(); i++) {
            Product p = this.cartProducts.get(i);
            int qty = this.cartQty.get(i);
            double lineTotal = p.getSellingPrice() * qty;
            subtotal += lineTotal;
            this.cartModel.addRow(new Object[] { p.getName(), qty, CurrencyFormatter.formatRupiah(lineTotal) });
        }
        if (this.cartVoucher != null && !this.cartVoucher.isValid()) this.cartVoucher = null;
        double discount = this.cartVoucher != null ? this.cartVoucher.calculateDiscount(subtotal) : 0;
        this.cartSummaryLabel.setText("Total: " + CurrencyFormatter.formatRupiah(Math.max(0, subtotal - discount))
                + " (Diskon: " + CurrencyFormatter.formatRupiah(discount) + ")");
    }

    private Voucher validateVoucherInput(JTextField field) {
        String code = field.getText().trim();
        if (code.isEmpty()) return null;
        Voucher voucher = this.voucherDAO.findByCode(code);
        if (voucher == null) {
            JOptionPane.showMessageDialog(this, "Kode voucher tidak ditemukan.");
            return null;
        }
        if (voucher.getInvalidReason() != null) {
            JOptionPane.showMessageDialog(this, voucher.getInvalidReason());
            return null;
        }
        JOptionPane.showMessageDialog(this, "Voucher " + voucher.getCode() + " diterapkan!");
        return voucher;
    }

    private void processCheckout(CustomerOrder order, Voucher voucher, String successLabel, Runnable onSuccess) {
        if (this.service.checkoutOrder(this.customer, order, voucher)) {
            onSuccess.run();
            loadAllSync();
            JOptionPane.showMessageDialog(this,
                    successLabel + " berhasil! Pesanan #" + order.getId() + " diproses Admin.");
        } else {
            JOptionPane.showMessageDialog(this, this.service.getErrorMessage());
        }
    }

    private void doCartCheckout() {
        if (this.cartProducts.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Keranjang masih kosong.");
            return;
        }
        CustomerOrder order = new CustomerOrder(this.customer.getId(), false, "");
        for (int i = 0; i < this.cartProducts.size(); i++) {
            Product p = this.cartProducts.get(i);
            order.addItem(new OrderItem(p.getId(), p.getName(), this.cartQty.get(i), p.getSellingPrice()));
        }
        processCheckout(order, this.cartVoucher, "Checkout", () -> {
            this.cartProducts.clear();
            this.cartQty.clear();
            this.cartVoucher = null;
            this.cartVoucherField.setText("");
            refreshCart();
        });
    }

    // ==================== RAKIT PC ====================

    private void refreshRakitDropdowns() {
        this.updatingSlots = true;
        try {
            for (int i = 0; i < PART_SLOTS.length; i++) {
                JComboBox<PartChoice> combo = this.slotCombos.get(i);
                combo.removeAllItems();
                combo.addItem(new PartChoice(null));
                for (Product p : this.allProducts) {
                    if (p instanceof PCPart && p.getStock() > 0
                            && ((PCPart) p).getPartType().equalsIgnoreCase(PART_SLOTS[i])) {
                        combo.addItem(new PartChoice((PCPart) p));
                    }
                }
            }
        } finally {
            this.updatingSlots = false;
        }
        updateRakitSummary();
    }

    private void resetRakit() {
        this.updatingSlots = true;
        for (JComboBox<PartChoice> combo : this.slotCombos) {
            if (combo.getItemCount() > 0) combo.setSelectedIndex(0);
        }
        this.updatingSlots = false;
        this.rakitVoucher = null;
        this.rakitVoucherField.setText("");
        this.jasaRakitCheck.setSelected(false);
        updateRakitSummary();
    }

    private void updateRakitSummary() {
        CustomPCBuild build = new CustomPCBuild(this.jasaRakitCheck.isSelected(), CustomPCBuild.DEFAULT_ASSEMBLY_FEE);
        String psuInfo = "Belum dipilih";
        for (JComboBox<PartChoice> combo : this.slotCombos) {
            PartChoice choice = (PartChoice) combo.getSelectedItem();
            if (choice != null && choice.getPart() != null) {
                PCPart part = choice.getPart();
                build.addPart(part);
                if (part.isPSU()) psuInfo = part.getTdpWatt() + "W";
            }
        }
        if (this.rakitVoucher != null && !this.rakitVoucher.isValid()) this.rakitVoucher = null;
        double subtotal = build.calculateTotalPrice();
        double discount = this.rakitVoucher != null ? this.rakitVoucher.calculateDiscount(subtotal) : 0;
        this.rakitSummaryLabel.setText("Total Watt: " + build.getTotalTdp() + "W | PSU: " + psuInfo
                + " | Diskon: " + CurrencyFormatter.formatRupiah(discount)
                + " | Total: " + CurrencyFormatter.formatRupiah(Math.max(0, subtotal - discount)));
    }

    private void doRakitCheckout() {
        CustomerOrder order = new CustomerOrder(this.customer.getId(), this.jasaRakitCheck.isSelected(),
                "Rakitan PC Custom");
        for (JComboBox<PartChoice> combo : this.slotCombos) {
            PartChoice choice = (PartChoice) combo.getSelectedItem();
            if (choice != null && choice.getPart() != null) {
                PCPart part = choice.getPart();
                order.addItem(new OrderItem(part.getId(), part.getName(), 1, part.getSellingPrice()));
            }
        }
        if (order.getItems().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih minimal 1 komponen PC.");
            return;
        }
        processCheckout(order, this.rakitVoucher, "Checkout rakitan", this::resetRakit);
    }

    // ==================== RIWAYAT, TOP-UP, & SYNC ====================

    private void refreshHistory() {
        this.historyModel.setRowCount(0);
        for (CustomerOrder o : this.orders) {
            this.historyModel.addRow(new Object[] {
                    "#" + o.getId(), formatDate(o.getCreatedAt()),
                    CurrencyFormatter.formatRupiah(o.getTotalAmount()), o.getStatus()
            });
        }
    }

    private void showSelectedReceipt() {
        CustomerOrder order = getSelected(this.historyTable, this.orders, "Pilih pesanan terlebih dahulu.");
        if (order != null) showTextDialog("Struk Pesanan", order.generateSimpleReceipt());
    }

    private void openTopUpDialog() {
        String input = JOptionPane.showInputDialog(this, "Nominal Top-Up (Rp):");
        if (input == null || input.trim().isEmpty()) return;
        try {
            double amount = Double.parseDouble(input.replace(".", "").replace(",", "").trim());
            if (this.service.topUp(this.customer, amount)) {
                this.balanceLabel.setText("Saldo: " + CurrencyFormatter.formatRupiah(this.customer.getBalance()));
                JOptionPane.showMessageDialog(this, "Top-Up berhasil!");
            } else {
                JOptionPane.showMessageDialog(this, this.service.getErrorMessage());
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Masukkan angka yang valid.");
        }
    }

    private void loadAllSync() {
        applyData(this.productDAO.findAll(), this.orderDAO.findByCustomerId(this.customer.getId()),
                this.userDAO.findById(this.customer.getId()), true);
    }

    private void startAutoSync() {
        this.autoSyncThread = new AutoSyncThread(4000, () -> {
            List<Product> products = this.productDAO.findAll();
            List<CustomerOrder> orderList = this.orderDAO.findByCustomerId(this.customer.getId());
            User user = this.userDAO.findById(this.customer.getId());
            SwingUtilities.invokeLater(() -> applyData(products, orderList, user, false));
        });
        this.autoSyncThread.start();
    }

    private void applyData(List<Product> products, List<CustomerOrder> orderList, User user, boolean refreshRakit) {
        if (user instanceof Customer) {
            this.customer.setBalance(((Customer) user).getBalance());
            this.balanceLabel.setText("Saldo: " + CurrencyFormatter.formatRupiah(this.customer.getBalance()));
        }
        this.allProducts = new ArrayList<>(products);
        this.orders = new ArrayList<>(orderList);
        applyCatalogFilter();
        refreshHistory();
        if (refreshRakit) refreshRakitDropdowns();
    }

    private static class PartChoice {
        private PCPart part;

        public PartChoice(PCPart part) { this.part = part; }

        public PCPart getPart() { return this.part; }

        @Override
        public String toString() {
            if (this.part == null) return "-- Tidak dipilih --";
            return this.part.getName() + " [" + this.part.getCondition() + "] - "
                    + CurrencyFormatter.formatRupiah(this.part.getSellingPrice())
                    + " (" + this.part.getTdpWatt() + "W, Stok: " + this.part.getStock() + ")";
        }
    }
}
