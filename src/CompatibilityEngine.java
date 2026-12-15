import java.util.ArrayList;

// Pengecekan & filter kompatibilitas untuk 5 aturan part PC
public class CompatibilityEngine {
    public static final int DEFAULT_OVERHEAD_WATT = 100;
    private final int overheadWatt;

    public CompatibilityEngine() {
        this(DEFAULT_OVERHEAD_WATT);
    }

    public CompatibilityEngine(int overheadWatt) {
        this.overheadWatt = Math.max(0, overheadWatt);
    }

    public ArrayList<String> evaluate(ArrayList<PCPart> parts) {
        validateParts(parts);
        ArrayList<String> warnings = new ArrayList<>();

        ArrayList<CPU> cpus = new ArrayList<>();
        ArrayList<Motherboard> mobos = new ArrayList<>();
        ArrayList<RAM> rams = new ArrayList<>();
        ArrayList<Casing> casings = new ArrayList<>();
        ArrayList<CPUCooler> coolers = new ArrayList<>();
        ArrayList<PSU> psus = new ArrayList<>();
        int totalComponentTdp = 0;

        for (PCPart p : parts) {
            if (p instanceof CPU) {
                cpus.add((CPU) p);
                totalComponentTdp += p.getTdpWatt();
            } else if (p instanceof Motherboard) {
                mobos.add((Motherboard) p);
            } else if (p instanceof RAM) {
                rams.add((RAM) p);
            } else if (p instanceof Casing) {
                casings.add((Casing) p);
            } else if (p instanceof CPUCooler) {
                coolers.add((CPUCooler) p);
            } else if (p instanceof PSU) {
                psus.add((PSU) p);
            } else if (p instanceof GPU) {
                totalComponentTdp += p.getTdpWatt();
            }
        }

        // 1. CPU <-> Motherboard (soket)
        for (CPU cpu : cpus) {
            for (Motherboard mobo : mobos) {
                if (!containsIgnoreCase(mobo.getSupportedSockets(), cpu.getSocket())) {
                    addUnique(warnings, "Soket CPU " + cpu.getName() + " (" + cpu.getSocket()
                            + ") tidak cocok dengan " + mobo.getName() + ".");
                }
            }
        }

        // 2. CPU Cooler <-> CPU / Motherboard (soket & kapasitas TDP)
        for (CPUCooler cooler : coolers) {
            if (!cpus.isEmpty()) {
                for (CPU cpu : cpus) {
                    if (!containsIgnoreCase(cooler.getSupportedSockets(), cpu.getSocket())) {
                        addUnique(warnings, cooler.getName() + " tidak mendukung soket " + cpu.getSocket() + ".");
                    }
                    if (cooler.getCoolingCapacityTdp() > 0 && cpu.getTdpWatt() > cooler.getCoolingCapacityTdp()) {
                        addUnique(warnings, "Kapasitas " + cooler.getName() + " (" + cooler.getCoolingCapacityTdp()
                                + "W) di bawah TDP " + cpu.getName() + " (" + cpu.getTdpWatt() + "W).");
                    }
                }
            } else {
                for (Motherboard mobo : mobos) {
                    if (!hasOverlap(cooler.getSupportedSockets(), mobo.getSupportedSockets())) {
                        addUnique(warnings, cooler.getName() + " tidak cocok dengan soket " + mobo.getName() + ".");
                    }
                }
            }
        }

        // 3. RAM <-> Motherboard (generasi DDR)
        for (RAM ram : rams) {
            for (Motherboard mobo : mobos) {
                if (!containsIgnoreCase(mobo.getSupportedRamTypes(), ram.getRamType())) {
                    addUnique(warnings, "RAM " + ram.getRamType() + " tidak didukung oleh " + mobo.getName() + ".");
                }
            }
        }

        // 4. Motherboard <-> Casing (form factor)
        for (Motherboard mobo : mobos) {
            for (Casing casing : casings) {
                if (!hasOverlap(mobo.getSupportedFormFactors(), casing.getSupportedFormFactors())) {
                    addUnique(warnings, casing.getName() + " tidak mendukung ukuran " + mobo.getName() + ".");
                }
            }
        }

        // 5. PSU <-> Estimasi daya CPU + GPU + overhead (PSU & Cooler tidak dihitung
        // sebagai beban)
        if (!psus.isEmpty() && totalComponentTdp > 0) {
            int requiredWatt = totalComponentTdp + overheadWatt;
            for (PSU psu : psus) {
                if (psu.getWattage() < requiredWatt) {
                    addUnique(warnings, psu.getName() + " (" + psu.getWattage()
                            + "W) kurang dari estimasi daya " + requiredWatt + "W.");
                }
            }
        }

        return warnings;
    }

    public boolean isCompatible(ArrayList<PCPart> parts) {
        return evaluate(parts).isEmpty();
    }

    public ArrayList<PCPart> filterCompatible(ArrayList<PCPart> selectedParts, ArrayList<PCPart> candidates) {
        validateParts(selectedParts);
        validateParts(candidates);

        ArrayList<String> baseWarnings = evaluate(selectedParts);
        ArrayList<PCPart> compatible = new ArrayList<>();
        for (PCPart candidate : candidates) {
            ArrayList<PCPart> test = new ArrayList<>(selectedParts);
            test.add(candidate);
            boolean hasNewWarning = false;
            for (String w : evaluate(test)) {
                if (!baseWarnings.contains(w)) {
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

    public static void validateParts(ArrayList<PCPart> parts) {
        if (parts == null) {
            throw new IllegalArgumentException("Daftar part tidak boleh null.");
        }
        for (PCPart p : parts) {
            if (p == null) {
                throw new IllegalArgumentException("Part tidak boleh null.");
            }
        }
    }

    private static void addUnique(ArrayList<String> list, String msg) {
        if (!list.contains(msg)) {
            list.add(msg);
        }
    }

    private static boolean containsIgnoreCase(ArrayList<String> list, String target) {
        if (list == null || target == null || target.trim().isEmpty()) {
            return false;
        }
        for (String item : list) {
            if (item != null && item.trim().equalsIgnoreCase(target.trim())) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasOverlap(ArrayList<String> a, ArrayList<String> b) {
        for (String item : a) {
            if (containsIgnoreCase(b, item)) {
                return true;
            }
        }
        return false;
    }
}
