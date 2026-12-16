// class induk abstrak untuk semua part PC
public abstract class PCPart extends Product {
    protected int tdpWatt;

    public PCPart() {
        super();
        this.tdpWatt = 0;
    }

    public PCPart(int id, String name, String description, String condition,
            double sellingPrice, double costPrice, int stock, int tdpWatt) {
        super(id, name, description, condition, sellingPrice, costPrice, stock);
        if (tdpWatt < 0) {
            this.tdpWatt = 0;
        } else {
            this.tdpWatt = tdpWatt;
        }
    }

    public abstract String getPartType();

    @Override
    public String getCategory() {
        return "PC Part";
    }

    @Override
    public String getDisplayCategory() {
        return "PC Part (" + getPartType() + ")";
    }

    @Override
    public String getSpecSummary() {
        String summary = this.name + " [" + getPartType() + "]";
        if (this.tdpWatt > 0) {
            summary = summary + " | " + this.tdpWatt + "W";
        }
        if (this.description != null && !this.description.isEmpty()) {
            summary = summary + " | " + this.description;
        }
        return summary;
    }

    public int getTdpWatt() {
        return this.tdpWatt;
    }

    public void setTdpWatt(int tdpWatt) {
        if (tdpWatt < 0) {
            this.tdpWatt = 0;
        } else {
            this.tdpWatt = tdpWatt;
        }
    }
}
