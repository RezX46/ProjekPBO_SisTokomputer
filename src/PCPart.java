import java.util.ArrayList;

// class induk untuk part pc
public abstract class PCPart extends Product implements CompatiblePart {
    protected int tdpWatt;

    public PCPart() {
        super();
    }

    public PCPart(int id, String name, ProductCondition condition,
            double sellingPrice, double costPrice, int stock, int warrantyMonths,
            int tdpWatt) {
        super(id, name, condition, sellingPrice, costPrice, stock, warrantyMonths);
        this.tdpWatt = Math.max(0, tdpWatt);
    }

    @Override
    public String getCategory() {
        return "PC Part";
    }

    @Override
    public int getTdpWatt() {
        return tdpWatt;
    }

    public void setTdpWatt(int tdpWatt) {
        this.tdpWatt = Math.max(0, tdpWatt);
    }

    // belum selesai
    @Override
    public ArrayList<String> getCompatibilitySpecs() {
        return new ArrayList<>();
    }

    public ArrayList<String> getSpecValues(String key) {
        ArrayList<String> result = new ArrayList<>();
        if (key == null) {
            return result;
        }
        String prefix = key.toLowerCase() + "=";
        for (String entry : getCompatibilitySpecs()) {
            if (entry != null && entry.toLowerCase().startsWith(prefix)) {
                result.add(entry.substring(prefix.length()).trim());
            }
        }
        return result;
    }
}
