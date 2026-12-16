public class Motherboard extends PCPart {

    public Motherboard() {
        super();
    }

    public Motherboard(int id, String name, String description, String condition,
            double sellingPrice, double costPrice, int stock, int tdpWatt) {
        super(id, name, description, condition, sellingPrice, costPrice, stock, tdpWatt);
    }

    @Override
    public String getPartType() {
        return "Motherboard";
    }
}
