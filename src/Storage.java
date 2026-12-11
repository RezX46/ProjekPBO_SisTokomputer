import java.util.ArrayList;

public class Storage extends PCPart {
    private String storageType;
    private String interfaceType;
    private int capacityGB;

    public Storage() {
        super();
    }

    public Storage(int id, String name, ProductCondition condition,
            double sellingPrice, double costPrice, int stock, int warrantyMonths,
            int tdpWatt, String storageType, String interfaceType, int capacityGB) {
        super(id, name, condition, sellingPrice, costPrice, stock, warrantyMonths, tdpWatt);
        setStorageType(storageType);
        setInterfaceType(interfaceType);
        this.capacityGB = Math.max(0, capacityGB);
    }

    @Override
    public String getPartType() {
        return "Storage";
    }

    @Override
    public String getSpecSummary() {
        return name + " | " + storageType + " " + capacityGB + "GB | " + interfaceType;
    }

    @Override
    public ArrayList<String> getCompatibilitySpecs() {
        ArrayList<String> specs = new ArrayList<>();
        if (storageType != null && !storageType.trim().isEmpty()) {
            specs.add("storagetype=" + storageType.trim());
        }
        if (interfaceType != null && !interfaceType.trim().isEmpty()) {
            specs.add("interface=" + interfaceType.trim());
        }
        specs.add("capacitygb=" + capacityGB);
        specs.add("tdp=" + getTdpWatt());
        return specs;
    }

    public String getStorageType() {
        return storageType;
    }

    public void setStorageType(String storageType) {
        if (storageType == null) {
            this.storageType = "";
        } else {
            this.storageType = storageType.trim().toUpperCase();
        }
    }

    public String getInterfaceType() {
        return interfaceType;
    }

    public void setInterfaceType(String interfaceType) {
        if (interfaceType == null) {
            this.interfaceType = "";
        } else {
            this.interfaceType = interfaceType.trim().toUpperCase();
        }
    }

    public int getCapacityGB() {
        return capacityGB;
    }

    public void setCapacityGB(int capacityGB) {
        this.capacityGB = Math.max(0, capacityGB);
    }
}
