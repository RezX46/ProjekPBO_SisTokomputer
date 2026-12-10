// Kondisi barang (bekas/baru)
public enum ProductCondition {
    BARU("Baru"),
    BEKAS("Bekas");

    private final String label;

    ProductCondition(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
