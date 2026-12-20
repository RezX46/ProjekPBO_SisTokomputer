// satu baris item di dalam pesanan
public class OrderItem {
    private int productId;
    private String productName;
    private int quantity;
    private double unitPrice;

    public OrderItem() {
        this.productId = 0;
        this.productName = "";
        this.quantity = 0;
        this.unitPrice = 0;
    }

    public OrderItem(int productId, String productName, int quantity, double unitPrice) {
        this.productId = productId;
        this.productName = productName;
        setQuantity(quantity);
        setUnitPrice(unitPrice);
    }

    public double getSubtotal() { return this.quantity * this.unitPrice; }
    public int getProductId() { return this.productId; }
    public void setProductId(int productId) { this.productId = productId; }
    public String getProductName() { return this.productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public int getQuantity() { return this.quantity; }
    public void setQuantity(int quantity) { this.quantity = Math.max(0, quantity); }
    public double getUnitPrice() { return this.unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = Math.max(0, unitPrice); }

    @Override
    public String toString() { return this.productName + " x" + this.quantity; }
}
