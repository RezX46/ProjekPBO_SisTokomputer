import java.util.ArrayList;

//rakit PC custom beserta jasa rakit dan perkiraan total watt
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
        if (assemblyFee < 0) {
            this.assemblyFee = 0;
        } else {
            this.assemblyFee = assemblyFee;
        }
    }

    public void addPart(PCPart part) {
        if (part == null) {
            throw new IllegalArgumentException("Part tidak boleh null.");
        }
        this.selectedParts.add(part);
    }

    public boolean removePart(PCPart part) {
        return this.selectedParts.remove(part);
    }

    public void clearParts() {
        this.selectedParts.clear();
    }

    public ArrayList<PCPart> getSelectedParts() {
        return new ArrayList<>(this.selectedParts);
    }

    public void setSelectedParts(ArrayList<PCPart> parts) {
        this.selectedParts.clear();
        if (parts != null) {
            for (PCPart part : parts) {
                if (part != null) {
                    this.selectedParts.add(part);
                }
            }
        }
    }

    public boolean isIncludeAssembly() {
        return this.includeAssembly;
    }

    public void setIncludeAssembly(boolean includeAssembly) {
        this.includeAssembly = includeAssembly;
    }

    public double getAssemblyFee() {
        return this.assemblyFee;
    }

    public void setAssemblyFee(double assemblyFee) {
        if (assemblyFee < 0) {
            this.assemblyFee = 0;
        } else {
            this.assemblyFee = assemblyFee;
        }
    }

    public double getEffectiveAssemblyFee() {
        if (this.includeAssembly) {
            return this.assemblyFee;
        }
        return 0;
    }

    public double calculatePartsSubtotal() {
        double subtotal = 0;
        for (PCPart part : this.selectedParts) {
            subtotal = subtotal + part.calculateFinalPrice();
        }
        return subtotal;
    }

    public double calculateTotalPrice() {
        return calculatePartsSubtotal() + getEffectiveAssemblyFee();
    }

    // Menjumlahkan watt dari part yang dipilih
    public int getTotalTdp() {
        int totalWatt = 0;
        for (PCPart part : this.selectedParts) {
            if (!(part instanceof PSU)) {
                totalWatt = totalWatt + part.getTdpWatt();
            }
        }
        return totalWatt;
    }

    public String getSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("Custom PC Build (").append(this.selectedParts.size()).append(" part)");
        if (this.includeAssembly) {
            sb.append(" + Jasa Rakit ").append(CurrencyFormatter.formatRupiah(this.assemblyFee));
        }
        sb.append(" | Total Watt: ").append(getTotalTdp()).append("W");
        sb.append(" | Total: ").append(CurrencyFormatter.formatRupiah(calculateTotalPrice()));
        return sb.toString();
    }
}
