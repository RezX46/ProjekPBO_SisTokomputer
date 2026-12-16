// class induk abstrak untuk seluruh akun
public abstract class User {
    protected int id;
    protected String username;
    protected String password;
    protected String fullName;

    public User() {
        this.id = 0;
        this.username = "";
        this.password = "";
        this.fullName = "";
    }

    public User(int id, String username, String password, String fullName) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
    }

    public abstract String getRole();

    public int getId() {
        return this.id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return this.username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return this.password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFullName() {
        return this.fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    @Override
    public String toString() {
        return this.fullName + " (" + this.username + " - " + getRole() + ")";
    }
}
