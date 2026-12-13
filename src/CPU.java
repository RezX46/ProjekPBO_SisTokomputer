import java.util.ArrayList;

public class CPU extends PCPart {
    private String socket;

    public CPU() {
        super();
    }

    public CPU(int id, String name, String description, String condition,
            double sellingPrice, double costPrice, int stock,
            int tdpWatt, String socket) {
        super(id, name, description, condition, sellingPrice, costPrice, stock, tdpWatt);
        setSocket(socket);
    }

    @Override
    public String getPartType() {
        return "CPU";
    }

    @Override
    public String getSpecSummary() {
        String base = name + " | Socket " + socket + " | TDP " + getTdpWatt() + "W";
        return description.isEmpty() ? base : base + " | " + description;
    }

    @Override
    public ArrayList<String> getCompatibilitySpecs() {
        ArrayList<String> specs = new ArrayList<>();
        if (socket != null && !socket.trim().isEmpty()) {
            specs.add("socket=" + socket.trim());
        }
        specs.add("tdp=" + getTdpWatt());
        return specs;
    }

    public String getSocket() {
        return socket;
    }

    public void setSocket(String socket) {
        this.socket = (socket == null) ? "" : socket.trim().toUpperCase();
    }
}
