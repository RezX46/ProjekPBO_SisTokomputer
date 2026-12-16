import javax.swing.SwingUtilities;

// Thread background untuk mengecek dan menonaktifkan voucher habis waktu tiap 1 detik
public class VoucherTimerThread extends Thread {
    private VoucherDAO voucherDAO;
    private Runnable onTickUi;
    private volatile boolean running;

    public VoucherTimerThread(Runnable onTickUi) {
        super("VoucherTimerThread");
        this.voucherDAO = new VoucherDAO();
        this.onTickUi = onTickUi;
        this.running = true;
        setDaemon(true);
    }

    @Override
    public void run() {
        while (this.running) {
            try {
                this.voucherDAO.deactivateExpired();
                if (this.onTickUi != null && this.running) {
                    SwingUtilities.invokeLater(this.onTickUi);
                }
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                break;
            } catch (Exception ignored) {
            }
        }
    }

    public void stopTimer() {
        this.running = false;
        interrupt();
    }
}
