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
    private final ArrayList<OrderItem> items = new ArrayList<>();
    private double totalAmount;
    private double discountAmount; // potongan dari voucher
    private String voucherCode;
    private boolean includeAssembly;
    private boolean hasCompatibilityWarning;
    private String status;
    private String notes;

    public CustomerOrder() {
        this.status = STATUS_DIPROSES;
        this.notes = "";
    }

    public CustomerOrder(int customerId, boolean includeAssembly, String notes) {
        this();
        this.customerId = customerId;
        this.includeAssembly = includeAssembly;
        setNotes(notes);
    }

    public void addItem(OrderItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Item tidak boleh null.");
        }
        items.add(item);
    }

    public double calculateItemsSubtotal() {
        double subtotal = 0;
        for (OrderItem item : items) {
            subtotal += item.getSubtotal();
        }
        return subtotal;
    }

    // teks struk dibuat langsung dari data pesanan, tanpa tabel tambahan
    public String generateSimpleReceipt() {
        StringBuilder sb = new StringBuilder();
        sb.append("===== STRUK SISTOKOMPUTER =====\n");
        sb.append("No. Pesanan : #").append(id).append("\n");
        sb.append("Tanggal     : ").append(createdAt == null ? "-" : createdAt.format(DATE_FORMAT)).append("\n");
        sb.append("Status      : ").append(status).append("\n");
        sb.append("-------------------------------\n");
        int no = 1;
        for (OrderItem item : items) {
            sb.append(no++).append(". ").append(item.getProductName()).append("\n");
            sb.append("   ").append(item.getQuantity()).append(" x Rp").append(money(item.getUnitPrice()))
                    .append(" = Rp").append(money(item.getSubtotal())).append("\n");
        }
        sb.append("-------------------------------\n");
        double itemsSubtotal = calculateItemsSubtotal();
        double assemblyFee = totalAmount + discountAmount - itemsSubtotal;
        sb.append(line("Subtotal item", "Rp" + money(itemsSubtotal)));
        if (includeAssembly && assemblyFee > 0.005) {
            sb.append(line("Jasa rakit", "Rp" + money(assemblyFee)));
        }
        if (discountAmount > 0) {
            String label = (voucherCode == null || voucherCode.isEmpty()) ? "Voucher" : "Voucher " + voucherCode;
            sb.append(line(label, "-Rp" + money(discountAmount)));
        }
        sb.append(line("TOTAL BAYAR", "Rp" + money(totalAmount)));
        if (STATUS_DITOLAK.equals(status)) {
            sb.append("Pesanan ditolak, saldo sudah dikembalikan.\n");
        }
        if (notes != null && !notes.isEmpty()) {
            sb.append("Catatan: ").append(notes).append("\n");
        }
        return sb.toString();
    }

    private String line(String label, String value) {
        return String.format("%-18s: %s%n", label, value);
    }

    private String money(double value) {
        return String.format("%,.0f", value);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public ArrayList<OrderItem> getItems() {
        return new ArrayList<>(items);
    }

    public void setItems(ArrayList<OrderItem> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = Math.max(0, totalAmount);
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(double discountAmount) {
        this.discountAmount = Math.max(0, discountAmount);
    }

    public String getVoucherCode() {
        return voucherCode;
    }

    public void setVoucherCode(String voucherCode) {
        this.voucherCode = (voucherCode == null || voucherCode.trim().isEmpty()) ? null : voucherCode.trim();
    }

    public boolean isIncludeAssembly() {
        return includeAssembly;
    }

    public void setIncludeAssembly(boolean includeAssembly) {
        this.includeAssembly = includeAssembly;
    }

    public boolean isHasCompatibilityWarning() {
        return hasCompatibilityWarning;
    }

    public void setHasCompatibilityWarning(boolean hasCompatibilityWarning) {
        this.hasCompatibilityWarning = hasCompatibilityWarning;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = (notes == null) ? "" : notes.trim();
    }

    @Override
    public String toString() {
        return "Pesanan #" + id + " [" + status + "] - Rp" + money(totalAmount);
    }
}
