import java.time.Duration;
import java.time.LocalDateTime;

// voucher promo simpel: kode, persentase diskon, dan batas waktu (detik/menit)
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
        if (code == null) {
            this.code = "";
        } else {
            this.code = code.trim().toUpperCase();
        }
        if (discountPercent < 0) {
            this.discountPercent = 0;
        } else if (discountPercent > 100) {
            this.discountPercent = 100;
        } else {
            this.discountPercent = discountPercent;
        }
        this.expiresAt = expiresAt;
        this.active = true;
    }

    // helper cepat membuat voucher berdurasi detik dari sekarang
    public static Voucher createWithDuration(String code, double discountPercent, int durationSeconds) {
        LocalDateTime expiry = null;
        if (durationSeconds > 0) {
            expiry = LocalDateTime.now().plusSeconds(durationSeconds);
        }
        return new Voucher(0, code, discountPercent, expiry);
    }

    public boolean isExpired() {
        if (this.expiresAt == null) {
            return false;
        }
        return LocalDateTime.now().isAfter(this.expiresAt);
    }

    public long getRemainingSeconds() {
        if (!this.active || this.expiresAt == null) {
            return 0;
        }
        long millis = Duration.between(LocalDateTime.now(), this.expiresAt).toMillis();
        if (millis <= 0) {
            return 0;
        }
        return (millis + 999) / 1000;
    }

    // mengembalikan null jika voucher valid, selain itu alasan tidak berlaku
    public String getInvalidReason() {
        if (!this.active) {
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

    @Override
    public double calculateDiscount(double subtotal) {
        if (!isValid() || subtotal <= 0) {
            return 0;
        }
        double discount = subtotal * (this.discountPercent / 100.0);
        if (discount < 0) {
            return 0;
        }
        if (discount > subtotal) {
            return subtotal;
        }
        return discount;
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
        if (code == null) {
            this.code = "";
        } else {
            this.code = code.trim().toUpperCase();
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
        String status;
        if (isValid()) {
            if (this.expiresAt == null) {
                status = "Aktif";
            } else {
                status = "Sisa " + getRemainingSeconds() + " dtk";
            }
        } else {
            status = "Habis";
        }
        return this.code + " (" + String.format("%.0f", this.discountPercent) + "% | " + status + ")";
    }
}
