// Akun pembeli (Customer)
public class Customer extends User {
    private double balance;

    public Customer() {
        super();
        this.balance = 0;
    }

    public Customer(int id, String username, String password, String fullName, double balance) {
        super(id, username, password, fullName);
        if (balance < 0) {
            this.balance = 0;
        } else {
            this.balance = balance;
        }
    }

    @Override
    public String getRole() {
        return "CUSTOMER";
    }

    public double getBalance() {
        return this.balance;
    }

    public void setBalance(double balance) {
        if (balance < 0) {
            this.balance = 0;
        } else {
            this.balance = balance;
        }
    }

    public boolean topUp(double amount) {
        if (amount <= 0) {
            return false;
        }
        this.balance = this.balance + amount;
        return true;
    }

    public boolean deductBalance(double amount) {
        if (amount <= 0 || amount > this.balance) {
            return false;
        }
        this.balance = this.balance - amount;
        return true;
    }

    public void refundBalance(double amount) {
        if (amount > 0) {
            this.balance = this.balance + amount;
        }
    }
}
