import java.util.ArrayList;

public class RAM extends PCPart {
    private String ramType;

    public RAM() {
        super();
    }

    public RAM(int id, String name, String description, String condition,
            double sellingPrice, double costPrice, int stock,
            int tdpWatt, String ramType) {
        super(id, name, description, condition, sellingPrice, costPrice, stock, tdpWatt);
        setRamType(ramType);
    }

    @Override
    public String getPartType() {
        return "RAM";
    }

    @Override
    public String getSpecSummary() {
        String base = name + " | " + ramType;
        return description.isEmpty() ? base : base + " | " + description;
    }

    @Override
    public ArrayList<String> getCompatibilitySpecs() {
        ArrayList<String> specs = new ArrayList<>();
        if (ramType != null && !ramType.trim().isEmpty()) {
            specs.add("ramtype=" + ramType.trim());
        }
        specs.add("tdp=" + getTdpWatt());
        return specs;
    }

    public String getRamType() {
        return ramType;
    }

    public void setRamType(String ramType) {
        this.ramType = (ramType == null) ? "" : ramType.trim().toUpperCase();
    }
}
