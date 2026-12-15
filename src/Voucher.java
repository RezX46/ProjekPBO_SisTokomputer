import java.time.LocalDate;

// voucher / kode promo yang bisa dipakai saat checkout
public class Voucher {
    public static final String PERCENT = "PERCENT";
    public static final String FIXED = "FIXED";

    private int id;
    private String code;
    private String discountType; // PERCENT atau FIXED
    private double discountValue;
    private double minPurchase;
    private LocalDate expiryDate; // null = tidak ada tanggal kadaluarsa
    private int remainingQuota;
    private boolean active;

    public Voucher() {
        this.discountType = PERCENT;
        this.active = true;
    }

    public Voucher(int id, String code, String discountType, double discountValue,
            double minPurchase, LocalDate expiryDate, int remainingQuota) {
        this.id = id;
        setCode(code);
        setDiscountType(discountType);
        setDiscountValue(discountValue);
        setMinPurchase(minPurchase);
        this.expiryDate = expiryDate;
        setRemainingQuota(remainingQuota);
        this.active = true;
    }

    // null kalau voucher bisa dipakai, selain itu berisi alasan penolakannya
    public String getInvalidReason(double subtotal) {
        if (!active) {
            return "Voucher tidak aktif.";
        }
        if (remainingQuota <= 0) {
            return "Kuota voucher sudah habis.";
        }
        if (expiryDate != null && expiryDate.isBefore(LocalDate.now())) {
            return "Voucher sudah kedaluwarsa.";
        }
        if (subtotal < minPurchase) {
            return "Minimal belanja Rp" + String.format("%,.0f", minPurchase) + " untuk memakai voucher ini.";
        }
        return null;
    }

    public boolean isValidFor(double subtotal) {
        return getInvalidReason(subtotal) == null;
    }

    public double calculateDiscount(double subtotal) {
        if (!isValidFor(subtotal)) {
            return 0;
        }
        double discount = PERCENT.equals(discountType) ? subtotal * discountValue / 100.0 : discountValue;
        return Math.max(0, Math.min(discount, subtotal));
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = (code == null) ? "" : code.trim().toUpperCase();
    }

    public String getDiscountType() {
        return discountType;
    }

    public void setDiscountType(String discountType) {
        if (discountType != null && discountType.trim().equalsIgnoreCase(FIXED)) {
            this.discountType = FIXED;
        } else {
            this.discountType = PERCENT;
        }
    }

    public double getDiscountValue() {
        return discountValue;
    }

    public void setDiscountValue(double discountValue) {
        this.discountValue = Math.max(0, discountValue);
    }

    public double getMinPurchase() {
        return minPurchase;
    }

    public void setMinPurchase(double minPurchase) {
        this.minPurchase = Math.max(0, minPurchase);
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public int getRemainingQuota() {
        return remainingQuota;
    }

    public void setRemainingQuota(int remainingQuota) {
        this.remainingQuota = Math.max(0, remainingQuota);
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        String value = PERCENT.equals(discountType)
                ? String.format("%.0f", discountValue) + "%"
                : "Rp" + String.format("%,.0f", discountValue);
        return code + " (" + value + ", sisa " + remainingQuota + ")";
    }
}
