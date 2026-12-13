import java.util.ArrayList;

public class Casing extends PCPart {
    private final ArrayList<String> supportedFormFactors = new ArrayList<>();

    public Casing() {
        super();
    }

    public Casing(int id, String name, String description, String condition,
            double sellingPrice, double costPrice, int stock, int tdpWatt) {
        super(id, name, description, condition, sellingPrice, costPrice, stock, tdpWatt);
    }

    public Casing(int id, String name, String description, String condition,
            double sellingPrice, double costPrice, int stock, int tdpWatt,
            ArrayList<String> supportedFormFactors) {
        this(id, name, description, condition, sellingPrice, costPrice, stock, tdpWatt);
        setSupportedFormFactors(supportedFormFactors);
    }

    @Override
    public String getPartType() {
        return "Casing";
    }

    @Override
    public String getSpecSummary() {
        String base = name + " | Form Factor " + supportedFormFactors;
        return description.isEmpty() ? base : base + " | " + description;
    }

    @Override
    public ArrayList<String> getCompatibilitySpecs() {
        ArrayList<String> specs = new ArrayList<>();
        for (String formFactor : supportedFormFactors) {
            specs.add("formfactor=" + formFactor);
        }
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
}
