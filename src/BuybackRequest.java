import java.time.LocalDateTime;

// pengajuan jual / trade-in barang bekas dari customer ke toko
public class BuybackRequest {
    public static final String STATUS_MENUNGGU = "MENUNGGU";
    public static final String STATUS_DITERIMA = "DITERIMA";
    public static final String STATUS_DITOLAK = "DITOLAK";

    private int id;
    private int customerId;
    private int referenceProductId; // produk acuan dari katalog
    private LocalDateTime createdAt;
    private String conditionNotes;
    private double proposedPrice;
    private String status;
    private String rejectionReason;

    public BuybackRequest() {
        this.conditionNotes = "";
        this.status = STATUS_MENUNGGU;
    }

    public BuybackRequest(int customerId, int referenceProductId, String conditionNotes, double proposedPrice) {
        this();
        this.customerId = customerId;
        this.referenceProductId = referenceProductId;
        setConditionNotes(conditionNotes);
        this.proposedPrice = Math.max(0, proposedPrice);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public int getReferenceProductId() {
        return referenceProductId;
    }

    public void setReferenceProductId(int referenceProductId) {
        this.referenceProductId = referenceProductId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getConditionNotes() {
        return conditionNotes;
    }

    public void setConditionNotes(String conditionNotes) {
        this.conditionNotes = (conditionNotes == null) ? "" : conditionNotes.trim();
    }

    public double getProposedPrice() {
        return proposedPrice;
    }

    public void setProposedPrice(double proposedPrice) {
        this.proposedPrice = Math.max(0, proposedPrice);
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

    @Override
    public String toString() {
        return "Buyback #" + id + " [" + status + "] - Rp" + String.format("%,.0f", proposedPrice);
    }
}
