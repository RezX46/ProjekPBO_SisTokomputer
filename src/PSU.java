import java.util.ArrayList;

public class PSU extends PCPart {
    private String efficiency;

    public PSU() {
        super();
    }

    public PSU(int id, String name, ProductCondition condition,
            double sellingPrice, double costPrice, int stock, int warrantyMonths,
            int wattage, String efficiency) {
        super(id, name, condition, sellingPrice, costPrice, stock, warrantyMonths, wattage);
        setEfficiency(efficiency);
    }

    @Override
    public String getPartType() {
        return "PSU";
    }

    @Override
    public String getSpecSummary() {
        return name + " | " + getTdpWatt() + "W | " + efficiency;
    }

    @Override
    public ArrayList<String> getCompatibilitySpecs() {
        ArrayList<String> specs = new ArrayList<>();
        specs.add("wattage=" + getTdpWatt());
        if (efficiency != null && !efficiency.trim().isEmpty()) {
            specs.add("efficiency=" + efficiency.trim());
        }
        return specs;
    }

    public int getWattage() {
        return getTdpWatt();
    }

    public void setWattage(int wattage) {
        setTdpWatt(wattage);
    }

    public String getEfficiency() {
        return efficiency;
    }

    public void setEfficiency(String efficiency) {
        if (efficiency == null) {
            this.efficiency = "";
        } else {
            this.efficiency = efficiency.trim();
        }
    }
}
