// untuk mencoba koneksi dan DAO, boleh dihapus kalau GUI sudah jadi
public class TesDatabase {
    public static void main(String[] args) {
        UserDAO userDAO = new UserDAO();
        User user = userDAO.login("admin", "admin123");
        if (user == null) {
            System.out.println("Gagal login: " + userDAO.getErrorMessage());
            return;
        }
        System.out.println("Login berhasil: " + user);

        ProductDAO productDAO = new ProductDAO();
        Laptop laptop = new Laptop(0, "Laptop Gaming RTX 4060", ProductCondition.BARU,
                15000000, 13000000, 5, 12,
                "i7", "16GB", "SSD 512GB", "RTX 4060", 15.6);

        if (!productDAO.insert(laptop)) {
            System.out.println("Gagal insert: " + productDAO.getErrorMessage());
            return;
        }
        laptop.setStock(10);
        System.out.println("Update: " + productDAO.update(laptop));

        for (Product p : productDAO.findAll()) {
            System.out.println(p + " | stok " + p.getStock() + " | " + p.getSpecSummary());
        }
        System.out.println("Hapus: " + productDAO.delete(laptop.getId()));
    }
}
