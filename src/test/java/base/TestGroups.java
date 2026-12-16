package base;

/**
 * TestNG group names. Every test is in REGRESSION; the most important
 * checks are also in SMOKE (fast check on every push).
 */
public final class TestGroups {

    public static final String SMOKE = "smoke";
    public static final String REGRESSION = "regression";

    private TestGroups() {
    }
}
