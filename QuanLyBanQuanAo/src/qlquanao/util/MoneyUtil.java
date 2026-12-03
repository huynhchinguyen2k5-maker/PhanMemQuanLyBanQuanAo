package qlquanao.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class MoneyUtil {
    private static final DecimalFormat FORMATTER;

    static {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(new Locale("vi", "VN"));
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        FORMATTER = new DecimalFormat("#,###", symbols);
    }

    public static String formatVN(long amount) {
        return FORMATTER.format(amount) + " đ";
    }

    public static String formatNumber(long amount) {
        return FORMATTER.format(amount);
    }

    public static long parseMoney(String text) {
        if (text == null) return 0;
        String clean = text.replaceAll("[^0-9]", "");
        if (clean.isEmpty()) return 0;
        try {
            return Long.parseLong(clean);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
