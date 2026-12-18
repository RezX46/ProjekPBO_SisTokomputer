import java.time.LocalDateTime;

// satu catatan arus kas toko: amount positif = pemasukan, negatif = pengeluaran
public class CashTransaction {
    public static final String MODAL_AWAL = "MODAL_AWAL";
    public static final String ORDER_INCOME = "ORDER_INCOME";
    public static final String SUPPLIER_RESTOCK = "SUPPLIER_RESTOCK";

    private int id;
    private LocalDateTime createdAt;
    private String type;
    private double amount;
    private String notes;

    public CashTransaction() {
        this.id = 0;
        this.createdAt = null;
        this.type = "";
        this.amount = 0;
        this.notes = "";
    }

    public CashTransaction(String type, double amount, String notes) {
        this.id = 0;
        this.createdAt = null;
        this.type = type;
        this.amount = amount;
        if (notes == null) {
            this.notes = "";
        } else {
            this.notes = notes.trim();
        }
    }

    public boolean isIncome() {
        return this.amount > 0;
    }

    public int getId() {
        return this.id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDateTime getCreatedAt() {
        return this.createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getType() {
        return this.type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public double getAmount() {
        return this.amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getNotes() {
        return this.notes;
    }

    public void setNotes(String notes) {
        if (notes == null) {
            this.notes = "";
        } else {
            this.notes = notes.trim();
        }
    }

    @Override
    public String toString() {
        String sign = "+";
        if (this.amount < 0) {
            sign = "-";
        }
        return this.type + " " + sign + "Rp" + CurrencyFormatter.formatNumber(Math.abs(this.amount));
    }
}
