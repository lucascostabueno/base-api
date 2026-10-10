package br.com.core.base.api.common.specification;

import lombok.NoArgsConstructor;

@NoArgsConstructor
public final class SpecUtils {

    private static final String LIKE_WILDCARD = "%";

    public static String containsIgnoreCase(String value) {
        if (value == null) return LIKE_WILDCARD;
        return LIKE_WILDCARD + value.toLowerCase() + LIKE_WILDCARD;
    }

    public static String contains(String value) {
        if (value == null) return LIKE_WILDCARD;
        return LIKE_WILDCARD + value + LIKE_WILDCARD;
    }

    public static String startsWithIgnoreCase(String value) {
        if (value == null) return LIKE_WILDCARD;
        return value.toLowerCase() + LIKE_WILDCARD;
    }

    public static String startsWith(String value) {
        if (value == null) return LIKE_WILDCARD;
        return value + LIKE_WILDCARD;
    }

    public static String endsWithIgnoreCase(String value) {
        if (value == null) return LIKE_WILDCARD;
        return LIKE_WILDCARD + value.toLowerCase();
    }

    public static String endsWith(String value) {
        if (value == null) return LIKE_WILDCARD;
        return LIKE_WILDCARD + value;
    }

    public static String sanitizeDocument(String value) {
        if (value == null) return null;
        return value.replaceAll("\\D", "");
    }
}