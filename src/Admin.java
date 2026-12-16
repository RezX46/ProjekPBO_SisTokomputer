// Akun Admin pengelola toko SisTokomputer
public class Admin extends User {

    public Admin() {
        super();
    }

    public Admin(int id, String username, String password, String fullName) {
        super(id, username, password, fullName);
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }
}
