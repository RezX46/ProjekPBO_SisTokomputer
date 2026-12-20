import java.util.ArrayList;

// rakit PC custom beserta jasa rakit dan perkiraan total watt
public class CustomPCBuild {
    public static final double DEFAULT_ASSEMBLY_FEE = 150000;

    private ArrayList<PCPart> selectedParts;
    private boolean includeAssembly;
    private double assemblyFee;

    public CustomPCBuild() {
        this.selectedParts = new ArrayList<>();
        this.includeAssembly = false;
        this.assemblyFee = DEFAULT_ASSEMBLY_FEE;
    }

    public CustomPCBuild(boolean includeAssembly, double assemblyFee) {
        this.selectedParts = new ArrayList<>();
        this.includeAssembly = includeAssembly;
        this.assemblyFee = Math.max(0, assemblyFee);
    }

    public void addPart(PCPart part) {
        if (part == null) throw new IllegalArgumentException("Part tidak boleh null.");
        this.selectedParts.add(part);
    }

    public ArrayList<PCPart> getSelectedParts() { return new ArrayList<>(this.selectedParts); }
    public boolean isIncludeAssembly() { return this.includeAssembly; }
    public void setIncludeAssembly(boolean includeAssembly) { this.includeAssembly = includeAssembly; }
    public double getEffectiveAssemblyFee() { return this.includeAssembly ? this.assemblyFee : 0; }

    public double calculatePartsSubtotal() {
        double subtotal = 0;
        for (PCPart part : this.selectedParts) subtotal += part.getSellingPrice();
        return subtotal;
    }

    public double calculateTotalPrice() { return calculatePartsSubtotal() + getEffectiveAssemblyFee(); }

    public int getTotalTdp() {
        int totalWatt = 0;
        for (PCPart part : this.selectedParts) {
            if (!part.isPSU()) totalWatt += part.getTdpWatt();
        }
        return totalWatt;
    }
}
