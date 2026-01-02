package core;

public final class MoneyUtils {
    private MoneyUtils() {}

    public static long parseEgpToLong(String raw) {
        if (raw == null) return 0;

        String cleaned = raw
                .replace('\u00A0', ' ')   // NBSP between EGP and number
                .replace("EGP", "")
                .replace("ج.م", "")
                .replace(",", "")
                .replace("٫", ".")
                .replaceAll("[^0-9.]", "")
                .trim();

        if (cleaned.isEmpty()) return 0;

        int dot = cleaned.indexOf('.');
        if (dot > 0) cleaned = cleaned.substring(0, dot);

        return Long.parseLong(cleaned);
    }

}
