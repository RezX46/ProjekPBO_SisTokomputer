// Thread background untuk auto-sync data dari database secara berkala
public class AutoSyncThread extends Thread {
    private int intervalMs;
    private Runnable syncTask;
    private volatile boolean running;

    public AutoSyncThread(int intervalMs, Runnable syncTask) {
        super("AutoSyncThread");
        if (intervalMs < 1000) {
            this.intervalMs = 1000;
        } else {
            this.intervalMs = intervalMs;
        }
        this.syncTask = syncTask;
        this.running = true;
        setDaemon(true);
    }

    @Override
    public void run() {
        while (this.running) {
            try {
                Thread.sleep(this.intervalMs);
                if (!this.running) {
                    break;
                }
                if (this.syncTask != null) {
                    this.syncTask.run();
                }
            } catch (InterruptedException e) {
                break;
            } catch (Exception ignored) {
            }
        }
    }

    public void stopSync() {
        this.running = false;
        interrupt();
    }
}
