package reusableComponents;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * The {@code RetryAnalyser} class implements the {@link IRetryAnalyzer} interface
 * to provide functionality for retrying failed tests a specified number of times.
 * It helps improve test stability by re-running tests that fail due to transient issues.
 * The retry count can be configured globally for the entire framework.
 * 
 * <p>This class allows customization of the retry logic:</p>
 * <ul>
 *   <li>{@code retry(ITestResult result)} - Determines if a test should be retried upon failure.</li>
 *   <li>{@code setRetryCount(int retryCount)} - Configures the maximum retry count for failed tests.</li>
 * </ul>
 * 
 * <p>The default retry count is set to 3 retries. This can be modified by calling
 * {@link #setRetryCount(int)} before test execution.</p>
 * 
 * @author Debasish
 * @version 1.0
 */
public class RetryAnalyser implements IRetryAnalyzer {
    private int count = 0;
    private static int retry_count = 3; // Default retry count

    /**
     * This method is invoked by TestNG to determine whether the failed test
     * should be retried.
     *
     * @param result the result of the test that just ran
     * @return {@code true} if the test should be retried, {@code false} otherwise
     */
    @Override
    public boolean retry(ITestResult result) {
        if (count < retry_count) {
            count++;
            return true;
        }
        return false;
    }

    /**
     * Sets the maximum number of retries for failed tests globally.
     *
     * @param retryCount the maximum retry count; must be zero or positive
     * @throws IllegalArgumentException if {@code retryCount} is negative
     */
    public static void setRetryCount(int retryCount) {
        if (retryCount < 0) {
            throw new IllegalArgumentException("Retry count cannot be negative");
        }
        retry_count = retryCount;
    }
}
