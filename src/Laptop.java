public class Laptop extends Product {

    public Laptop() {
        super();
    }

    public Laptop(int id, String name, ProductCondition condition,
            double sellingPrice, double costPrice, int stock) {
        super(id, name, condition, sellingPrice, costPrice, stock);
    }

    @Override
    public String getCategory() {
        return "Laptop";
    }

    @Override
    public String getSpecSummary() {
        return name + " [" + condition.getLabel() + "]";
    }
}
