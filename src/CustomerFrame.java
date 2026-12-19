import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

// Dashboard Customer: 3 Tab (Katalog & Keranjang, Rakit PC, Riwayat)
public class CustomerFrame extends JFrame {
    private static final String[] PART_SLOTS = {
            "CPU", "Motherboard", "CPU Cooler", "RAM", "GPU", "Storage", "PSU", "Casing"
    };
    private static final String[] CATEGORY_FILTERS = {
            "Semua", "Laptop", "PC Pre-built", "Peripheral", "PC Part (Semua)",
            "CPU", "Motherboard", "CPU Cooler", "RAM", "GPU", "Storage", "PSU", "Casing"
    };
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private Customer customer;
    private StoreService service;
    private ProductDAO productDAO;
    private OrderDAO orderDAO;
    private UserDAO userDAO;
    private VoucherDAO voucherDAO;
    private AutoSyncThread autoSyncThread;

    private JLabel balanceLabel;
    private ArrayList<Product> allProducts;
    private ArrayList<Product> filteredProducts;
    private ArrayList<CustomerOrder> orders;

    // Tab 1: Katalog & Keranjang
    private JTextField searchField;
    private JComboBox<String> catCombo;
    private JComboBox<String> condCombo;
    private DefaultTableModel catalogModel;
    private JTable catalogTable;

    private ArrayList<Product> cartProducts;
    private ArrayList<Integer> cartQty;
    private DefaultTableModel cartModel;
    private JTable cartTable;
    private JTextField cartVoucherField;
    private Voucher cartVoucher;
    private JLabel cartSummaryLabel;

    // Tab 2: Rakit PC
    private ArrayList<JComboBox<PartChoice>> slotCombos;
    private boolean updatingSlots;
    private JCheckBox jasaRakitCheck;
    private JTextField rakitVoucherField;
    private Voucher rakitVoucher;
    private JLabel rakitSummaryLabel;

    // Tab 3: Riwayat
    private DefaultTableModel historyModel;
    private JTable historyTable;

    public CustomerFrame(Customer customer) {
        this.customer = customer;
        this.service = new StoreService();
        this.productDAO = new ProductDAO();
        this.orderDAO = new OrderDAO();
        this.userDAO = new UserDAO();
        this.voucherDAO = new VoucherDAO();
        this.autoSyncThread = null;

        this.balanceLabel = new JLabel();
        this.allProducts = new ArrayList<>();
        this.filteredProducts = new ArrayList<>();
        this.orders = new ArrayList<>();

        this.searchField = new JTextField(14);
        this.catCombo = new JComboBox<>(CATEGORY_FILTERS);
        this.condCombo = new JComboBox<>(new String[] { "Semua", "BARU", "BEKAS" });
        this.catalogModel = createTableModel(new String[] { "Nama Produk", "Kategori", "Kondisi", "Harga", "Stok" });
        this.catalogTable = new JTable(this.catalogModel);
        this.catalogTable.getColumnModel().getColumn(0).setPreferredWidth(220);
        this.catalogTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        this.catalogTable.getColumnModel().getColumn(2).setPreferredWidth(65);
        this.catalogTable.getColumnModel().getColumn(3).setPreferredWidth(105);
        this.catalogTable.getColumnModel().getColumn(4).setPreferredWidth(45);

        this.cartProducts = new ArrayList<>();
        this.cartQty = new ArrayList<>();
        this.cartModel = createTableModel(new String[] { "Item", "Qty", "Subtotal" });
        this.cartTable = new JTable(this.cartModel);
        this.cartVoucherField = new JTextField(10);
        this.cartVoucher = null;
        this.cartSummaryLabel = new JLabel("Total: Rp 0");

        this.slotCombos = new ArrayList<>();
        this.updatingSlots = false;
        this.jasaRakitCheck = new JCheckBox("Jasa Rakit (+Rp 150.000)");
        this.rakitVoucherField = new JTextField(10);
        this.rakitVoucher = null;
        this.rakitSummaryLabel = new JLabel("Total Watt: 0W | Total: Rp 0");

        this.historyModel = createTableModel(new String[] { "No. Pesanan", "Tanggal", "Total Bayar", "Status" });
        this.historyTable = new JTable(this.historyModel);

        setTitle("SisTokomputer - Customer");
        setIconImage(new ImageIcon("src/logo.png").getImage());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1020, 620);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(5, 5));

        add(buildHeader(), BorderLayout.NORTH);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Katalog & Keranjang", buildCatalogTab());
        tabs.addTab("Rakit PC", buildRakitTab());
        tabs.addTab("Riwayat & Struk", buildHistoryTab());
        add(tabs, BorderLayout.CENTER);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                stopThreads();
            }
        });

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
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        JButton searchBtn = new JButton("Cari");
        this.searchField.addActionListener(e -> applyCatalogFilter());
        searchBtn.addActionListener(e -> applyCatalogFilter());
        this.catCombo.addActionListener(e -> applyCatalogFilter());
        this.condCombo.addActionListener(e -> applyCatalogFilter());

        filterPanel.add(new JLabel("Cari:"));
        filterPanel.add(this.searchField);
        filterPanel.add(searchBtn);
        filterPanel.add(new JLabel("Kategori/Part:"));
        filterPanel.add(this.catCombo);
        filterPanel.add(new JLabel("Kondisi:"));
        filterPanel.add(this.condCombo);

        JButton addCartBtn = new JButton("Tambah ke Keranjang");
        addCartBtn.addActionListener(e -> addSelectedToCart());
        JPanel leftBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        leftBottom.add(addCartBtn);

        left.add(filterPanel, BorderLayout.NORTH);
        left.add(new JScrollPane(this.catalogTable), BorderLayout.CENTER);
        left.add(leftBottom, BorderLayout.SOUTH);

        JPanel right = new JPanel(new BorderLayout(5, 5));
        right.add(new JLabel("Keranjang Belanja", SwingConstants.CENTER), BorderLayout.NORTH);
        right.add(new JScrollPane(this.cartTable), BorderLayout.CENTER);

        JPanel cartBottom = new JPanel(new GridLayout(3, 1, 4, 4));
        JPanel cartActionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 2));
        JButton decBtn = new JButton("-1 Qty");
        decBtn.addActionListener(e -> adjustCartQty(-1));
        JButton remBtn = new JButton("Hapus");
        remBtn.addActionListener(e -> adjustCartQty(0));
        cartActionPanel.add(decBtn);
        cartActionPanel.add(remBtn);

        JPanel voucherPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        JButton applyVoucherBtn = new JButton("Pakai Voucher");
        applyVoucherBtn.addActionListener(e -> {
            this.cartVoucher = validateVoucherInput(this.cartVoucherField);
            refreshCart();
        });
        voucherPanel.add(new JLabel("Voucher:"));
        voucherPanel.add(this.cartVoucherField);
        voucherPanel.add(applyVoucherBtn);

        JPanel checkoutPanel = new JPanel(new BorderLayout(6, 0));
        JButton checkoutBtn = new JButton("Checkout");
        checkoutBtn.addActionListener(e -> doCartCheckout());
        checkoutPanel.add(this.cartSummaryLabel, BorderLayout.CENTER);
        checkoutPanel.add(checkoutBtn, BorderLayout.EAST);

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
        for (int i = 0; i < PART_SLOTS.length; i++) {
            JComboBox<PartChoice> combo = new JComboBox<>();
            combo.addActionListener(e -> {
                if (!this.updatingSlots) {
                    updateRakitSummary();
                }
            });
            slotsPanel.add(new JLabel(PART_SLOTS[i] + ":"));
            slotsPanel.add(combo);
            this.slotCombos.add(combo);
        }
        panel.add(slotsPanel, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new GridLayout(3, 1, 5, 5));
        JPanel optRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        this.jasaRakitCheck.addActionListener(e -> updateRakitSummary());
        JButton applyRakitVoucher = new JButton("Pakai Voucher");
        applyRakitVoucher.addActionListener(e -> {
            this.rakitVoucher = validateVoucherInput(this.rakitVoucherField);
            updateRakitSummary();
        });
        optRow.add(this.jasaRakitCheck);
        optRow.add(new JLabel("Voucher:"));
        optRow.add(this.rakitVoucherField);
        optRow.add(applyRakitVoucher);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 2));
        JButton resetBtn = new JButton("Reset");
        resetBtn.addActionListener(e -> resetRakit());
        JButton checkoutBtn = new JButton("Checkout Rakitan");
        checkoutBtn.addActionListener(e -> doRakitCheckout());
        btnRow.add(resetBtn);
        btnRow.add(checkoutBtn);

        bottom.add(optRow);
        bottom.add(this.rakitSummaryLabel);
        bottom.add(btnRow);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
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

    // ==================== KATALOG, KERANJANG, & VOUCHER ====================

    private void applyCatalogFilter() {
        String query = this.searchField.getText();
        String cat = (String) this.catCombo.getSelectedItem();
        String cond = (String) this.condCombo.getSelectedItem();

        this.filteredProducts = new ArrayList<>();
        this.catalogModel.setRowCount(0);
        for (Product product : this.allProducts) {
            if (product.matchesFilter(query, cat, cond)) {
                this.filteredProducts.add(product);
                this.catalogModel.addRow(new Object[] {
                        product.getName(), product.getDisplayCategory(), product.getCondition(),
                        CurrencyFormatter.formatRupiah(product.getSellingPrice()), product.getStock()
                });
            }
        }
    }

    private void addSelectedToCart() {
        int row = this.catalogTable.getSelectedRow();
        if (row < 0 || row >= this.filteredProducts.size()) {
            JOptionPane.showMessageDialog(this, "Pilih produk terlebih dahulu.");
            return;
        }
        Product product = this.filteredProducts.get(row);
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
        if (row < 0 || row >= this.cartProducts.size()) {
            return;
        }
        int nextQty = 0;
        if (delta != 0) {
            nextQty = this.cartQty.get(row) + delta;
        }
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
            Product product = this.cartProducts.get(i);
            int qty = this.cartQty.get(i);
            double lineTotal = product.getSellingPrice() * qty;
            subtotal = subtotal + lineTotal;
            this.cartModel.addRow(
                    new Object[] { product.getName(), qty, CurrencyFormatter.formatRupiah(lineTotal) });
        }
        if (this.cartVoucher != null && !this.cartVoucher.isValid()) {
            this.cartVoucher = null;
        }
        double discount = 0;
        if (this.cartVoucher != null) {
            discount = this.cartVoucher.calculateDiscount(subtotal);
        }
        double total = Math.max(0, subtotal - discount);
        this.cartSummaryLabel.setText("Total: " + CurrencyFormatter.formatRupiah(total)
                + " (Diskon: " + CurrencyFormatter.formatRupiah(discount) + ")");
    }

    private Voucher validateVoucherInput(JTextField field) {
        String code = field.getText().trim();
        if (code.isEmpty()) {
            return null;
        }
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
        if (this.service.checkoutOrder(this.customer, order, this.cartVoucher)) {
            this.cartProducts.clear();
            this.cartQty.clear();
            this.cartVoucher = null;
            this.cartVoucherField.setText("");
            refreshCart();
            loadAllSync();
            JOptionPane.showMessageDialog(this, "Checkout berhasil! Pesanan #" + order.getId() + " diproses Admin.");
        } else {
            JOptionPane.showMessageDialog(this, this.service.getErrorMessage());
        }
    }

    // ==================== RAKIT PC ====================

    private void refreshRakitDropdowns() {
        this.updatingSlots = true;
        try {
            for (int i = 0; i < PART_SLOTS.length; i++) {
                JComboBox<PartChoice> combo = this.slotCombos.get(i);
                combo.removeAllItems();
                combo.addItem(new PartChoice(null));
                for (Product product : this.allProducts) {
                    if (product instanceof PCPart && product.getStock() > 0) {
                        PCPart part = (PCPart) product;
                        if (part.getPartType().equalsIgnoreCase(PART_SLOTS[i])) {
                            combo.addItem(new PartChoice(part));
                        }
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
            if (combo.getItemCount() > 0) {
                combo.setSelectedIndex(0);
            }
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
                if (part instanceof PSU) {
                    psuInfo = ((PSU) part).getWattage() + "W";
                }
            }
        }
        if (this.rakitVoucher != null && !this.rakitVoucher.isValid()) {
            this.rakitVoucher = null;
        }
        double subtotal = build.calculateTotalPrice();
        double discount = 0;
        if (this.rakitVoucher != null) {
            discount = this.rakitVoucher.calculateDiscount(subtotal);
        }
        double total = Math.max(0, subtotal - discount);
        this.rakitSummaryLabel.setText("Total Watt: " + build.getTotalTdp() + "W | PSU: " + psuInfo
                + " | Diskon: " + CurrencyFormatter.formatRupiah(discount)
                + " | Total: " + CurrencyFormatter.formatRupiah(total));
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
        if (this.service.checkoutOrder(this.customer, order, this.rakitVoucher)) {
            resetRakit();
            loadAllSync();
            JOptionPane.showMessageDialog(this,
                    "Checkout rakitan berhasil! Pesanan #" + order.getId() + " diproses Admin.");
        } else {
            JOptionPane.showMessageDialog(this, this.service.getErrorMessage());
        }
    }

    // ==================== RIWAYAT, TOP-UP, & SYNC ====================

    private void refreshHistory() {
        this.historyModel.setRowCount(0);
        for (CustomerOrder order : this.orders) {
            String dateText = "-";
            if (order.getCreatedAt() != null) {
                dateText = order.getCreatedAt().format(DATE_FMT);
            }
            this.historyModel.addRow(new Object[] {
                    "#" + order.getId(), dateText,
                    CurrencyFormatter.formatRupiah(order.getTotalAmount()), order.getStatus()
            });
        }
    }

    private void showSelectedReceipt() {
        int row = this.historyTable.getSelectedRow();
        if (row < 0 || row >= this.orders.size()) {
            JOptionPane.showMessageDialog(this, "Pilih pesanan terlebih dahulu.");
            return;
        }
        JTextArea area = new JTextArea(this.orders.get(row).generateSimpleReceipt(), 16, 40);
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Struk Pesanan", JOptionPane.PLAIN_MESSAGE);
    }

    private void openTopUpDialog() {
        String input = JOptionPane.showInputDialog(this, "Nominal Top-Up (Rp):");
        if (input == null || input.trim().isEmpty()) {
            return;
        }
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
        if (refreshRakit) {
            refreshRakitDropdowns();
        }
    }

    private void doLogout() {
        stopThreads();
        dispose();
        new LoginFrame().setVisible(true);
    }

    private void stopThreads() {
        if (this.autoSyncThread != null) {
            this.autoSyncThread.stopSync();
        }
    }

    private DefaultTableModel createTableModel(String[] cols) {
        return new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
    }

    private static class PartChoice {
        private PCPart part;

        public PartChoice(PCPart part) {
            this.part = part;
        }

        public PCPart getPart() {
            return this.part;
        }

        @Override
        public String toString() {
            if (this.part == null) {
                return "-- Tidak dipilih --";
            }
            return this.part.getName() + " [" + this.part.getCondition() + "] - "
                    + CurrencyFormatter.formatRupiah(this.part.getSellingPrice())
                    + " (" + this.part.getTdpWatt() + "W, Stok: " + this.part.getStock() + ")";
        }
    }
}
