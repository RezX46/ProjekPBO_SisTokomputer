import java.util.ArrayList;

final class CompatibilityRuleSupport {
    private CompatibilityRuleSupport() {
    }

    static void validateParts(ArrayList<PCPart> parts) {
        if (parts == null) {
            throw new IllegalArgumentException("Daftar part tidak boleh null.");
        }
        for (int i = 0; i < parts.size(); i++) {
            if (parts.get(i) == null) {
                throw new IllegalArgumentException("Part pada indeks " + i + " tidak boleh null.");
            }
        }
    }

    static boolean containsIgnoreCase(ArrayList<String> values, String expected) {
        if (values == null || expected == null || expected.trim().isEmpty()) {
            return false;
        }
        for (String value : values) {
            if (value != null && value.trim().equalsIgnoreCase(expected.trim())) {
                return true;
            }
        }
        return false;
    }

    static String displayName(Product product) {
        String name = product.getName();
        return name == null || name.trim().isEmpty() ? product.getCategory() : name.trim();
    }
}
