// class untuk semua komponen part PC
public class PCPart extends Product {
    private String partType;
    private int tdpWatt;

    public PCPart() {
        super();
        this.partType = "";
        this.tdpWatt = 0;
    }

    public PCPart(int id, String partType, String name, String description, String condition,
            double sellingPrice, double costPrice, int stock, int tdpWatt) {
        super(id, name, description, condition, sellingPrice, costPrice, stock);
        setPartType(partType);
        setTdpWatt(tdpWatt);
    }

    public String getPartType() { return this.partType; }
    public void setPartType(String partType) { this.partType = partType == null ? "" : partType.trim(); }
    public boolean isPSU() { return "PSU".equalsIgnoreCase(this.partType); }
    public int getTdpWatt() { return this.tdpWatt; }
    public void setTdpWatt(int tdpWatt) { this.tdpWatt = Math.max(0, tdpWatt); }

    @Override
    public String getCategory() { return "PC Part"; }

    @Override
    public String getDisplayCategory() { return "PC Part (" + this.partType + ")"; }

    @Override
    public String getSpecSummary() {
        String s = this.name + " [" + this.partType + "]";
        if (this.tdpWatt > 0) s += " | " + this.tdpWatt + "W";
        if (this.description != null && !this.description.isEmpty()) s += " | " + this.description;
        return s;
    }
}
