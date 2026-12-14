import java.util.ArrayList;

public class CaseFormFactorRule implements CompatibilityRule {
    @Override
    public ArrayList<String> evaluate(ArrayList<PCPart> parts) {
        CompatibilityRuleSupport.validateParts(parts);
        ArrayList<String> warnings = new ArrayList<>();

        for (PCPart motherboardPart : parts) {
            if (!(motherboardPart instanceof Motherboard)) {
                continue;
            }
            Motherboard motherboard = (Motherboard) motherboardPart;
            for (PCPart casingPart : parts) {
                if (!(casingPart instanceof Casing)) {
                    continue;
                }
                Casing casing = (Casing) casingPart;
                ArrayList<String> motherboardFormFactors = motherboard.getSupportedFormFactors();
                ArrayList<String> casingFormFactors = casing.getSupportedFormFactors();

                if (motherboardFormFactors.isEmpty()) {
                    warnings.add(CompatibilityRuleSupport.displayName(motherboard)
                            + ": form factor motherboard belum diisi.");
                } else if (casingFormFactors.isEmpty()) {
                    warnings.add(CompatibilityRuleSupport.displayName(casing)
                            + ": daftar form factor yang didukung belum diisi.");
                } else if (!hasFormFactorOverlap(motherboardFormFactors, casingFormFactors)) {
                    warnings.add(CompatibilityRuleSupport.displayName(casing)
                            + " tidak mendukung form factor motherboard "
                            + CompatibilityRuleSupport.displayName(motherboard) + ".");
                }
            }
        }
        return warnings;
    }

    private boolean hasFormFactorOverlap(ArrayList<String> first, ArrayList<String> second) {
        for (String formFactor : first) {
            if (CompatibilityRuleSupport.containsIgnoreCase(second, formFactor)) {
                return true;
            }
        }
        return false;
    }
}
