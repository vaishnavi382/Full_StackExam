package com.ps13.occasion.common;

import com.ps13.occasion.occasion.OccasionType;
import java.security.SecureRandom;
import java.text.Normalizer;
import java.util.Locale;

public final class SlugGenerator {

    private static final String ALPHANUMERIC = "abcdefghijklmnopqrstuvwxyz0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private SlugGenerator() {
    }

    public static String generateSlug(String recipientName, OccasionType occasionType) {
        String baseName = sanitize(recipientName);
        if (baseName.isEmpty()) {
            baseName = "special";
        }
        String typePart = occasionType == OccasionType.ANNIVERSARY ? "anniversary" : "birthday";
        String suffix = randomSuffix(4);
        return baseName + "-" + typePart + "-" + suffix;
    }

    private static String sanitize(String input) {
        if (input == null) {
            return "";
        }
        String normalized = Normalizer.normalize(input, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        String cleaned = normalized.toLowerCase(Locale.ENGLISH)
                .replaceAll("[^a-z0-9\\s-]", "")
                .trim()
                .replaceAll("[\\s-]+", "-");
        if (cleaned.length() > 40) {
            cleaned = cleaned.substring(0, 40).replaceAll("-$", "");
        }
        return cleaned;
    }

    private static String randomSuffix(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(ALPHANUMERIC.charAt(RANDOM.nextInt(ALPHANUMERIC.length())));
        }
        return sb.toString();
    }
}
