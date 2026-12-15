import java.time.LocalDateTime;

// satu catatan arus kas toko: amount positif = pemasukan, negatif = pengeluaran
public class CashTransaction {
    public static final String MODAL_AWAL = "MODAL_AWAL";
    public static final String ORDER_INCOME = "ORDER_INCOME";
    public static final String BUYBACK_EXPENSE = "BUYBACK_EXPENSE";
    public static final String SUPPLIER_RESTOCK = "SUPPLIER_RESTOCK";

    private int id;
    private LocalDateTime createdAt;
    private String type;
    private double amount;
    private String notes;

    public CashTransaction() {
        this.notes = "";
    }

    public CashTransaction(String type, double amount, String notes) {
        this.type = type;
        this.amount = amount;
        setNotes(notes);
    }

    public boolean isIncome() {
        return amount > 0;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = (notes == null) ? "" : notes.trim();
    }

    @Override
    public String toString() {
        return type + " " + (amount >= 0 ? "+" : "-") + "Rp" + String.format("%,.0f", Math.abs(amount));
    }
}
