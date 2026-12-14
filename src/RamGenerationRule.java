import java.util.ArrayList;

public class RamGenerationRule implements CompatibilityRule {
    @Override
    public ArrayList<String> evaluate(ArrayList<PCPart> parts) {
        CompatibilityRuleSupport.validateParts(parts);
        ArrayList<String> warnings = new ArrayList<>();

        for (PCPart ramPart : parts) {
            if (!(ramPart instanceof RAM)) {
                continue;
            }
            RAM ram = (RAM) ramPart;
            for (PCPart motherboardPart : parts) {
                if (!(motherboardPart instanceof Motherboard)) {
                    continue;
                }
                Motherboard motherboard = (Motherboard) motherboardPart;
                String ramType = ram.getRamType();
                ArrayList<String> supportedTypes = motherboard.getSupportedRamTypes();

                if (ramType == null || ramType.trim().isEmpty()) {
                    warnings.add(CompatibilityRuleSupport.displayName(ram) + ": tipe RAM belum diisi.");
                } else if (supportedTypes.isEmpty()) {
                    warnings.add(CompatibilityRuleSupport.displayName(motherboard)
                            + ": daftar tipe RAM yang didukung belum diisi.");
                } else if (!CompatibilityRuleSupport.containsIgnoreCase(supportedTypes, ramType)) {
                    warnings.add(CompatibilityRuleSupport.displayName(ram) + " bertipe " + ramType
                            + ", tidak didukung oleh " + CompatibilityRuleSupport.displayName(motherboard) + ".");
                }
            }
        }
        return warnings;
    }
}
