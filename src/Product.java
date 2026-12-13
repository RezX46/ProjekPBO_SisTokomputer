// class induk untuk seluruh produk hardware
public abstract class Product implements Discountable {
    protected int id;
    protected String name;
    protected String description;
    protected String condition; // "BARU" atau "BEKAS"
    protected double sellingPrice;
    protected double costPrice;
    protected int stock;
    protected double discountPercent;
    protected boolean active;

    public Product() {
        this.description = "";
        this.condition = "BARU";
        this.active = true;
    }

    public Product(int id, String name, String description, String condition,
            double sellingPrice, double costPrice, int stock) {
        this.id = id;
        this.name = name;
        setDescription(description);
        setCondition(condition);
        this.sellingPrice = Math.max(0, sellingPrice);
        this.costPrice = Math.max(0, costPrice);
        this.stock = Math.max(0, stock);
        this.discountPercent = 0;
        this.active = true;
    }

    public abstract String getCategory();

    public String getSpecSummary() {
        if (description != null && !description.isEmpty()) {
            return name + " | " + description;
        }
        return name + " [" + condition + "]";
    }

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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = (description == null) ? "" : description.trim();
    }

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        if (condition != null && condition.trim().equalsIgnoreCase("BEKAS")) {
            this.condition = "BEKAS";
        } else {
            this.condition = "BARU";
        }
    }

    public boolean isUsed() {
        return "BEKAS".equals(this.condition);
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
        return name + " [" + condition + "] - Rp" + String.format("%,.0f", calculateFinalPrice());
    }
}
