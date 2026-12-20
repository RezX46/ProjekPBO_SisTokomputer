// class induk abstrak untuk seluruh produk hardware
public abstract class Product {
    protected int id;
    protected String name;
    protected String description;
    protected String condition;
    protected double sellingPrice;
    protected double costPrice;
    protected int stock;
    protected boolean active;

    public Product() {
        this.id = 0;
        this.name = "";
        this.description = "";
        this.condition = "BARU";
        this.sellingPrice = 0;
        this.costPrice = 0;
        this.stock = 0;
        this.active = true;
    }

    public Product(int id, String name, String description, String condition,
            double sellingPrice, double costPrice, int stock) {
        this.id = id;
        this.name = name;
        setDescription(description);
        setCondition(condition);
        setSellingPrice(sellingPrice);
        setCostPrice(costPrice);
        setStock(stock);
        this.active = true;
    }

    public abstract String getCategory();

    public String getDisplayCategory() { return getCategory(); }

    public boolean matchesFilter(String query, String selectedCategory, String selectedCondition) {
        if (!"Semua".equals(selectedCondition) && !this.condition.equalsIgnoreCase(selectedCondition)) return false;
        if ("PC Part (Semua)".equals(selectedCategory)) {
            if (!(this instanceof PCPart)) return false;
        } else if (!"Semua".equals(selectedCategory)) {
            if (this instanceof PCPart) {
                if (!((PCPart) this).getPartType().equalsIgnoreCase(selectedCategory)) return false;
            } else if (!getCategory().equalsIgnoreCase(selectedCategory)) {
                return false;
            }
        }
        if (query == null || query.trim().isEmpty()) return true;
        String q = query.trim().toLowerCase();
        if (this.name.toLowerCase().contains(q) || this.description.toLowerCase().contains(q)
                || getCategory().toLowerCase().contains(q) || String.valueOf(this.id).equals(q)) {
            return true;
        }
        return this instanceof PCPart && ((PCPart) this).getPartType().toLowerCase().contains(q);
    }

    public String getSpecSummary() {
        return (this.description != null && !this.description.isEmpty())
                ? this.name + " | " + this.description
                : this.name + " [" + this.condition + "]";
    }

    public void addStock(int quantity) {
        if (quantity > 0) this.stock += quantity;
    }

    public boolean reduceStock(int quantity) {
        if (quantity <= 0 || quantity > this.stock) return false;
        this.stock -= quantity;
        return true;
    }

    public int getId() { return this.id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return this.name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return this.description; }
    public void setDescription(String description) { this.description = description == null ? "" : description.trim(); }
    public String getCondition() { return this.condition; }
    public void setCondition(String cond) {
        this.condition = (cond != null && cond.trim().equalsIgnoreCase("BEKAS")) ? "BEKAS" : "BARU";
    }
    public boolean isUsed() { return "BEKAS".equals(this.condition); }
    public double getSellingPrice() { return this.sellingPrice; }
    public void setSellingPrice(double sellingPrice) { this.sellingPrice = Math.max(0, sellingPrice); }
    public double getCostPrice() { return this.costPrice; }
    public void setCostPrice(double costPrice) { this.costPrice = Math.max(0, costPrice); }
    public int getStock() { return this.stock; }
    public void setStock(int stock) { this.stock = Math.max(0, stock); }
    public boolean isActive() { return this.active; }
    public void setActive(boolean active) { this.active = active; }

    @Override
    public String toString() {
        return this.name + " [" + this.condition + "] - " + CurrencyFormatter.formatRupiah(this.sellingPrice);
    }
}
