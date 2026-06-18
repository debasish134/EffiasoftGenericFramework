package appiumComponents;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.ios.IOSDriver;
import reusableComponents.BaseTest;
import reusableComponents.DriverManager;
import reusableComponents.IpathConstant;
import reusableComponents.PropertyFileUtility;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;

/**
 * The {@code DriverSetup} class is responsible for initializing and managing the Appium driver
 * for Android and iOS platforms. It supports capability configuration, driver creation,
 * cleanup, and emulator management.
 *
 * <p><strong>Responsibilities:</strong></p>
 * <ul>
 *   <li>Read configuration values such as Appium server URL</li>
 *   <li>Initialize drivers for Android or iOS platforms</li>
 *   <li>Set and retrieve driver instances via {@link DriverManager}</li>
 *   <li>Stop emulators and close drivers after execution</li>
 * </ul>
 *
 * <p>This class works in conjunction with {@link CapabilityProvider}, {@link PropertyFileUtility},
 * and {@link DriverManager}.</p>
 *
 * @author Debasish
 * @version 1.0
 */
public class DriverSetup {

//    private static final Logger logger = LogManager.getLogger(DriverSetup.class);
//    private static final Logger errorLogger = LogManager.getLogger(IpathConstant.error);
    private static AppiumDriver driver;
    private final PropertyFileUtility putil = new PropertyFileUtility();
    private final CapabilityProvider capabilityProvider = new CapabilityProvider();

    /**
     * Returns the current AppiumDriver instance stored in {@link DriverManager}.
     *
     * @return The AppiumDriver instance associated with the current thread
     */
    public static AppiumDriver getDriver() {
        return driver;
    }

    /**
     * Closes and quits the current Appium driver instance if initialized.
     * <p>
     * This method also removes the driver from {@link DriverManager} and stops
     * the emulator if it was launched.
     * </p>
     */
    public static void closeDriver() {
        AppiumDriver driver = DriverManager.getMobileDriver();
        if (driver != null) {
            driver.quit();
            DriverManager.removeMobileDriver();
            BaseTest.getLogger(DriverSetup.class).info("Appium driver closed successfully.");

            // Stop emulator if needed
            stopEmulatorIfNeeded();
        }
    }

    /**
     * Stops the Android emulator if it was started manually for the session.
     * <p>
     * Uses ADB command-line interface to kill the emulator process.
     * </p>
     */
    private static void stopEmulatorIfNeeded() {
        try {
        	BaseTest.getLogger(DriverSetup.class).info("Stopping Emulator...");
            Runtime.getRuntime().exec("adb -s emulator-5554 emu kill");
            BaseTest.getLogger(DriverSetup.class).info("Emulator stopped successfully.");
        } catch (IOException e) {
            BaseTest.getErrorLogger().error("Failed to stop emulator.", e);
        }
    }

    /**
     * Initializes the Appium driver based on the given platform and device details.
     *
     * <p>This method reads the Appium server URL from the properties file and configures the
     * necessary capabilities using {@link CapabilityProvider} for either Android or iOS platform.</p>
     *
     * <p>The driver is stored in a thread-safe way using {@link DriverManager#setMobileDriver(AppiumDriver)}.</p>
     *
     * @param platform       The mobile platform ("android" or "ios")
     * @param udidFromXml    The device UDID from test configuration
     * @param emulatorname   The name of the emulator if being used
     * @return Initialized {@link AppiumDriver} instance
     * @throws RuntimeException if the platform is unsupported or driver setup fails
     */
    public AppiumDriver initializeDriver(String platform,String udidFromXml,String emulatorname) {
        String serverURL = putil.getPropertyFileData("appiumServerURL", IpathConstant.propertyFIlepath);
 
        try {
            switch (platform.toLowerCase().trim()) {
                case "android":
                	BaseTest.getLogger(DriverSetup.class).info("Initializing Android Driver...");
                    driver = new AndroidDriver(new URL(serverURL), capabilityProvider.getAndroidOptions(udidFromXml,emulatorname));
                    break;
 
                case "ios":
                	BaseTest.getLogger(DriverSetup.class).info("Initializing iOS Driver...");
                    driver = new IOSDriver(new URL(serverURL), capabilityProvider.getIOSOptions(udidFromXml,emulatorname));
                    break;
 
                default:
                    BaseTest.getErrorLogger().error("Invalid platform: " + platform);
                    throw new IllegalArgumentException("Unsupported platform: " + platform);
            }
 
            BaseTest.getLogger(DriverSetup.class).info(platform + " driver initialized successfully.");
            return driver;
 
        } catch (MalformedURLException e) {
        	BaseTest.getErrorLogger().error("Malformed Appium Server URL: " + serverURL, e);
            throw new RuntimeException("Failed to initialize Appium driver due to malformed URL", e);
        } catch (Exception e) {
        	BaseTest.getErrorLogger().error("Exception during driver initialization", e);
            throw new RuntimeException("Driver setup failed", e);
        }
    }
}
