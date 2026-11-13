package br.com.core.base.api.common.specification;

import java.util.Locale;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SpecUtils {

    public static final char LIKE_ESCAPE_CHAR = '\\';
    private static final String LIKE_WILDCARD = "%";

    public static String containsIgnoreCase(String value) {
        if (value == null) return LIKE_WILDCARD;
        return LIKE_WILDCARD + escapeLike(value.toLowerCase(Locale.ROOT)) + LIKE_WILDCARD;
    }

    public static String contains(String value) {
        if (value == null) return LIKE_WILDCARD;
        return LIKE_WILDCARD + escapeLike(value) + LIKE_WILDCARD;
    }

    public static String startsWithIgnoreCase(String value) {
        if (value == null) return LIKE_WILDCARD;
        return escapeLike(value.toLowerCase(Locale.ROOT)) + LIKE_WILDCARD;
    }

    public static String startsWith(String value) {
        if (value == null) return LIKE_WILDCARD;
        return escapeLike(value) + LIKE_WILDCARD;
    }

    public static String endsWithIgnoreCase(String value) {
        if (value == null) return LIKE_WILDCARD;
        return LIKE_WILDCARD + escapeLike(value.toLowerCase(Locale.ROOT));
    }

    public static String endsWith(String value) {
        if (value == null) return LIKE_WILDCARD;
        return LIKE_WILDCARD + escapeLike(value);
    }

    public static String sanitizeDocument(String value) {
        if (value == null) return null;
        return value.replaceAll("\\D", "");
    }

    private static String escapeLike(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
