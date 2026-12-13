public class Laptop extends Product {

    public Laptop() {
        super();
    }

    public Laptop(int id, String name, String description, String condition,
            double sellingPrice, double costPrice, int stock) {
        super(id, name, description, condition, sellingPrice, costPrice, stock);
    }

    @Override
    public String getCategory() {
        return "Laptop";
    }
}
