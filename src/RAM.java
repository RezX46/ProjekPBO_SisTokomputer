import java.util.ArrayList;

public class RAM extends PCPart {
    private String ramType;
    private int capacityGB;
    private int speedMHz;

    public RAM() {
        super();
    }

    public RAM(int id, String name, ProductCondition condition,
            double sellingPrice, double costPrice, int stock, int warrantyMonths,
            int tdpWatt, String ramType, int capacityGB, int speedMHz) {
        super(id, name, condition, sellingPrice, costPrice, stock, warrantyMonths, tdpWatt);
        setRamType(ramType);
        this.capacityGB = Math.max(0, capacityGB);
        this.speedMHz = Math.max(0, speedMHz);
    }

    @Override
    public String getPartType() {
        return "RAM";
    }

    @Override
    public String getSpecSummary() {
        return name + " | " + ramType + " " + capacityGB + "GB " + speedMHz + "MHz";
    }

    @Override
    public ArrayList<String> getCompatibilitySpecs() {
        ArrayList<String> specs = new ArrayList<>();
        if (ramType != null && !ramType.trim().isEmpty()) {
            specs.add("ramtype=" + ramType.trim());
        }
        specs.add("capacitygb=" + capacityGB);
        specs.add("speedmhz=" + speedMHz);
        specs.add("tdp=" + getTdpWatt());
        return specs;
    }

    public String getRamType() {
        return ramType;
    }

    public void setRamType(String ramType) {
        if (ramType == null) {
            this.ramType = "";
        } else {
            this.ramType = ramType.trim().toUpperCase();
        }
    }

    public int getCapacityGB() {
        return capacityGB;
    }

    public void setCapacityGB(int capacityGB) {
        this.capacityGB = Math.max(0, capacityGB);
    }

    public int getSpeedMHz() {
        return speedMHz;
    }

    public void setSpeedMHz(int speedMHz) {
        this.speedMHz = Math.max(0, speedMHz);
    }
}
