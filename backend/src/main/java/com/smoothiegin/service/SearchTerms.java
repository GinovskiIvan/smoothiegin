package com.smoothiegin.service;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Normalises user-typed search words so "berry" also finds "Mixed berries" and vice versa. */
public final class SearchTerms {

    private SearchTerms() {
    }

    public static List<String> split(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        return Arrays.stream(text.toLowerCase(Locale.ROOT).trim().split("\\s+"))
                .filter(term -> !term.isEmpty())
                .distinct()
                .toList();
    }

    public static String normalize(String term) {
        return term == null ? "" : term.toLowerCase(Locale.ROOT).trim().replaceAll("\\s+", " ");
    }

    /** The term plus simple English singular/plural forms of it. */
    public static Set<String> variants(String term) {
        String t = normalize(term);
        Set<String> variants = new LinkedHashSet<>();
        if (t.isEmpty()) {
            return variants;
        }
        variants.add(t);
        if (t.length() > 3 && t.endsWith("ies")) {
            variants.add(t.substring(0, t.length() - 3) + "y");
        } else if (t.length() > 3 && t.endsWith("s") && !t.endsWith("ss")) {
            variants.add(t.substring(0, t.length() - 1));
        } else if (t.length() > 2 && t.endsWith("y") && !isVowel(t.charAt(t.length() - 2))) {
            variants.add(t.substring(0, t.length() - 1) + "ies");
        }
        return variants;
    }

    /** A LIKE pattern matching the term anywhere, with LIKE wildcards escaped using '\'. */
    public static String containsPattern(String term) {
        String escaped = term.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        return "%" + escaped + "%";
    }

    private static boolean isVowel(char c) {
        return "aeiou".indexOf(c) >= 0;
    }
}
