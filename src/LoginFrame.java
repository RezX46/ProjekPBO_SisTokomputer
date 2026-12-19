import java.awt.*;
import javax.swing.*;

// Halaman Login 
public class LoginFrame extends JFrame {
    private StoreService storeService;
    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginFrame() {
        this.storeService = new StoreService();
        this.usernameField = new JTextField(15);
        this.passwordField = new JPasswordField(15);

        setTitle("Login - SisTokomputer");
        ImageIcon logoIcon = new ImageIcon("src/logo.png");
        setIconImage(logoIcon.getImage());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(350, 285);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel header = new JPanel(new BorderLayout(0, 6));
        header.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        Image scaledLogo = logoIcon.getImage().getScaledInstance(72, 72, Image.SCALE_SMOOTH);
        header.add(new JLabel(new ImageIcon(scaledLogo)), BorderLayout.CENTER);
        JLabel title = new JLabel("SisTokomputer", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        header.add(title, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        form.add(new JLabel("Username:"));
        form.add(this.usernameField);
        form.add(new JLabel("Password:"));
        form.add(this.passwordField);
        add(form, BorderLayout.CENTER);

        JButton loginBtn = new JButton("Masuk");
        loginBtn.addActionListener(e -> doLogin());
        getRootPane().setDefaultButton(loginBtn);

        JButton registerBtn = new JButton("Daftar Customer");
        registerBtn.addActionListener(e -> openRegisterDialog());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        btnPanel.add(loginBtn);
        btnPanel.add(registerBtn);
        add(btnPanel, BorderLayout.SOUTH);
    }

    private void doLogin() {
        User user = this.storeService.login(this.usernameField.getText(), new String(this.passwordField.getPassword()));
        if (user == null) {
            JOptionPane.showMessageDialog(this, this.storeService.getErrorMessage(), "Login Gagal",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        dispose();
        if (user instanceof Admin) {
            new AdminFrame((Admin) user).setVisible(true);
        } else if (user instanceof Customer) {
            new CustomerFrame((Customer) user).setVisible(true);
        }
    }

    private void openRegisterDialog() {
        JTextField nameField = new JTextField();
        JTextField userField = new JTextField();
        JPasswordField passField = new JPasswordField();

        JPanel form = new JPanel(new GridLayout(3, 2, 6, 6));
        form.add(new JLabel("Nama Lengkap:"));
        form.add(nameField);
        form.add(new JLabel("Username:"));
        form.add(userField);
        form.add(new JLabel("Password:"));
        form.add(passField);

        int res = JOptionPane.showConfirmDialog(this, form, "Daftar Customer", JOptionPane.OK_CANCEL_OPTION);
        if (res != JOptionPane.OK_OPTION) {
            return;
        }
        if (this.storeService.register(userField.getText(), new String(passField.getPassword()), nameField.getText())) {
            JOptionPane.showMessageDialog(this, "Pendaftaran berhasil! Silakan masuk.");
            this.usernameField.setText(userField.getText().trim());
            this.passwordField.setText("");
        } else {
            JOptionPane.showMessageDialog(this, this.storeService.getErrorMessage(), "Gagal Daftar",
                    JOptionPane.WARNING_MESSAGE);
        }
    }
}
