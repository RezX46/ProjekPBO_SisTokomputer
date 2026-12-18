// class induk abstrak untuk seluruh produk hardware
public abstract class Product implements Discountable {
    protected int id;
    protected String name;
    protected String description;
    protected String condition;
    protected double sellingPrice;
    protected double costPrice;
    protected int stock;
    protected double discountPercent;
    protected boolean active;

    public Product() {
        this.id = 0;
        this.name = "";
        this.description = "";
        this.condition = "BARU";
        this.sellingPrice = 0;
        this.costPrice = 0;
        this.stock = 0;
        this.discountPercent = 0;
        this.active = true;
    }

    public Product(int id, String name, String description, String condition,
            double sellingPrice, double costPrice, int stock) {
        this.id = id;
        this.name = name;
        if (description == null) {
            this.description = "";
        } else {
            this.description = description.trim();
        }
        if (condition != null && condition.trim().equalsIgnoreCase("BEKAS")) {
            this.condition = "BEKAS";
        } else {
            this.condition = "BARU";
        }
        if (sellingPrice < 0) {
            this.sellingPrice = 0;
        } else {
            this.sellingPrice = sellingPrice;
        }
        if (costPrice < 0) {
            this.costPrice = 0;
        } else {
            this.costPrice = costPrice;
        }
        if (stock < 0) {
            this.stock = 0;
        } else {
            this.stock = stock;
        }
        this.discountPercent = 0;
        this.active = true;
    }

    public abstract String getCategory();

    public String getDisplayCategory() {
        return getCategory();
    }

    public boolean matchesFilter(String query, String selectedCategory, String selectedCondition) {
        if (!"Semua".equals(selectedCondition) && !this.condition.equalsIgnoreCase(selectedCondition)) {
            return false;
        }
        if ("PC Part (Semua)".equals(selectedCategory)) {
            if (!(this instanceof PCPart)) {
                return false;
            }
        } else if (!"Semua".equals(selectedCategory)) {
            if (this instanceof PCPart) {
                if (!((PCPart) this).getPartType().equalsIgnoreCase(selectedCategory)) {
                    return false;
                }
            } else if (!getCategory().equalsIgnoreCase(selectedCategory)) {
                return false;
            }
        }
        if (query == null || query.trim().isEmpty()) {
            return true;
        }
        String q = query.trim().toLowerCase();
        if (this.name.toLowerCase().contains(q)
                || this.description.toLowerCase().contains(q)
                || getCategory().toLowerCase().contains(q)
                || String.valueOf(this.id).equals(q)) {
            return true;
        }
        if (this instanceof PCPart) {
            return ((PCPart) this).getPartType().toLowerCase().contains(q);
        }
        return false;
    }

    public String getSpecSummary() {
        if (this.description != null && !this.description.isEmpty()) {
            return this.name + " | " + this.description;
        }
        return this.name + " [" + this.condition + "]";
    }

    @Override
    public double calculateFinalPrice() {
        double discountAmount = this.sellingPrice * (this.discountPercent / 100.0);
        double finalPrice = this.sellingPrice - discountAmount;
        if (finalPrice < 0) {
            return 0;
        }
        return finalPrice;
    }

    public void addStock(int quantity) {
        if (quantity > 0) {
            this.stock = this.stock + quantity;
        }
    }

    public boolean reduceStock(int quantity) {
        if (quantity <= 0 || quantity > this.stock) {
            return false;
        }
        this.stock = this.stock - quantity;
        return true;
    }

    public int getId() {
        return this.id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return this.description;
    }

    public void setDescription(String description) {
        if (description == null) {
            this.description = "";
        } else {
            this.description = description.trim();
        }
    }

    public String getCondition() {
        return this.condition;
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
        return this.sellingPrice;
    }

    public void setSellingPrice(double sellingPrice) {
        if (sellingPrice < 0) {
            this.sellingPrice = 0;
        } else {
            this.sellingPrice = sellingPrice;
        }
    }

    public double getCostPrice() {
        return this.costPrice;
    }

    public void setCostPrice(double costPrice) {
        if (costPrice < 0) {
            this.costPrice = 0;
        } else {
            this.costPrice = costPrice;
        }
    }

    public int getStock() {
        return this.stock;
    }

    public void setStock(int stock) {
        if (stock < 0) {
            this.stock = 0;
        } else {
            this.stock = stock;
        }
    }

    @Override
    public double getDiscountPercent() {
        return this.discountPercent;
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
        return this.active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return this.name + " [" + this.condition + "] - " + CurrencyFormatter.formatRupiah(calculateFinalPrice());
    }
}
