import java.util.ArrayList;

public class CPUCooler extends PCPart {
    private final ArrayList<String> supportedSockets = new ArrayList<>();

    public CPUCooler() {
        super();
    }

    public CPUCooler(int id, String name, ProductCondition condition,
            double sellingPrice, double costPrice, int stock, int warrantyMonths,
            int coolingCapacityTdp) {
        super(id, name, condition, sellingPrice, costPrice, stock, warrantyMonths, coolingCapacityTdp);
    }

    public CPUCooler(int id, String name, ProductCondition condition,
            double sellingPrice, double costPrice, int stock, int warrantyMonths,
            int coolingCapacityTdp, ArrayList<String> supportedSockets) {
        this(id, name, condition, sellingPrice, costPrice, stock, warrantyMonths,
                coolingCapacityTdp);
        setSupportedSockets(supportedSockets);
    }

    @Override
    public String getPartType() {
        return "CPU Cooler";
    }

    @Override
    public String getSpecSummary() {
        return name + " | Socket " + supportedSockets + " | Kapasitas " + getTdpWatt() + "W";
    }

    @Override
    public ArrayList<String> getCompatibilitySpecs() {
        ArrayList<String> specs = new ArrayList<>();
        for (String socket : supportedSockets) {
            if (socket != null && !socket.trim().isEmpty()) {
                specs.add("socket=" + socket.trim());
            }
        }
        specs.add("coolingtdp=" + getTdpWatt());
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

    public int getCoolingCapacityTdp() {
        return getTdpWatt();
    }

    public void setCoolingCapacityTdp(int coolingCapacityTdp) {
        setTdpWatt(coolingCapacityTdp);
    }
}
