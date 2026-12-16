package utils;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Unique test data, so tests never clash with each other (parallel runs, retries)
 * or with data that earlier runs left on the shared server.
 */
public final class TestDataUtils {

    private static final String LETTERS = "abcdefghijklmnopqrstuvwxyz";

    private TestDataUtils() {
    }

    /**
     * Short unique text: time in base 36 + 3 random letters, e.g. "mbx3k2q1abc".
     * Two threads in the same millisecond still get different values.
     */
    public static String uniqueSuffix() {
        StringBuilder sb = new StringBuilder(Long.toString(System.currentTimeMillis(), 36));
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (int i = 0; i < 3; i++) {
            sb.append(LETTERS.charAt(random.nextInt(LETTERS.length())));
        }
        return sb.toString();
    }

    /** Unique name with a readable prefix, e.g. "Auto" -> "Autombx3k2q1abc" (max ~15 chars) */
    public static String uniqueName(String prefix) {
        return prefix + uniqueSuffix();
    }

    /** Unique 10-digit Employee Id (the field allows max 10 characters), e.g. "9483920175" */
    public static String uniqueEmployeeId() {
        return "9" + String.format("%09d", ThreadLocalRandom.current().nextInt(1_000_000_000));
    }

    /** Unique e-mail address on the reserved example.com domain */
    public static String uniqueEmail(String prefix) {
        return prefix + "." + uniqueSuffix() + "@example.com";
    }
}
