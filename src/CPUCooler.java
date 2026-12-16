public class CPUCooler extends PCPart {

    public CPUCooler() {
        super();
    }

    public CPUCooler(int id, String name, String description, String condition,
            double sellingPrice, double costPrice, int stock, int tdpWatt) {
        super(id, name, description, condition, sellingPrice, costPrice, stock, tdpWatt);
    }

    @Override
    public String getPartType() {
        return "CPU Cooler";
    }
}
