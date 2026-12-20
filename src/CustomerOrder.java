import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

// pesanan customer: DIPROSES -> DITERIMA / DITOLAK
public class CustomerOrder {
    public static final String STATUS_DIPROSES = "DIPROSES";
    public static final String STATUS_DITERIMA = "DITERIMA";
    public static final String STATUS_DITOLAK = "DITOLAK";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private int id;
    private int customerId;
    private LocalDateTime createdAt;
    private ArrayList<OrderItem> items;
    private double totalAmount;
    private double discountAmount;
    private String voucherCode;
    private boolean includeAssembly;
    private String status;
    private String notes;

    public CustomerOrder() {
        this.id = 0;
        this.customerId = 0;
        this.createdAt = null;
        this.items = new ArrayList<>();
        this.totalAmount = 0;
        this.discountAmount = 0;
        this.voucherCode = null;
        this.includeAssembly = false;
        this.status = STATUS_DIPROSES;
        this.notes = "";
    }

    public CustomerOrder(int customerId, boolean includeAssembly, String notes) {
        this.id = 0;
        this.customerId = customerId;
        this.createdAt = null;
        this.items = new ArrayList<>();
        this.totalAmount = 0;
        this.discountAmount = 0;
        this.voucherCode = null;
        this.includeAssembly = includeAssembly;
        this.status = STATUS_DIPROSES;
        setNotes(notes);
    }

    public void addItem(OrderItem item) {
        if (item == null) throw new IllegalArgumentException("Item tidak boleh null.");
        this.items.add(item);
    }

    public double calculateItemsSubtotal() {
        double subtotal = 0;
        for (OrderItem item : this.items) subtotal += item.getSubtotal();
        return subtotal;
    }

    public String generateSimpleReceipt() {
        StringBuilder sb = new StringBuilder();
        sb.append("===== STRUK SISTOKOMPUTER =====\n");
        sb.append("No. Pesanan : #").append(this.id).append("\n");
        sb.append("Tanggal     : ").append(this.createdAt == null ? "-" : this.createdAt.format(DATE_FORMAT)).append("\n");
        sb.append("Status      : ").append(this.status).append("\n");
        sb.append("-------------------------------\n");
        int no = 1;
        for (OrderItem item : this.items) {
            sb.append(no++).append(". ").append(item.getProductName()).append("\n");
            sb.append("   ").append(item.getQuantity()).append(" x Rp")
                    .append(CurrencyFormatter.formatNumber(item.getUnitPrice()))
                    .append(" = Rp").append(CurrencyFormatter.formatNumber(item.getSubtotal())).append("\n");
        }
        sb.append("-------------------------------\n");
        double itemsSubtotal = calculateItemsSubtotal();
        double assemblyFee = this.totalAmount + this.discountAmount - itemsSubtotal;
        sb.append(formatLine("Subtotal item", "Rp" + CurrencyFormatter.formatNumber(itemsSubtotal)));
        if (this.includeAssembly && assemblyFee > 0.005) {
            sb.append(formatLine("Jasa rakit", "Rp" + CurrencyFormatter.formatNumber(assemblyFee)));
        }
        if (this.discountAmount > 0) {
            String label = (this.voucherCode != null && !this.voucherCode.isEmpty())
                    ? "Voucher " + this.voucherCode : "Voucher";
            sb.append(formatLine(label, "-Rp" + CurrencyFormatter.formatNumber(this.discountAmount)));
        }
        sb.append(formatLine("TOTAL BAYAR", "Rp" + CurrencyFormatter.formatNumber(this.totalAmount)));
        if (STATUS_DITOLAK.equals(this.status)) sb.append("Pesanan ditolak, saldo sudah dikembalikan.\n");
        if (this.notes != null && !this.notes.isEmpty()) sb.append("Catatan: ").append(this.notes).append("\n");
        return sb.toString();
    }

    private String formatLine(String label, String value) { return String.format("%-18s: %s%n", label, value); }

    public int getId() { return this.id; }
    public void setId(int id) { this.id = id; }
    public int getCustomerId() { return this.customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }
    public LocalDateTime getCreatedAt() { return this.createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public ArrayList<OrderItem> getItems() { return new ArrayList<>(this.items); }
    public void setItems(ArrayList<OrderItem> newItems) {
        this.items.clear();
        if (newItems != null) this.items.addAll(newItems);
    }
    public double getTotalAmount() { return this.totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = Math.max(0, totalAmount); }
    public double getDiscountAmount() { return this.discountAmount; }
    public void setDiscountAmount(double discountAmount) { this.discountAmount = Math.max(0, discountAmount); }
    public String getVoucherCode() { return this.voucherCode; }
    public void setVoucherCode(String code) {
        this.voucherCode = (code == null || code.trim().isEmpty()) ? null : code.trim();
    }
    public boolean isIncludeAssembly() { return this.includeAssembly; }
    public void setIncludeAssembly(boolean includeAssembly) { this.includeAssembly = includeAssembly; }
    public String getStatus() { return this.status; }
    public void setStatus(String status) { this.status = status; }
    public String getNotes() { return this.notes; }
    public void setNotes(String notes) { this.notes = notes == null ? "" : notes.trim(); }

    @Override
    public String toString() {
        return "Pesanan #" + this.id + " [" + this.status + "] - Rp" + CurrencyFormatter.formatNumber(this.totalAmount);
    }
}
