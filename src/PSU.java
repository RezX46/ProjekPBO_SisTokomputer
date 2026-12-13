import java.util.ArrayList;

public class PSU extends PCPart {

    public PSU() {
        super();
    }

    public PSU(int id, String name, String description, String condition,
            double sellingPrice, double costPrice, int stock, int wattage) {
        super(id, name, description, condition, sellingPrice, costPrice, stock, wattage);
    }

    @Override
    public String getPartType() {
        return "PSU";
    }

    @Override
    public String getSpecSummary() {
        String base = name + " | " + getTdpWatt() + "W";
        return description.isEmpty() ? base : base + " | " + description;
    }

    @Override
    public ArrayList<String> getCompatibilitySpecs() {
        ArrayList<String> specs = new ArrayList<>();
        specs.add("wattage=" + getTdpWatt());
        return specs;
    }

    public int getWattage() {
        return getTdpWatt();
    }

    public void setWattage(int wattage) {
        setTdpWatt(wattage);
    }
}
