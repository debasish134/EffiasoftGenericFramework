package appiumComponents;

import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.options.XCUITestOptions;
import reusableComponents.BaseTest;
import reusableComponents.IpathConstant;
import reusableComponents.PropertyFileUtility;

import java.time.Duration;


/**
 * The {@code CapabilityProvider} class is responsible for configuring and providing
 * platform-specific capabilities required to initialize Appium drivers for Android and iOS devices.
 * <p>
 * It reads configuration values such as UDID, emulator name, app package, app activity,
 * and device unlock credentials from a properties file using {@link PropertyFileUtility}.
 * </p>
 *
 * <p><b>Responsibilities:</b></p>
 * <ul>
 *   <li>Reading mobile capability values from a property file.</li>
 *   <li>Providing ready-to-use {@link UiAutomator2Options} for Android.</li>
 *   <li>Providing ready-to-use {@link XCUITestOptions} for iOS.</li>
 *   <li>Customizing options for real device and emulator separately.</li>
 * </ul>
 *
 * @author Debasish
 * @version 1.0
 * @since 2025-01-01
 */
public class CapabilityProvider {

    /** Logger instance for logging information and debugging messages. */
   // private static final Logger logger = LogManager.getLogger(CapabilityProvider.class);

    /** Utility class for reading data from the property file. */
    PropertyFileUtility putil = new PropertyFileUtility();

    /**
     * Provides Android-specific Appium options based on whether the test is running
     * on a real device or an emulator.
     *
     * @param udidFromXml       The UDID of the real Android device passed from testng.xml (can be null).
     * @param emulatorName      The name of the Android emulator (used when UDID is null).
     * @return                  A configured {@link UiAutomator2Options} instance for Android.
     */
    public UiAutomator2Options getAndroidOptions(String udidFromXml, String emulatorName) {
        String appPackage = putil.getPropertyFileData("androidApppackage", IpathConstant.propertyFIlepath);
        String appActivity = putil.getPropertyFileData("androidAppActivity", IpathConstant.propertyFIlepath);
        String pin = putil.getPropertyFileData("pin", IpathConstant.propertyFIlepath);
        String password = putil.getPropertyFileData("password", IpathConstant.propertyFIlepath);

        if (udidFromXml == null || udidFromXml.trim().isEmpty()) {
        	BaseTest.getLogger(CapabilityProvider.class).info("No UDID specified in testng.xml. Using Emulator: " + emulatorName);
            return new UiAutomator2Options()
                    .setAvd(emulatorName)
                    .setAvdReadyTimeout(Duration.ofSeconds(60))
                    .setAvdLaunchTimeout(Duration.ofSeconds(120))
                    .setAppPackage(appPackage)
                    .setAppActivity(appActivity)
                    .setNewCommandTimeout(Duration.ofSeconds(2000));
        } else {
        	BaseTest.getLogger(CapabilityProvider.class).info("Using real Android device with UDID from testng.xml: " + udidFromXml);
            return new UiAutomator2Options()
                    .setUdid(udidFromXml)
                    .setUnlockType(pin)
                    .setUnlockKey(password)
                    .setAppPackage(appPackage)
                    .setAppActivity(appActivity)
                    .setNoReset(true)
                    .setNewCommandTimeout(Duration.ofSeconds(2000));
        }
    }

    /**
     * Provides iOS-specific Appium options.
     * <p>
     * Currently configured with a static bundle ID and command timeout.
     * </p>
     *
     * @return A configured {@link XCUITestOptions} instance for iOS.
     */
    

    public XCUITestOptions getIOSOptions(String udidFromXml, String simulatorName) {
        String bundleId = putil.getPropertyFileData("iOSBundleId", IpathConstant.propertyFIlepath);
        String appPath = putil.getPropertyFileData("iOSAppPath", IpathConstant.propertyFIlepath);

        if (udidFromXml == null || udidFromXml.trim().isEmpty()) {
            BaseTest.getLogger(CapabilityProvider.class).info("No UDID specified in testng.xml. Using Simulator: " + simulatorName);

            return new XCUITestOptions()
                    .setDeviceName(simulatorName)
                   .setPlatformVersion("18.3") // or dynamically fetch from properties
                    .setApp(appPath)
                    .setNewCommandTimeout(Duration.ofSeconds(100))
                    .setNoReset(true);
        } else {
            BaseTest.getLogger(CapabilityProvider.class).info("Using real iOS device with UDID from testng.xml: " + udidFromXml);

            XCUITestOptions options = new XCUITestOptions()
                    .setUdid(udidFromXml)
                    .setPlatformVersion("18.3.1")
                    .setBundleId(bundleId)
                    .setNoReset(true)
                    .setFullReset(false)                    
                    .setNewCommandTimeout(Duration.ofSeconds(2000)); 
            
            options.setCapability("automationName", "XCUITest");
            options.setCapability("xcodeOrgId", "9PR24ZAD65");      // ✅ From your Apple Dev team
            options.setCapability("xcodeSigningId", "iPhone Developer");
            options.setCapability("wdaLocalPort", 8100);
            options.setCapability("useNewWDA", true);
            //options.setCapability("clearSystemFiles", false);
           // options.setCapability("useNewWDA", false);              // ✅ Prevents re-installing WDA
            options.setCapability("shouldReuseWebDriverAgent", true); // ✅ Speeds up runs
            options.setCapability("showXcodeLog", true);
            options.setCapability("updatedWDABundleId", "com.effiasoft.wda.runner123"); // ✅ Signed WDA ID
            

    
            
            
            
       
            return options;
            
        }
    }

}
