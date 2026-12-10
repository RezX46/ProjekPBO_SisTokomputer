// class induk untuk seluruh produk hardware
public abstract class Product implements Discountable {
    protected int id;
    protected String name;
    protected ProductCondition condition;
    protected double sellingPrice;
    protected double costPrice;
    protected int stock;
    protected int warrantyMonths;
    protected double discountPercent;
    protected boolean active;

    public Product() {
        this.condition = ProductCondition.BARU;
        this.active = true;
    }

    public Product(int id, String name, ProductCondition condition,
            double sellingPrice, double costPrice, int stock, int warrantyMonths) {
        this.id = id;
        this.name = name;
        this.condition = (condition != null) ? condition : ProductCondition.BARU;
        this.sellingPrice = Math.max(0, sellingPrice);
        this.costPrice = Math.max(0, costPrice);
        this.stock = Math.max(0, stock);
        this.warrantyMonths = Math.max(0, warrantyMonths);
        this.discountPercent = 0;
        this.active = true;
    }

    public abstract String getCategory();

    public abstract String getSpecSummary();

    @Override
    public double calculateFinalPrice() {
        double discountAmount = sellingPrice * (discountPercent / 100.0);
        return Math.max(0, sellingPrice - discountAmount);
    }

    public void addStock(int quantity) {
        if (quantity > 0) {
            this.stock += quantity;
        }
    }

    public boolean reduceStock(int quantity) {
        if (quantity <= 0 || quantity > this.stock) {
            return false;
        }
        this.stock -= quantity;
        return true;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public ProductCondition getCondition() {
        return condition;
    }

    public void setCondition(ProductCondition condition) {
        if (condition != null) {
            this.condition = condition;
        }
    }

    public double getSellingPrice() {
        return sellingPrice;
    }

    public void setSellingPrice(double sellingPrice) {
        this.sellingPrice = Math.max(0, sellingPrice);
    }

    public double getCostPrice() {
        return costPrice;
    }

    public void setCostPrice(double costPrice) {
        this.costPrice = Math.max(0, costPrice);
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = Math.max(0, stock);
    }

    public int getWarrantyMonths() {
        return warrantyMonths;
    }

    public void setWarrantyMonths(int warrantyMonths) {
        this.warrantyMonths = Math.max(0, warrantyMonths);
    }

    @Override
    public double getDiscountPercent() {
        return discountPercent;
    }

    @Override
    public void setDiscountPercent(double discountPercent) {
        if (discountPercent < 0) {
            this.discountPercent = 0;
        } else if (discountPercent > 100) {
            this.discountPercent = 100;
        } else {
            this.discountPercent = discountPercent;
        }
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return name + " [" + condition.getLabel() + "] - Rp" + String.format("%,.0f", calculateFinalPrice());
    }
}
