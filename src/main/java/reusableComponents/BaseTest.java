package reusableComponents;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import seleniumComponents.SeleniumDriverSetup;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.ThreadContext;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.*;

import appiumComponents.AppiumServermanager;
import appiumComponents.DriverSetup;
import appiumComponents.ScreenRecorderUtility;

import java.io.File;
import java.util.Locale;
import java.util.TimeZone;

/**
 * BaseTest class sets up and tears down the environment for both Web and Mobile automation.
 * It handles driver initialization, logging setup, locale/timezone configuration,
 * and manages the ThreadContext for logs.
 */
public class BaseTest {

    /** Logger for info/debug level logs */
   // private Logger logger;

    /** Logger for error level logs */
   // private Logger errorLogger;

    /** Utility for reading from property files */
    private final PropertyFileUtility putil = new PropertyFileUtility();

    /** Setup utility for Selenium WebDriver */
    private final SeleniumDriverSetup seleniumDriverSetup = new SeleniumDriverSetup();

    /** Setup utility for Appium MobileDriver */
    private final DriverSetup appiumDriverSetup = new DriverSetup();

    /** Instance WebDriver for current test */
    public WebDriver webDriver;

    /** Instance AppiumDriver for current test */
    public AppiumDriver mobileDriver;

    /** Static reference for WebDriver */
    public static WebDriver swebDriver;

    /** Static reference for AppiumDriver */
    public static AppiumDriver smobileDriver;

    /** Utility for screen recording during mobile test execution */
    public ScreenRecorderUtility srutil;

    /** Target platform: web or mobile */
    public static String platform = "";

    /** Mobile device UDID */
    private String udid = "";

    /** Android emulator name */
    private String androidEmulatorName = "";
    
    public  static String platformType="";
    
   

    /**
     * Sets the default locale and timezone for the JVM based on values in property file.
     * @throws Exception if locale or timezone values are invalid
     */
    private void setLocaleAndTimezone() throws Exception {
        String localeString = putil.getPropertyFileData("locale", IpathConstant.propertyFIlepath);
        String timezoneString = putil.getPropertyFileData("timezone", IpathConstant.propertyFIlepath);

        if (localeString != null && !localeString.isEmpty()) {
            Locale locale = new Locale(localeString);
            Locale.setDefault(locale);
            getLogger(BaseTest.class).info("Locale set to: " + locale.getDisplayName());
        } else {
            getLogger(BaseTest.class).info("No locale configured. Using system default: " + Locale.getDefault().getDisplayName());
        }

        if (timezoneString != null && !timezoneString.isEmpty()) {
            TimeZone timeZone = TimeZone.getTimeZone(timezoneString);
            TimeZone.setDefault(timeZone);
            getLogger(BaseTest.class).info("TimeZone set to: " + timeZone.getDisplayName());
        } else {
            getLogger(BaseTest.class).info("No timezone configured. Using system default: " + TimeZone.getDefault().getDisplayName());
        }
    }

    /**
     * Initializes the required drivers based on platform (web/mobile), logs setup,
     * and prepares the test environment before the test class executes.
     *
     * @param platformParam platform type passed via TestNG parameter or system property
     * @param udidFromXml device UDID passed via TestNG parameter or system property
     * @param emulatornameFromXML emulator name passed via TestNG parameter or system property
     */
    @BeforeClass(alwaysRun = true)
    @Parameters({"platform", "udid", "androidEmulatorName","platformType"})
    public void setupDrivers(@Optional("") String platformParam,
                             @Optional("") String udidFromXml,
                             @Optional("") String emulatornameFromXML,
                             @Optional("")String platformTypeFromXML
                            ) {
        try {
        	platform = System.getProperty("platform", platformParam).toLowerCase();
        	udid = System.getProperty("udid", udidFromXml); // ⚠️ remove toLowerCase for UDID
        	androidEmulatorName = System.getProperty("androidEmulatorName", emulatornameFromXML);
        	platformType = System.getProperty("platformType", platformTypeFromXML).toLowerCase();

        	DriverManager.setMobilePlatformType(platformType);


            if ("web".equalsIgnoreCase(platform)) {
                ThreadContext.put("type", "selenium");
             
            } else if ("mobile".equalsIgnoreCase(platform)) {
                ThreadContext.put("type", "appium");
              
            }

            new File("logs/" + ThreadContext.get("type")).mkdirs();

            try {
                setLocaleAndTimezone();
            } catch (Exception e) {
                getErrorLogger().error("Suite configuration failed", e);
                throw new RuntimeException("Suite setup failed", e);
            }

            switch (platform) {
                case "web":
                    initWebDriver();
                    swebDriver = DriverManager.getWebDriver();
                    break;
                case "mobile":
                    startAppiumServer();
                    initMobileDriver(udidFromXml, emulatornameFromXML,platformTypeFromXML);
                    smobileDriver = DriverManager.getMobileDriver();
                    srutil = new ScreenRecorderUtility(smobileDriver);
                    break;
                default:
                    getLogger(BaseTest.class).warn("Unknown platform specified: " + platform);
                    break;
            }

        } catch (Exception e) {
            getErrorLogger().error("Driver setup failed", e);
            throw new RuntimeException("Driver initialization failed", e);
        }
    }

    /**
     * Sets ThreadContext log type before every test method.
     */
    @BeforeMethod(alwaysRun = true)
    public void setThreadContextForTest() {
        if ("web".equalsIgnoreCase(platform)) {
            ThreadContext.put("type", "selenium");
        } else if ("mobile".equalsIgnoreCase(platform)) {
            ThreadContext.put("type", "appium");
         // Start App
            safeRestartApp();
        }
        
        
    }

    /**
     * Clears ThreadContext after each test method to prevent data leakage.
     */
    @AfterMethod(alwaysRun = true)
    public void clearThreadContextAfterTest() {
        ThreadContext.clearAll();
    }

    /**
     * Starts the Appium server before mobile tests.
     */
    private void startAppiumServer() {
        try {
            getLogger(BaseTest.class).info("Starting Appium server...");
            AppiumServermanager.startServer();
            getLogger(BaseTest.class).info("Appium server started.");
        } catch (Exception e) {
            getErrorLogger().error("Failed to start Appium server", e);
            throw new RuntimeException("Appium server start failed", e);
        }
    }

    /**
     * Stops the Appium server after mobile tests.
     */
    private void stopAppiumServer() {
        try {
            getLogger(BaseTest.class).info("Stopping Appium server...");
            AppiumServermanager.stopServer();
            getLogger(BaseTest.class).info("Appium server stopped.");
        } catch (Exception e) {
            getErrorLogger().error("Failed to stop Appium server", e);
        }
    }

    /**
     * Initializes Selenium WebDriver based on browser configuration.
     *
     * @throws Exception if browser is not found or driver fails to start
     */
    private void initWebDriver() throws Exception {
        getLogger(BaseTest.class).info("Initializing WebDriver...");
        String browser = putil.getPropertyFileData("web.browser", IpathConstant.propertyFIlepath);
        webDriver = seleniumDriverSetup.initializeDriver(browser);
        DriverManager.setWebDriver(webDriver);
        getLogger(BaseTest.class).info("WebDriver initialized.");
    }

    /**
     * Initializes Appium driver based on platform and device settings.
     *
     * @param udid device UDID
     * @param emulatorName name of the emulator (if any)
     * @throws Exception if configuration is missing or driver setup fails
     */
    private void initMobileDriver(String udid, String emulatorName,String platformType) throws Exception {
        getLogger(BaseTest.class).info("Initializing AppiumDriver...");
      //  String platformType = putil.getPropertyFileData("mobile.platform", IpathConstant.propertyFIlepath);
        if (platformType == null || platformType.trim().isEmpty()) {
            throw new IllegalArgumentException("Mobile platform not specified in property file");
        }

        platformType = platformType.toLowerCase();
        mobileDriver = appiumDriverSetup.initializeDriver(platformType, udid, emulatorName);
        DriverManager.setMobileDriver(mobileDriver);
        getLogger(BaseTest.class).info("AppiumDriver initialized.");
    }

    /**
     * Tears down the WebDriver or AppiumDriver and quits all driver instances after test execution.
     */
    @AfterClass(alwaysRun = true)
    public void tearDownDrivers() {
        try {
            if ("web".equals(platform)) {
                getLogger(BaseTest.class).info("Closing WebDriver...");
                SeleniumDriverSetup.closeDriver();
            } else if ("mobile".equals(platform)) {
                getLogger(BaseTest.class).info("Closing AppiumDriver...");
                DriverSetup.closeDriver();
                stopAppiumServer();
            }

            DriverManager.quitAllDrivers();
            getLogger(BaseTest.class).info("All drivers quit and cleaned up.");
        } catch (Exception e) {
            getErrorLogger().error("Driver teardown failed", e);
        } finally {
            ThreadContext.clearAll();
        }
    }

    /**
     * Returns the appropriate logger based on platform.
     *
     * @param clazz the class requesting the logger
     * @return logger instance for selenium, appium, or default
     */
    public static Logger getLogger(Class<?> clazz) {
        String platform = ThreadContext.get("type");

        if ("selenium".equalsIgnoreCase(platform)) {
            return LogManager.getLogger("seleniumLogger");
        } else if ("appium".equalsIgnoreCase(platform)) {
            return LogManager.getLogger("appiumLogger");
        } else {
            return LogManager.getLogger(clazz);
        }
    }

    /**
     * Returns the appropriate error logger based on platform.
     *
     * @return error logger instance
     */
    public static Logger getErrorLogger() {
        String platform = ThreadContext.get("type");

        if ("selenium".equalsIgnoreCase(platform)) {
            return LogManager.getLogger("seleniumLogger.error");
        } else if ("appium".equalsIgnoreCase(platform)) {
            return LogManager.getLogger("appiumLogger.error");
        } else {
            return LogManager.getLogger("defaultErrorLogger");
        }
    }
    
    
    private void recoverMobileDriver() {
        try {
            getLogger(BaseTest.class).warn("Recovering Appium driver session");

            try {
                DriverManager.quitAllDrivers();
            } catch (Exception ignored) {}

            // Recreate driver using EXISTING logic
            startAppiumServer();
            initMobileDriver(udid, androidEmulatorName, platformType);

            smobileDriver = DriverManager.getMobileDriver();

            getLogger(BaseTest.class).info("Appium driver recovered successfully");

        } catch (Exception ex) {
            getErrorLogger().error("Failed to recover Appium driver", ex);
            throw new RuntimeException("Driver recovery failed", ex);
        }
    }

    
    private void safeRestartApp() {
        try {
            AppiumDriver driver = DriverManager.getMobileDriver();
            AndroidDriver androidDriver = (AndroidDriver) DriverManager.getMobileDriver();
            // session alive check
            if (driver.getSessionId() == null) {
                recoverMobileDriver();
                return;
            }

            androidDriver.terminateApp(putil.getPropertyFileData("androidApppackage", IpathConstant.propertyFIlepath));
            androidDriver.activateApp(putil.getPropertyFileData("androidApppackage", IpathConstant.propertyFIlepath));

            getLogger(BaseTest.class).info("App restarted successfully before test");

        } catch (Exception e) {
            getErrorLogger().error("App restart failed, recovering driver", e);
            recoverMobileDriver();
        }
    }

}
