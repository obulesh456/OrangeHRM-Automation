package listeners;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;
import utils.ConfigReader;
import utils.LoggerUtils;

/**
 * Re-runs a failed test up to "retry.count" times (from config, or -Dretry.count=N).
 * Applied to every test by RetryTransformer, so tests do not need retryAnalyzer=...
 * TestNG creates one analyzer per test method (and per data-provider row),
 * so the counter is per test.
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private final int maxRetries = Integer.parseInt(ConfigReader.getProperty("retry.count", "0"));
    private int attempt = 0;

    @Override
    public synchronized boolean retry(ITestResult result) {
        if (attempt < maxRetries) {
            attempt++;
            LoggerUtils.warn("Retrying " + result.getMethod().getMethodName()
                    + " (retry " + attempt + " of " + maxRetries + ") because: "
                    + (result.getThrowable() == null ? "unknown" : result.getThrowable().getMessage()));
            return true;
        }
        return false;
    }
}
