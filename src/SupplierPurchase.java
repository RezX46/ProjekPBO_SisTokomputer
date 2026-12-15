import java.time.LocalDateTime;
import java.util.ArrayList;

// transaksi restock ke supplier (harga per item = harga modal)
public class SupplierPurchase {
    public static final String STATUS_SELESAI = "SELESAI";

    private int id;
    private int supplierId;
    private LocalDateTime createdAt;
    private final ArrayList<OrderItem> items = new ArrayList<>();
    private double totalAmount;
    private int deliveryProgress; // 0 - 100, dipakai simulasi pengiriman di sesi thread
    private String status;

    public SupplierPurchase() {
        this.status = STATUS_SELESAI;
    }

    public SupplierPurchase(int supplierId) {
        this();
        this.supplierId = supplierId;
    }

    public void addItem(OrderItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Item tidak boleh null.");
        }
        items.add(item);
    }

    public double calculateTotal() {
        double total = 0;
        for (OrderItem item : items) {
            total += item.getSubtotal();
        }
        return total;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(int supplierId) {
        this.supplierId = supplierId;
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

    public int getDeliveryProgress() {
        return deliveryProgress;
    }

    public void setDeliveryProgress(int deliveryProgress) {
        this.deliveryProgress = Math.max(0, Math.min(100, deliveryProgress));
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Restock #" + id + " [" + status + "] - Rp" + String.format("%,.0f", totalAmount);
    }
}
