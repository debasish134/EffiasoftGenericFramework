package reusableComponents;

import java.io.File;


/**
 * The {@code IpathConstant} interface stores various file paths used throughout the automation framework.
 * These constants are used to reference locations for configuration files, report directories, 
 * screenshots, test data, and error logging. The paths are constructed using the current user directory 
 * and the respective subdirectories, making them platform-independent.
 * 
 * <p>Constants defined in this interface:</p>
 * <ul>
 *   <li>{@code propertyFIlepath} - Path to the configuration properties file.</li>
 *   <li>{@code screenshotpath} - Path to the folder where screenshots are saved.</li>
 *   <li>{@code extenreportpath} - Path to the folder where ExtentReports are generated and saved.</li>
 *   <li>{@code excelFIlepath} - Path to the Excel file containing test data.</li>
 *   <li>{@code error} - A string representing the logger name for error logs in the framework.</li>
 * </ul>
 * 
 * <p>Each constant dynamically constructs the path based on the current user directory 
 * and the specific file or folder name.</p>
 * @author Debasish
 * @version 1.0
 */


public interface IpathConstant {
	
	/**
     * The path to the configuration properties file. This file contains various 
     * settings for the framework, sucmh as browser settings, execution type, 
     * and Appium server configurations.
     */
String propertyFIlepath=System.getProperty("user.dir")+File.separator+"config"+File.separator+"config.properties";


/**
 * The path where screenshots are saved after each test execution.
 * This folder stores images captured during test failures or checkpoints.
 */
String screenshotpath=System.getProperty("user.dir")+File.separator+"reports"+File.separator+"Screenshot"+File.separator;





/**
 * The path where screenshots are saved after each test execution.
 * This folder stores images captured during test failures or checkpoints.
 */
String screenrecordingpath=System.getProperty("user.dir")+File.separator+"reports"+File.separator+"ScreenRecordings"+File.separator;



/**
 * The path where ExtentReports are stored after each test execution.
 * ExtentReports provide a detailed and visually appealing report of the test execution.
 */
String extenreportpath=System.getProperty("user.dir")+File.separator+"reports"+File.separator+"ExtentReport"+File.separator;


/**
 * The path to the Excel file containing the test data used for the automation tests.
 * This file holds data such as test input values and expected results.
 */
String excelFIlepath=System.getProperty("user.dir")+File.separator+"testdata"+File.separator+"TestExcel.xls";
String excelFIleFolder=System.getProperty("user.dir")+File.separator+"testdata";

/**
 * The logger name used for error logs in the framework.
 * This is used to separate error logs from general framework logs.
 */
String error="EffiaSoftFramework.error";

/**
 * The default timeout duration (in seconds) used across the framework for 
 * explicit waits, driver initialization timeouts, and other time-sensitive operations. 
 * 
 */
int timeout=30;

}
