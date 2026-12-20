import java.time.Duration;
import java.time.LocalDateTime;

// voucher promo: kode, persentase diskon, dan batas waktu
public class Voucher implements Discountable {
    private int id;
    private String code;
    private double discountPercent;
    private LocalDateTime expiresAt;
    private boolean active;

    public Voucher() {
        this.id = 0;
        this.code = "";
        this.discountPercent = 0;
        this.expiresAt = null;
        this.active = true;
    }

    public Voucher(int id, String code, double discountPercent, LocalDateTime expiresAt) {
        this.id = id;
        setCode(code);
        setDiscountPercent(discountPercent);
        this.expiresAt = expiresAt;
        this.active = true;
    }

    public static Voucher createWithDuration(String code, double discountPercent, int durationSeconds) {
        LocalDateTime expiry = durationSeconds > 0 ? LocalDateTime.now().plusSeconds(durationSeconds) : null;
        return new Voucher(0, code, discountPercent, expiry);
    }

    public boolean isExpired() {
        return this.expiresAt != null && LocalDateTime.now().isAfter(this.expiresAt);
    }

    public long getRemainingSeconds() {
        if (!this.active || this.expiresAt == null)
            return 0;
        long millis = Duration.between(LocalDateTime.now(), this.expiresAt).toMillis();
        return millis <= 0 ? 0 : (millis + 999) / 1000;
    }

    public String getInvalidReason() {
        if (!this.active)
            return "Voucher tidak aktif.";
        if (isExpired())
            return "Voucher sudah habis waktunya.";
        return null;
    }

    public boolean isValid() {
        return getInvalidReason() == null;
    }

    @Override
    public double calculateDiscount(double subtotal) {
        if (!isValid() || subtotal <= 0)
            return 0;
        return Math.min(subtotal, Math.max(0, subtotal * (this.discountPercent / 100.0)));
    }

    public int getId() {
        return this.id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return this.code;
    }

    public void setCode(String code) {
        this.code = code == null ? "" : code.trim().toUpperCase();
    }

    @Override
    public double getDiscountPercent() {
        return this.discountPercent;
    }

    @Override
    public void setDiscountPercent(double pct) {
        this.discountPercent = Math.max(0, Math.min(100, pct));
    }

    public LocalDateTime getExpiresAt() {
        return this.expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public boolean isActive() {
        return this.active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        String status = !isValid() ? "Habis"
                : (this.expiresAt == null ? "Aktif" : "Sisa " + getRemainingSeconds() + " dtk");
        return this.code + " (" + String.format("%.0f", this.discountPercent) + "% | " + status + ")";
    }
}
