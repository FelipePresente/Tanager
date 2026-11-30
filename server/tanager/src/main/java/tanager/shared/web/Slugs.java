package tanager.shared.web;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

public final class Slugs {

    private static final Pattern NON_ALPHANUMERIC = Pattern.compile("[^a-z0-9]+");
    private static final Pattern EDGE_DASHES = Pattern.compile("(^-+)|(-+$)");
    private static final int MAX_LENGTH = 120;

    private Slugs() {
    }

    public static String of(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }

        String withoutAccents = Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);

        String slug = NON_ALPHANUMERIC.matcher(withoutAccents).replaceAll("-");

        slug = EDGE_DASHES.matcher(slug).replaceAll("");

        if (slug.length() > MAX_LENGTH) {
            slug = slug.substring(0, MAX_LENGTH);
        }

        return slug;
    }

    public static String uniqueOf(String value, String suffix) {
        String base = of(value);

        if (base.isEmpty()) {
            base = "item";
        }

        return suffix == null || suffix.isBlank() ? base : base + "-" + suffix;
    }
}
