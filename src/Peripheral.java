public class Peripheral extends Product {
    private String peripheralType;
    private String connectionType;

    public Peripheral() {
        super();
    }

    public Peripheral(int id, String name, ProductCondition condition,
            double sellingPrice, double costPrice, int stock, int warrantyMonths,
            String peripheralType, String connectionType) {
        super(id, name, condition, sellingPrice, costPrice, stock, warrantyMonths);
        this.peripheralType = peripheralType;
        this.connectionType = connectionType;
    }

    @Override
    public String getCategory() {
        return "Peripheral";
    }

    @Override
    public String getSpecSummary() {
        return peripheralType + " | Koneksi: " + connectionType;
    }

    public String getPeripheralType() {
        return peripheralType;
    }

    public void setPeripheralType(String peripheralType) {
        this.peripheralType = peripheralType;
    }

    public String getConnectionType() {
        return connectionType;
    }

    public void setConnectionType(String connectionType) {
        this.connectionType = connectionType;
    }
}
