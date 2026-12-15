import java.time.Duration;
import java.time.LocalDateTime;

// voucher promo simpel: kode, persentase diskon, dan batas waktu (detik/menit)
public class Voucher {
    private int id;
    private String code;
    private double discountPercent;
    private LocalDateTime expiresAt; // null = tanpa batas waktu
    private boolean active;

    public Voucher() {
        this.active = true;
    }

    public Voucher(int id, String code, double discountPercent, LocalDateTime expiresAt) {
        this.id = id;
        setCode(code);
        setDiscountPercent(discountPercent);
        this.expiresAt = expiresAt;
        this.active = true;
    }

    // helper cepat durasi 30 atau 60 detik dari sekarang)
    public static Voucher createWithDuration(String code, double discountPercent, int durationSeconds) {
        LocalDateTime expiry = durationSeconds > 0 ? LocalDateTime.now().plusSeconds(durationSeconds) : null;
        return new Voucher(0, code, discountPercent, expiry);
    }

    public boolean isExpired() {
        return expiresAt != null && LocalDateTime.now().isAfter(expiresAt);
    }

    public long getRemainingSeconds() {
        if (!active || expiresAt == null) {
            return 0;
        }
        long seconds = Duration.between(LocalDateTime.now(), expiresAt).getSeconds();
        return Math.max(0, seconds);
    }

    // null jika voucher bisa dipakai, selain itu berisi alasan penolakan
    public String getInvalidReason() {
        if (!active) {
            return "Voucher tidak aktif.";
        }
        if (isExpired()) {
            return "Voucher sudah habis waktunya.";
        }
        return null;
    }

    public boolean isValid() {
        return getInvalidReason() == null;
    }

    public double calculateDiscount(double subtotal) {
        if (!isValid() || subtotal <= 0) {
            return 0;
        }
        double discount = subtotal * (discountPercent / 100.0);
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

    public double getDiscountPercent() {
        return discountPercent;
    }

    public void setDiscountPercent(double discountPercent) {
        if (discountPercent < 0) {
            this.discountPercent = 0;
        } else if (discountPercent > 100) {
            this.discountPercent = 100;
        } else {
            this.discountPercent = discountPercent;
        }
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        String status = isValid() ? (expiresAt == null ? "Aktif" : "Sisa " + getRemainingSeconds() + " dtk") : "Habis";
        return code + " (" + String.format("%.0f", discountPercent) + "% | " + status + ")";
    }
}
