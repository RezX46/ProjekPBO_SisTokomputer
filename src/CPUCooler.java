import java.util.ArrayList;

public class CPUCooler extends PCPart {
    private final ArrayList<String> supportedSockets = new ArrayList<>();

    public CPUCooler() {
        super();
    }

    public CPUCooler(int id, String name, String description, String condition,
            double sellingPrice, double costPrice, int stock, int coolingCapacityTdp) {
        super(id, name, description, condition, sellingPrice, costPrice, stock, coolingCapacityTdp);
    }

    public CPUCooler(int id, String name, String description, String condition,
            double sellingPrice, double costPrice, int stock, int coolingCapacityTdp,
            ArrayList<String> supportedSockets) {
        this(id, name, description, condition, sellingPrice, costPrice, stock, coolingCapacityTdp);
        setSupportedSockets(supportedSockets);
    }

    @Override
    public String getPartType() {
        return "CPU Cooler";
    }

    @Override
    public String getSpecSummary() {
        String base = name + " | Socket " + supportedSockets + " | Kapasitas " + getTdpWatt() + "W";
        return description.isEmpty() ? base : base + " | " + description;
    }

    @Override
    public ArrayList<String> getCompatibilitySpecs() {
        ArrayList<String> specs = new ArrayList<>();
        for (String socket : supportedSockets) {
            specs.add("socket=" + socket);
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
