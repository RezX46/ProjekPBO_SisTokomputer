import java.util.ArrayList;

public class Casing extends PCPart {
    private final ArrayList<String> supportedFormFactors = new ArrayList<>();
    private int includedFans;

    public Casing() {
        super();
    }

    public Casing(int id, String name, ProductCondition condition,
            double sellingPrice, double costPrice, int stock, int warrantyMonths,
            int tdpWatt, int includedFans) {
        super(id, name, condition, sellingPrice, costPrice, stock, warrantyMonths, tdpWatt);
        this.includedFans = Math.max(0, includedFans);
    }

    public Casing(int id, String name, ProductCondition condition,
            double sellingPrice, double costPrice, int stock, int warrantyMonths,
            int tdpWatt, ArrayList<String> supportedFormFactors, int includedFans) {
        this(id, name, condition, sellingPrice, costPrice, stock, warrantyMonths,
                tdpWatt, includedFans);
        setSupportedFormFactors(supportedFormFactors);
    }

    @Override
    public String getPartType() {
        return "Casing";
    }

    @Override
    public String getSpecSummary() {
        return name + " | Form Factor " + supportedFormFactors + " | Fan " + includedFans;
    }

    @Override
    public ArrayList<String> getCompatibilitySpecs() {
        ArrayList<String> specs = new ArrayList<>();
        for (String formFactor : supportedFormFactors) {
            if (formFactor != null && !formFactor.trim().isEmpty()) {
                specs.add("formfactor=" + formFactor.trim());
            }
        }
        specs.add("includedfans=" + includedFans);
        return specs;
    }

    public ArrayList<String> getSupportedFormFactors() {
        return new ArrayList<>(supportedFormFactors);
    }

    public void setSupportedFormFactors(ArrayList<String> formFactors) {
        supportedFormFactors.clear();
        if (formFactors != null) {
            for (String formFactor : formFactors) {
                addSupportedFormFactor(formFactor);
            }
        }
    }

    public void addSupportedFormFactor(String formFactor) {
        if (formFactor != null && !formFactor.trim().isEmpty()) {
            String normalized = formFactor.trim().toUpperCase();
            if (!supportedFormFactors.contains(normalized)) {
                supportedFormFactors.add(normalized);
            }
        }
    }

    public int getIncludedFans() {
        return includedFans;
    }

    public void setIncludedFans(int includedFans) {
        this.includedFans = Math.max(0, includedFans);
    }
}
