public class PSU extends PCPart {

    public PSU() {
        super();
    }

    public PSU(int id, String name, String description, String condition,
            double sellingPrice, double costPrice, int stock, int wattage) {
        super(id, name, description, condition, sellingPrice, costPrice, stock, wattage);
    }

    @Override
    public String getPartType() {
        return "PSU";
    }

    public int getWattage() {
        return this.tdpWatt;
    }

    public void setWattage(int wattage) {
        setTdpWatt(wattage);
    }
}
