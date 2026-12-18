import java.util.Locale;

public final class CurrencyFormatter {
    private CurrencyFormatter() {
    }

    public static String formatNumber(double amount) {
        return String.format(Locale.US, "%,.0f", amount);
    }

    public static String formatRupiah(double amount) {
        return "Rp " + formatNumber(amount);
    }
}
