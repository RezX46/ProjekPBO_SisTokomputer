import java.util.ArrayList;

// Representasi rakitan PC custom beserta opsi jasa rakit dan pengecekan kompatibilitas
public class CustomPCBuild {
    public static final double DEFAULT_ASSEMBLY_FEE = 150000;

    private final ArrayList<PCPart> selectedParts = new ArrayList<>();
    private boolean includeAssembly;
    private double assemblyFee;

    public CustomPCBuild() {
        this(false, DEFAULT_ASSEMBLY_FEE);
    }

    public CustomPCBuild(boolean includeAssembly, double assemblyFee) {
        this.includeAssembly = includeAssembly;
        setAssemblyFee(assemblyFee);
    }

    public void addPart(PCPart part) {
        if (part == null) {
            throw new IllegalArgumentException("Part tidak boleh null.");
        }
        selectedParts.add(part);
    }

    public boolean removePart(PCPart part) {
        return selectedParts.remove(part);
    }

    public void clearParts() {
        selectedParts.clear();
    }

    public ArrayList<PCPart> getSelectedParts() {
        return new ArrayList<>(selectedParts);
    }

    public void setSelectedParts(ArrayList<PCPart> parts) {
        CompatibilityRuleSupport.validateParts(parts);
        selectedParts.clear();
        selectedParts.addAll(parts);
    }

    public boolean isIncludeAssembly() {
        return includeAssembly;
    }

    public void setIncludeAssembly(boolean includeAssembly) {
        this.includeAssembly = includeAssembly;
    }

    public double getAssemblyFee() {
        return assemblyFee;
    }

    public void setAssemblyFee(double assemblyFee) {
        this.assemblyFee = Math.max(0, assemblyFee);
    }

    public double getEffectiveAssemblyFee() {
        return includeAssembly ? assemblyFee : 0;
    }

    public double calculatePartsSubtotal() {
        double subtotal = 0;
        for (PCPart part : selectedParts) {
            subtotal += part.calculateFinalPrice();
        }
        return subtotal;
    }

    public double calculateTotalPrice() {
        return calculatePartsSubtotal() + getEffectiveAssemblyFee();
    }

    // PSU dan CPUCooler menyimpan kapasitas Watt/pendinginan, bukan beban daya sistem
    public int getTotalTdp() {
        int totalTdp = 0;
        for (PCPart part : selectedParts) {
            if (!(part instanceof PSU) && !(part instanceof CPUCooler)) {
                totalTdp += part.getTdpWatt();
            }
        }
        return totalTdp;
    }

    public ArrayList<String> evaluateCompatibility() {
        return evaluateCompatibility(new CompatibilityEngine());
    }

    public ArrayList<String> evaluateCompatibility(CompatibilityEngine engine) {
        if (engine == null) {
            throw new IllegalArgumentException("CompatibilityEngine tidak boleh null.");
        }
        return engine.evaluate(selectedParts);
    }

    public boolean hasCompatibilityWarning() {
        return !evaluateCompatibility().isEmpty();
    }

    public boolean hasCompatibilityWarning(CompatibilityEngine engine) {
        return !evaluateCompatibility(engine).isEmpty();
    }

    public String getSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("Custom PC Build (").append(selectedParts.size()).append(" part)");
        if (includeAssembly) {
            sb.append(" + Jasa Rakit Rp").append(String.format("%,.0f", assemblyFee));
        }
        sb.append(" | Estimasi TDP: ").append(getTotalTdp()).append("W");
        sb.append(" | Total: Rp").append(String.format("%,.0f", calculateTotalPrice()));
        return sb.toString();
    }
}
