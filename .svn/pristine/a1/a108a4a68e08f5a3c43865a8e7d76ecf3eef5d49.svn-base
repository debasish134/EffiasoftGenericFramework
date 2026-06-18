package seleniumComponents;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import reusableComponents.BaseTest;
import reusableComponents.IpathConstant;
import reusableComponents.PropertyFileUtility;
import reusableComponents.WebDriverUtility;

/**
 * The {@code SeleniumDriverSetup} class is responsible for initializing and
 * managing WebDriver instances for different browsers such as Chrome, Firefox,
 * and Edge. It also handles browser setup, window maximization, timeout
 * settings, and navigating to the application URL.
 *
 * <p>
 * It uses logging to provide information about the WebDriver initialization
 * process and any errors encountered.
 * </p>
 *
 * <p>
 * This class supports the following browsers:
 * </p>
 * <ul>
 * <li>{@code Chrome}</li>
 * <li>{@code Firefox}</li>
 * <li>{@code Edge}</li>
 * </ul>
 *
 * <p>
 * The browser type and application URL are configured in the
 * {@link PropertyFileUtility} class through the property file.
 * </p>
 *
 * @version 1.0
 * @author Debasish
 */
public class SeleniumDriverSetup {

	// private static final Logger logger =
	// LogManager.getLogger(SeleniumDriverSetup.class);
	// private static final Logger errorLogger =
	// LogManager.getLogger(IpathConstant.error); // For ERROR logs

	private static WebDriver driver;

	private final PropertyFileUtility putil = new PropertyFileUtility();
	private final WebDriverUtility wutil = new WebDriverUtility();

	/**
	 * Initializes the WebDriver instance based on the specified browser type. The
	 * browser is launched, maximized, implicit wait applied, and navigates to the
	 * specified application URL.
	 *
	 * <p>
	 * The following browsers are supported:
	 * </p>
	 * <ul>
	 * <li>{@code chrome} - Launches Chrome browser</li>
	 * <li>{@code firefox} - Launches Firefox browser</li>
	 * <li>{@code edge} - Launches Edge browser</li>
	 * </ul>
	 *
	 * @param browser The name of the browser to launch (e.g., "chrome", "firefox",
	 *                or "edge").
	 * @return The initialized WebDriver instance.
	 * @throws IllegalArgumentException If the specified browser is not supported.
	 * @throws RuntimeException         If WebDriver initialization fails.
	 */
	public WebDriver initializeDriver(String browser) {
		try {
			switch (browser.toLowerCase()) {
			case "chrome":
				BaseTest.getLogger(SeleniumDriverSetup.class).info("Launching Chrome browser...");
				ChromeOptions chromeOptions = new ChromeOptions();
				// Disable Chrome's Safe Browsing Protection
				Map<String, Object> prefs = new HashMap<>();
				prefs.put("safebrowsing.enabled", "true"); // Allow unverified downloads

				// Set download directory (optional but recommended)
				prefs.put("download.default_directory", "C:\\Users\\EffiaSoft\\Downloads\\");
				prefs.put("download.prompt_for_download", false);
				prefs.put("download.directory_upgrade", true);
				prefs.put("profile.default_content_settings.popups", 0);

				chromeOptions.setExperimentalOption("prefs", prefs);
				chromeOptions.addArguments("--start-maximized");
				chromeOptions.addArguments("--disable-notifications");
				chromeOptions.addArguments("--disable-infobars");
				driver = new ChromeDriver(chromeOptions);

				break;

			case "firefox":
				BaseTest.getLogger(SeleniumDriverSetup.class).info("Launching Firefox browser...");
				FirefoxOptions firefoxOptions = new FirefoxOptions();
				firefoxOptions.addArguments("--width=1920");
				firefoxOptions.addArguments("--height=1080");
				driver = new FirefoxDriver(firefoxOptions);

				break;

			case "edge":
				BaseTest.getLogger(SeleniumDriverSetup.class).info("Launching Edge browser...");
				driver = new EdgeDriver();
				break;

			default:
				BaseTest.getLogger(SeleniumDriverSetup.class).error("Unsupported browser: " + browser);
				throw new IllegalArgumentException("Unsupported browser: " + browser);
			}

			// Maximize browser window and set implicit wait
			driver.manage().window().maximize();
			driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(IpathConstant.timeout));
			BaseTest.getLogger(SeleniumDriverSetup.class)
					.info("Implicit wait set to " + IpathConstant.timeout + " seconds.");

			// Navigate to application URL from property file
			String appUrl = putil.getPropertyFileData("url", IpathConstant.propertyFIlepath);
			driver.get(appUrl);
			BaseTest.getLogger(SeleniumDriverSetup.class).info(browser + " launched and navigated to: " + appUrl);

			return driver;

		} catch (Exception e) {
			BaseTest.getErrorLogger().error("Failed to initialize WebDriver", e);
			throw new RuntimeException("WebDriver initialization failed", e);
		}
	}

	/**
	 * Closes and quits the WebDriver instance and releases resources. Logs the
	 * successful closure of the WebDriver.
	 */
	public static void closeDriver() {
		if (driver != null) {
			driver.quit();
			driver = null;
			BaseTest.getLogger(SeleniumDriverSetup.class).info("Selenium WebDriver closed successfully.");
		}
	}
}
