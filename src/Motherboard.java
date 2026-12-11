import java.util.ArrayList;

public class Motherboard extends PCPart {
    private final ArrayList<String> supportedSockets = new ArrayList<>();
    private final ArrayList<String> supportedRamTypes = new ArrayList<>();
    private final ArrayList<String> supportedFormFactors = new ArrayList<>();

    public Motherboard() {
        super();
    }

    public Motherboard(int id, String name, ProductCondition condition,
            double sellingPrice, double costPrice, int stock, int warrantyMonths,
            int tdpWatt) {
        super(id, name, condition, sellingPrice, costPrice, stock, warrantyMonths, tdpWatt);
    }

    public Motherboard(int id, String name, ProductCondition condition,
            double sellingPrice, double costPrice, int stock, int warrantyMonths,
            int tdpWatt, ArrayList<String> supportedSockets,
            ArrayList<String> supportedRamTypes, ArrayList<String> supportedFormFactors) {
        this(id, name, condition, sellingPrice, costPrice, stock, warrantyMonths, tdpWatt);
        setSupportedSockets(supportedSockets);
        setSupportedRamTypes(supportedRamTypes);
        setSupportedFormFactors(supportedFormFactors);
    }

    @Override
    public String getPartType() {
        return "Motherboard";
    }

    @Override
    public String getSpecSummary() {
        return name + " | Socket " + supportedSockets + " | RAM " + supportedRamTypes
                + " | Form Factor " + supportedFormFactors;
    }

    @Override
    public ArrayList<String> getCompatibilitySpecs() {
        ArrayList<String> specs = new ArrayList<>();
        for (String socket : supportedSockets) {
            if (socket != null && !socket.trim().isEmpty()) {
                specs.add("socket=" + socket.trim());
            }
        }
        for (String ramType : supportedRamTypes) {
            if (ramType != null && !ramType.trim().isEmpty()) {
                specs.add("ramtype=" + ramType.trim());
            }
        }
        for (String formFactor : supportedFormFactors) {
            if (formFactor != null && !formFactor.trim().isEmpty()) {
                specs.add("formfactor=" + formFactor.trim());
            }
        }
        specs.add("tdp=" + getTdpWatt());
        return specs;
    }

    public ArrayList<String> getSupportedSockets() {
        return new ArrayList<>(supportedSockets);
    }

    public void setSupportedSockets(ArrayList<String> sockets) {
        supportedSockets.clear();
        if (sockets != null) {
            for (String socket : sockets) {
                addSupportedSocket(socket);
            }
        }
    }

    public void addSupportedSocket(String socket) {
        if (socket != null && !socket.trim().isEmpty()) {
            String normalized = socket.trim().toUpperCase();
            if (!supportedSockets.contains(normalized)) {
                supportedSockets.add(normalized);
            }
        }
    }

    public ArrayList<String> getSupportedRamTypes() {
        return new ArrayList<>(supportedRamTypes);
    }

    public void setSupportedRamTypes(ArrayList<String> ramTypes) {
        supportedRamTypes.clear();
        if (ramTypes != null) {
            for (String ramType : ramTypes) {
                addSupportedRamType(ramType);
            }
        }
    }

    public void addSupportedRamType(String ramType) {
        if (ramType != null && !ramType.trim().isEmpty()) {
            String normalized = ramType.trim().toUpperCase();
            if (!supportedRamTypes.contains(normalized)) {
                supportedRamTypes.add(normalized);
            }
        }
    }

    public ArrayList<String> getSupportedFormFactors() {
        return new ArrayList<>(supportedFormFactors);
    }

    public void setSupportedFormFactors(ArrayList<String> formFactors) {
        supportedFormFactors.clear();
        if (formFactors != null) {
            for (String formFactor : formFactors) {
                addSupportedFormFactor(formFactor);
            }
        }
    }

    public void addSupportedFormFactor(String formFactor) {
        if (formFactor != null && !formFactor.trim().isEmpty()) {
            String normalized = formFactor.trim().toUpperCase();
            if (!supportedFormFactors.contains(normalized)) {
                supportedFormFactors.add(normalized);
            }
        }
    }
}
