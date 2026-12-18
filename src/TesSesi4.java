// Program uji coba alur transaksi end-to-end lewat StoreService
public class TesSesi4 {
    public static void main(String[] args) {
        StoreService service = new StoreService();
        OrderDAO orderDAO = new OrderDAO();
        VoucherDAO voucherDAO = new VoucherDAO();

        User user = service.login("budi", "budi123");
        if (!(user instanceof Customer)) {
            System.out.println("Login gagal: " + service.getErrorMessage());
            return;
        }
        Customer budi = (Customer) user;
        service.topUp(budi, 5000000);
        System.out.println("Saldo Budi setelah top-up: " + CurrencyFormatter.formatRupiah(budi.getBalance()));

        // checkout: Ryzen 5 7600 (id 10) + mouse (id 7), jasa rakit, voucher HEMAT10
        CustomerOrder order = new CustomerOrder(budi.getId(), true, "tes sesi 4");
        order.addItem(new OrderItem(10, "", 1, 0));
        order.addItem(new OrderItem(7, "", 1, 0));
        Voucher voucher = voucherDAO.findByCode("HEMAT10");

        if (!service.checkoutOrder(budi, order, voucher)) {
            System.out.println("Checkout gagal: " + service.getErrorMessage());
            return;
        }
        System.out.println("Checkout berhasil: " + order);

        String result = service.acceptOrder(order.getId());
        System.out.println("Admin terima pesanan: " + result);
        CustomerOrder savedOrder = orderDAO.findById(order.getId());
        if (savedOrder != null) {
            System.out.println(savedOrder.generateSimpleReceipt());
        }

        // restock 3 unit Ryzen 5 7600 (id 10, kondisi BARU) langsung dari supplier
        if (service.restockFromSupplier(10, 3)) {
            System.out.println("Restock: berhasil");
        } else {
            System.out.println("Restock: " + service.getErrorMessage());
        }

        System.out.println("Kas toko   : " + CurrencyFormatter.formatRupiah(service.getStoreCashBalance()));
        System.out.println("Pemasukan  : " + CurrencyFormatter.formatRupiah(service.getTotalIncome()));
        System.out.println("Pengeluaran: " + CurrencyFormatter.formatRupiah(service.getTotalExpense()));
        System.out.println("Laba bersih: " + CurrencyFormatter.formatRupiah(service.getNetProfit()));
    }
}
