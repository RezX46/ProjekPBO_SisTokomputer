import java.util.ArrayList;

public class CpuMoboSocketRule implements CompatibilityRule {
    @Override
    public ArrayList<String> evaluate(ArrayList<PCPart> parts) {
        CompatibilityRuleSupport.validateParts(parts);
        ArrayList<String> warnings = new ArrayList<>();

        for (PCPart cpuPart : parts) {
            if (!(cpuPart instanceof CPU)) {
                continue;
            }
            CPU cpu = (CPU) cpuPart;
            for (PCPart motherboardPart : parts) {
                if (!(motherboardPart instanceof Motherboard)) {
                    continue;
                }
                Motherboard motherboard = (Motherboard) motherboardPart;
                String socket = cpu.getSocket();
                ArrayList<String> supportedSockets = motherboard.getSupportedSockets();

                if (socket == null || socket.trim().isEmpty()) {
                    warnings.add(CompatibilityRuleSupport.displayName(cpu) + ": socket CPU belum diisi.");
                } else if (supportedSockets.isEmpty()) {
                    warnings.add(CompatibilityRuleSupport.displayName(motherboard)
                            + ": daftar socket motherboard belum diisi.");
                } else if (!CompatibilityRuleSupport.containsIgnoreCase(supportedSockets, socket)) {
                    warnings.add(CompatibilityRuleSupport.displayName(cpu) + " memakai socket " + socket
                            + ", tidak didukung oleh " + CompatibilityRuleSupport.displayName(motherboard) + ".");
                }
            }
        }
        return warnings;
    }
}
