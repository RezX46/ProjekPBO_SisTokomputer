import java.util.ArrayList;

public class CPU extends PCPart {
    private String socket;

    public CPU() {
        super();
    }

    public CPU(int id, String name, ProductCondition condition,
            double sellingPrice, double costPrice, int stock, int warrantyMonths,
            int tdpWatt, String socket) {
        super(id, name, condition, sellingPrice, costPrice, stock, warrantyMonths, tdpWatt);
        setSocket(socket);
    }

    @Override
    public String getPartType() {
        return "CPU";
    }

    @Override
    public String getSpecSummary() {
        return name + " | Socket " + socket + " | TDP " + getTdpWatt() + "W";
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
        if (socket == null) {
            this.socket = "";
        } else {
            this.socket = socket.trim().toUpperCase();
        }
    }
}
