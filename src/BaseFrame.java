import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

// Superclass abstrak untuk dashboard GUI (AdminFrame & CustomerFrame)
public abstract class BaseFrame extends JFrame {
    protected static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
    protected static final DateTimeFormatter FULL_FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
    protected static final String[] CATEGORY_FILTERS = {
            "Semua", "Laptop", "PC Pre-built", "Peripheral", "PC Part (Semua)",
            "CPU", "Motherboard", "CPU Cooler", "RAM", "GPU", "Storage", "PSU", "Casing"
    };

    protected StoreService service = new StoreService();
    protected ProductDAO productDAO = new ProductDAO();
    protected OrderDAO orderDAO = new OrderDAO();
    protected UserDAO userDAO = new UserDAO();
    protected VoucherDAO voucherDAO = new VoucherDAO();
    protected AutoSyncThread autoSyncThread = null;

    protected BaseFrame(String title) {
        setTitle(title);
        setIconImage(new ImageIcon("src/logo.png").getImage());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1020, 620);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(5, 5));
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) { stopThreads(); }
        });
    }

    protected JPanel buildFilterBar(JTextField searchField, JComboBox<String> catCombo,
            JComboBox<String> condCombo, Runnable onFilter) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        JButton searchBtn = new JButton("Cari");
        searchField.addActionListener(e -> onFilter.run());
        searchBtn.addActionListener(e -> onFilter.run());
        catCombo.addActionListener(e -> onFilter.run());
        condCombo.addActionListener(e -> onFilter.run());
        panel.add(new JLabel("Cari:"));
        panel.add(searchField);
        panel.add(searchBtn);
        panel.add(new JLabel("Kategori/Part:"));
        panel.add(catCombo);
        panel.add(new JLabel("Kondisi:"));
        panel.add(condCombo);
        return panel;
    }

    protected DefaultTableModel createTableModel(String[] cols) {
        return new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
    }

    protected void setColumnWidths(JTable table, int... widths) {
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    protected <T> T getSelected(JTable table, List<T> list, String emptyMsg) {
        int row = table.getSelectedRow();
        if (row < 0 || row >= list.size()) {
            if (emptyMsg != null) JOptionPane.showMessageDialog(this, emptyMsg);
            return null;
        }
        return list.get(row);
    }

    protected void addFormRow(JPanel form, String label, JComponent field) {
        form.add(new JLabel(label));
        form.add(field);
    }

    protected void showTextDialog(String title, String content) {
        JTextArea area = new JTextArea(content, 16, 40);
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JOptionPane.showMessageDialog(this, new JScrollPane(area), title, JOptionPane.PLAIN_MESSAGE);
    }

    protected String formatDate(LocalDateTime dt) { return formatDate(dt, DATE_FMT); }

    protected String formatDate(LocalDateTime dt, DateTimeFormatter fmt) {
        return dt == null ? "-" : dt.format(fmt);
    }

    protected void restoreSelection(JTable table, int selectedRow) {
        if (selectedRow >= 0 && selectedRow < table.getRowCount()) {
            table.setRowSelectionInterval(selectedRow, selectedRow);
        }
    }

    protected void stopThreads() {
        if (this.autoSyncThread != null) this.autoSyncThread.stopSync();
    }

    protected void doLogout() {
        stopThreads();
        dispose();
        new LoginFrame().setVisible(true);
    }
}
