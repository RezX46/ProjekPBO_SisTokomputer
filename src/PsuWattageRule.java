import java.util.ArrayList;

public class PsuWattageRule implements CompatibilityRule {
    private static final int DEFAULT_SYSTEM_OVERHEAD_WATT = 100;

    private final int systemOverheadWatt;

    public PsuWattageRule() {
        this(DEFAULT_SYSTEM_OVERHEAD_WATT);
    }

    public PsuWattageRule(int systemOverheadWatt) {
        if (systemOverheadWatt < 0) {
            throw new IllegalArgumentException("Overhead sistem tidak boleh negatif.");
        }
        this.systemOverheadWatt = systemOverheadWatt;
    }

    @Override
    public ArrayList<String> evaluate(ArrayList<PCPart> parts) {
        CompatibilityRuleSupport.validateParts(parts);
        ArrayList<String> warnings = new ArrayList<>();
        ArrayList<CPU> cpus = new ArrayList<>();
        ArrayList<GPU> gpus = new ArrayList<>();
        ArrayList<PSU> powerSupplies = new ArrayList<>();

        for (PCPart part : parts) {
            if (part instanceof CPU) {
                cpus.add((CPU) part);
            } else if (part instanceof GPU) {
                gpus.add((GPU) part);
            } else if (part instanceof PSU) {
                powerSupplies.add((PSU) part);
            }
        }

        if (powerSupplies.isEmpty() || (cpus.isEmpty() && gpus.isEmpty())) {
            return warnings;
        }

        long componentTdp = 0;
        boolean hasUnknownTdp = false;
        for (CPU cpu : cpus) {
            if (cpu.getTdpWatt() == 0) {
                hasUnknownTdp = true;
            } else {
                componentTdp += cpu.getTdpWatt();
            }
        }
        for (GPU gpu : gpus) {
            if (gpu.getTdpWatt() == 0) {
                hasUnknownTdp = true;
            } else {
                componentTdp += gpu.getTdpWatt();
            }
        }

        if (hasUnknownTdp) {
            warnings.add("Estimasi daya belum lengkap: TDP CPU atau GPU belum diisi.");
            return warnings;
        }

        long requiredWattage = componentTdp + systemOverheadWatt;
        for (PSU psu : powerSupplies) {
            if (psu.getWattage() < requiredWattage) {
                warnings.add(CompatibilityRuleSupport.displayName(psu) + " berkapasitas "
                        + psu.getWattage() + "W, sedangkan estimasi kebutuhan sistem "
                        + requiredWattage + "W (termasuk overhead " + systemOverheadWatt + "W).");
            }
        }
        return warnings;
    }
}
