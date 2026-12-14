import java.util.ArrayList;

public class CoolerSocketRule implements CompatibilityRule {
    @Override
    public ArrayList<String> evaluate(ArrayList<PCPart> parts) {
        CompatibilityRuleSupport.validateParts(parts);
        ArrayList<String> warnings = new ArrayList<>();
        ArrayList<CPUCooler> coolers = new ArrayList<>();
        ArrayList<CPU> cpus = new ArrayList<>();
        ArrayList<Motherboard> motherboards = new ArrayList<>();

        for (PCPart part : parts) {
            if (part instanceof CPUCooler) {
                coolers.add((CPUCooler) part);
            } else if (part instanceof CPU) {
                cpus.add((CPU) part);
            } else if (part instanceof Motherboard) {
                motherboards.add((Motherboard) part);
            }
        }

        for (CPUCooler cooler : coolers) {
            ArrayList<String> coolerSockets = cooler.getSupportedSockets();
            if (coolerSockets.isEmpty()) {
                warnings.add(CompatibilityRuleSupport.displayName(cooler)
                        + ": daftar socket yang didukung belum diisi.");
                continue;
            }

            if (!cpus.isEmpty()) {
                for (CPU cpu : cpus) {
                    String socket = cpu.getSocket();
                    if (socket == null || socket.trim().isEmpty()) {
                        warnings.add(CompatibilityRuleSupport.displayName(cpu) + ": socket CPU belum diisi.");
                    } else if (!CompatibilityRuleSupport.containsIgnoreCase(coolerSockets, socket)) {
                        warnings.add(CompatibilityRuleSupport.displayName(cooler)
                                + " tidak mendukung socket " + socket + " pada "
                                + CompatibilityRuleSupport.displayName(cpu) + ".");
                    }
                    if (cpu.getTdpWatt() > 0 && cooler.getCoolingCapacityTdp() > 0
                            && cooler.getCoolingCapacityTdp() < cpu.getTdpWatt()) {
                        warnings.add(CompatibilityRuleSupport.displayName(cooler)
                                + " memiliki kapasitas pendinginan " + cooler.getCoolingCapacityTdp()
                                + "W, di bawah TDP " + CompatibilityRuleSupport.displayName(cpu)
                                + " (" + cpu.getTdpWatt() + "W).");
                    }
                }
            } else {
                for (Motherboard motherboard : motherboards) {
                    ArrayList<String> motherboardSockets = motherboard.getSupportedSockets();
                    if (motherboardSockets.isEmpty()) {
                        warnings.add(CompatibilityRuleSupport.displayName(motherboard)
                                + ": daftar socket motherboard belum diisi.");
                    } else if (!hasSocketOverlap(coolerSockets, motherboardSockets)) {
                        warnings.add(CompatibilityRuleSupport.displayName(cooler)
                                + " tidak mendukung socket yang tersedia pada "
                                + CompatibilityRuleSupport.displayName(motherboard) + ".");
                    }
                }
            }
        }
        return warnings;
    }

    private boolean hasSocketOverlap(ArrayList<String> first, ArrayList<String> second) {
        for (String socket : first) {
            if (CompatibilityRuleSupport.containsIgnoreCase(second, socket)) {
                return true;
            }
        }
        return false;
    }
}
