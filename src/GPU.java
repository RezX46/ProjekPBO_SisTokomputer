import java.util.ArrayList;

public class GPU extends PCPart {
    private String gpuChipset;
    private int vramGB;

    public GPU() {
        super();
    }

    public GPU(int id, String name, ProductCondition condition,
            double sellingPrice, double costPrice, int stock, int warrantyMonths,
            int tdpWatt, String gpuChipset, int vramGB) {
        super(id, name, condition, sellingPrice, costPrice, stock, warrantyMonths, tdpWatt);
        setGpuChipset(gpuChipset);
        this.vramGB = Math.max(0, vramGB);
    }

    @Override
    public String getPartType() {
        return "GPU";
    }

    @Override
    public String getSpecSummary() {
        return name + " | " + gpuChipset + " | VRAM " + vramGB + "GB | TDP " + getTdpWatt() + "W";
    }

    @Override
    public ArrayList<String> getCompatibilitySpecs() {
        ArrayList<String> specs = new ArrayList<>();
        if (gpuChipset != null && !gpuChipset.trim().isEmpty()) {
            specs.add("gpuchipset=" + gpuChipset.trim());
        }
        specs.add("vramgb=" + vramGB);
        specs.add("tdp=" + getTdpWatt());
        return specs;
    }

    public String getGpuChipset() {
        return gpuChipset;
    }

    public void setGpuChipset(String gpuChipset) {
        if (gpuChipset == null) {
            this.gpuChipset = "";
        } else {
            this.gpuChipset = gpuChipset.trim();
        }
    }

    public int getVramGB() {
        return vramGB;
    }

    public void setVramGB(int vramGB) {
        this.vramGB = Math.max(0, vramGB);
    }
}
