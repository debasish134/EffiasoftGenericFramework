package reusableComponents;

import io.appium.java_client.AppiumDriver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;

/**
 * The {@code DriverManager} class is responsible for managing WebDriver and AppiumDriver instances
 * in a thread-safe manner using {@link ThreadLocal}. It provides methods to set, get, and remove
 * instances of both {@link WebDriver} and {@link AppiumDriver} for parallel execution in different threads.
 * <p>
 * This class ensures that each thread has its own driver instance to avoid conflicts in parallel test execution.
 * </p>
 *
 * <p><b>Responsibilities:</b></p>
 * <ul>
 *   <li>Manage {@link WebDriver} and {@link AppiumDriver} instances in a thread-safe manner.</li>
 *   <li>Log information about the status of driver instances for troubleshooting and debugging.</li>
 *   <li>Provide cleanup methods to quit and remove driver instances after test execution.</li>
 * </ul>
 * 
 * @author Debasish
 * @version 1.0
 * @since 2025-01-01
 */
public class DriverManager  {

    /** Thread-local storage for WebDriver instances to support parallel execution. */
    private static ThreadLocal<WebDriver> webDriver = new ThreadLocal<>();

    /** Thread-local storage for AppiumDriver instances to support parallel execution. */
    private static ThreadLocal<AppiumDriver> mobileDriver = new ThreadLocal<>();
    
    /** Thread-local storage to set and get the platform type*/
    private static ThreadLocal<String> mobilePlatformType = new ThreadLocal<>();

    /** Logger instance for general logging. */
   // private static final Logger logger = LogManager.getLogger(DriverManager.class);
   

    /** Logger instance for error-level logging. */
   // private static final Logger errorLogger = LogManager.getLogger(IpathConstant.error);

    /** Stores the class name used in logging messages. */
    static String className = DriverManager.class.getName();

    // -------------------- WebDriver methods --------------------

    /**
     * Sets the {@link WebDriver} instance for the current thread.
     * <p>
     * This method ensures that each thread has its own WebDriver instance. If an instance is already set,
     * it throws an {@link IllegalStateException}.
     * </p>
     *
     * @param driverInstance The WebDriver instance to be set.
     * @throws IllegalStateException if the WebDriver instance is already set for the current thread.
     */
    public static void setWebDriver(WebDriver driverInstance) {
        if (webDriver.get() != null) {
            BaseTest.getLogger(DriverManager.class).info("WebDriver instance is already set for this thread.");
            throw new IllegalStateException("WebDriver instance is already set.");
        }
        webDriver.set(driverInstance);
        BaseTest.getLogger(DriverManager.class).info("WebDriver instance set for the current thread.");
    }

    /**
     * Retrieves the {@link WebDriver} instance for the current thread.
     * <p>
     * If the WebDriver instance is not set, it throws an {@link IllegalStateException}.
     * </p>
     *
     * @return The WebDriver instance for the current thread.
     * @throws IllegalStateException if the WebDriver instance is not set for the current thread.
     */
    public static WebDriver getWebDriver() {
        if (webDriver.get() == null) {
        	BaseTest.getErrorLogger().error(className + " WebDriver is not initialized.");
            throw new IllegalStateException("WebDriver instance is not set.");
        }
        BaseTest.getLogger(DriverManager.class).info("WebDriver instance fetched.");
        return webDriver.get();
    }

    /**
     * Removes the {@link WebDriver} instance for the current thread.
     * <p>
     * This method is called after test execution to ensure proper cleanup.
     * </p>
     */
    public static void removeWebDriver() {
        if (webDriver.get() != null) {
            webDriver.remove();
            BaseTest.getLogger(DriverManager.class).info("WebDriver instance removed.");
        }
    }

    // -------------------- AppiumDriver methods --------------------

    /**
     * Sets the {@link AppiumDriver} instance for the current thread.
     * <p>
     * This method ensures that each thread has its own AppiumDriver instance. If an instance is already set,
     * it throws an {@link IllegalStateException}.
     * </p>
     *
     * @param driverInstance The AppiumDriver instance to be set.
     * @throws IllegalStateException if the AppiumDriver instance is already set for the current thread.
     */
    public static void setMobileDriver(AppiumDriver driverInstance) {
        if (mobileDriver.get() != null) {
        	BaseTest.getLogger(DriverManager.class).info("AppiumDriver instance is already set for this thread.");
            throw new IllegalStateException("AppiumDriver instance is already set.");
        }
        mobileDriver.set(driverInstance);
        BaseTest.getLogger(DriverManager.class).info("AppiumDriver instance set for the current thread.");
    }

    /**
     * Retrieves the {@link AppiumDriver} instance for the current thread.
     * <p>
     * If the AppiumDriver instance is not set, it throws an {@link IllegalStateException}.
     * </p>
     *
     * @return The AppiumDriver instance for the current thread.
     * @throws IllegalStateException if the AppiumDriver instance is not set for the current thread.
     */
    public static AppiumDriver getMobileDriver() {
        if (mobileDriver.get() == null) {
        	BaseTest.getErrorLogger().error(className + " AppiumDriver is not initialized.");
            throw new IllegalStateException("AppiumDriver instance is not set.");
        }
        BaseTest.getLogger(DriverManager.class).info("AppiumDriver instance fetched.");
        return mobileDriver.get();
    }

    /**
     * Removes the {@link AppiumDriver} instance for the current thread.
     * <p>
     * This method is called after test execution to ensure proper cleanup.
     * </p>
     */
    public static void removeMobileDriver() {
        if (mobileDriver.get() != null) {
            mobileDriver.remove();
            BaseTest.getLogger(DriverManager.class).info("AppiumDriver instance removed.");
        }
    }
    
    
//-------------------------to set and get mobile platform type----------------------------------
    
    // Mobile platform type
    public static void setMobilePlatformType(String platformType) {
        mobilePlatformType.set(platformType);
        BaseTest.getLogger(DriverManager.class).info("Platform type set to: " + platformType);
    }
 
    public static String getMobilePlatformType() {
        return mobilePlatformType.get();
    }

    // -------------------- Common Cleanup --------------------

    /**
     * Quits and removes both the WebDriver and AppiumDriver instances for the current thread.
     * <p>
     * This method is typically called after test execution to ensure that all resources are
     * properly cleaned up and no browser or app session remains open.
     * </p>
     */
    public static void quitAllDrivers() {
        if (webDriver.get() != null) {
            webDriver.get().quit();
            webDriver.remove();
            BaseTest.getLogger(DriverManager.class).info("WebDriver quit and removed.");
        }
        if (mobileDriver.get() != null) {
            mobileDriver.get().quit();
            mobileDriver.remove();
            BaseTest.getLogger(DriverManager.class).info("AppiumDriver quit and removed.");
        }
    }
}
