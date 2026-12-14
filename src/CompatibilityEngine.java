import java.util.ArrayList;

public class CompatibilityEngine {
    private final ArrayList<CompatibilityRule> rules = new ArrayList<>();

    public CompatibilityEngine() {
        registerRule(new CpuMoboSocketRule());
        registerRule(new CoolerSocketRule());
        registerRule(new RamGenerationRule());
        registerRule(new CaseFormFactorRule());
        registerRule(new PsuWattageRule());
    }

    public void registerRule(CompatibilityRule rule) {
        if (rule == null) {
            throw new IllegalArgumentException("Compatibility rule tidak boleh null.");
        }
        rules.add(rule);
    }

    public ArrayList<String> evaluate(ArrayList<PCPart> parts) {
        CompatibilityRuleSupport.validateParts(parts);
        ArrayList<String> warnings = new ArrayList<>();

        for (CompatibilityRule rule : rules) {
            ArrayList<String> ruleWarnings = rule.evaluate(parts);
            if (ruleWarnings == null) {
                throw new IllegalStateException("Compatibility rule mengembalikan hasil null.");
            }
            for (String warning : ruleWarnings) {
                if (!warnings.contains(warning)) {
                    warnings.add(warning);
                }
            }
        }
        return warnings;
    }

    public boolean isCompatible(ArrayList<PCPart> parts) {
        return evaluate(parts).isEmpty();
    }

    public ArrayList<PCPart> filterCompatible(ArrayList<PCPart> selectedParts, ArrayList<PCPart> candidates) {
        CompatibilityRuleSupport.validateParts(selectedParts);
        CompatibilityRuleSupport.validateParts(candidates);

        ArrayList<String> baseWarnings = evaluate(selectedParts);
        ArrayList<PCPart> compatible = new ArrayList<>();

        for (PCPart candidate : candidates) {
            ArrayList<PCPart> testParts = new ArrayList<>(selectedParts);
            testParts.add(candidate);

            ArrayList<String> testWarnings = evaluate(testParts);
            boolean hasNewWarning = false;
            for (String warning : testWarnings) {
                if (!baseWarnings.contains(warning)) {
                    hasNewWarning = true;
                    break;
                }
            }
            if (!hasNewWarning) {
                compatible.add(candidate);
            }
        }
        return compatible;
    }

    public ArrayList<CompatibilityRule> getRules() {
        return new ArrayList<>(rules);
    }
}
