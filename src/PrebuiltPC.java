public class PrebuiltPC extends Product {

    public PrebuiltPC() {
        super();
    }

    public PrebuiltPC(int id, String name, String description, String condition,
            double sellingPrice, double costPrice, int stock) {
        super(id, name, description, condition, sellingPrice, costPrice, stock);
    }

    @Override
    public String getCategory() {
        return "PC Pre-built";
    }
}
