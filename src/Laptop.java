public class Laptop extends Product {
    private String cpuSpec;
    private String ramSpec;
    private String storageSpec;
    private String gpuSpec;
    private double screenSizeInch;

    public Laptop() {
        super();
    }

    public Laptop(int id, String name, ProductCondition condition,
            double sellingPrice, double costPrice, int stock, int warrantyMonths,
            String cpuSpec, String ramSpec, String storageSpec, String gpuSpec, double screenSizeInch) {
        super(id, name, condition, sellingPrice, costPrice, stock, warrantyMonths);
        this.cpuSpec = cpuSpec;
        this.ramSpec = ramSpec;
        this.storageSpec = storageSpec;
        this.gpuSpec = gpuSpec;
        this.screenSizeInch = screenSizeInch;
    }

    @Override
    public String getCategory() {
        return "Laptop";
    }

    @Override
    public String getSpecSummary() {
        return String.format("%s | RAM %s | %s | GPU %s | %.1f\"",
                cpuSpec, ramSpec, storageSpec, gpuSpec, screenSizeInch);
    }

    public String getCpuSpec() {
        return cpuSpec;
    }

    public void setCpuSpec(String cpuSpec) {
        this.cpuSpec = cpuSpec;
    }

    public String getRamSpec() {
        return ramSpec;
    }

    public void setRamSpec(String ramSpec) {
        this.ramSpec = ramSpec;
    }

    public String getStorageSpec() {
        return storageSpec;
    }

    public void setStorageSpec(String storageSpec) {
        this.storageSpec = storageSpec;
    }

    public String getGpuSpec() {
        return gpuSpec;
    }

    public void setGpuSpec(String gpuSpec) {
        this.gpuSpec = gpuSpec;
    }

    public double getScreenSizeInch() {
        return screenSizeInch;
    }

    public void setScreenSizeInch(double screenSizeInch) {
        this.screenSizeInch = screenSizeInch;
    }
}
