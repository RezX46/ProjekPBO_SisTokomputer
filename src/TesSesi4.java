import java.util.List;

// mencoba alur Sesi 4 end-to-end (butuh database sudah di-import dari database.sql)
// boleh dihapus kalau GUI sudah jadi
public class TesSesi4 {
    public static void main(String[] args) {
        StoreService service = new StoreService();
        ProductDAO productDAO = new ProductDAO();
        OrderDAO orderDAO = new OrderDAO();

        User user = service.login("budi", "budi123");
        if (!(user instanceof Customer)) {
            System.out.println("Login gagal: " + service.getErrorMessage());
            return;
        }
        Customer budi = (Customer) user;
        service.topUp(budi, 5000000);
        System.out.println("Saldo Budi setelah top-up: Rp" + String.format("%,.0f", budi.getBalance()));

        // checkout: Ryzen 5 7600 (id 10) + mouse (id 7), jasa rakit, voucher HEMAT10
        CustomerOrder order = new CustomerOrder(budi.getId(), true, "tes sesi 4");
        order.addItem(new OrderItem(10, "", 1, 0));
        order.addItem(new OrderItem(7, "", 1, 0));
        Voucher voucher = new VoucherDAO().findByCode("HEMAT10");
        if (!service.checkoutOrder(budi, order, voucher)) {
            System.out.println("Checkout gagal: " + service.getErrorMessage());
            return;
        }
        System.out.println("Checkout berhasil: " + order);

        String result = service.acceptOrder(order.getId());
        System.out.println("Admin terima pesanan: " + result);
        System.out.println(orderDAO.findById(order.getId()).generateSimpleReceipt());

        // restock 3 unit Ryzen 5 7600 (id 10, kondisi BARU) langsung dari supplier pakai harga modal
        System.out.println("Restock: " + (service.restockFromSupplier(10, 3) ? "berhasil" : service.getErrorMessage()));

        System.out.println("Kas toko  : Rp" + String.format("%,.0f", service.getStoreCashBalance()));
        System.out.println("Pemasukan : Rp" + String.format("%,.0f", service.getTotalIncome()));
        System.out.println("Pengeluaran: Rp" + String.format("%,.0f", service.getTotalExpense()));
        System.out.println("Laba bersih: Rp" + String.format("%,.0f", service.getNetProfit()));

        List<Product> products = productDAO.findAll();
        System.out.println("Jumlah produk aktif: " + products.size());
    }
}
