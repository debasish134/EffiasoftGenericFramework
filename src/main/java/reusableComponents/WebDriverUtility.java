package reusableComponents;


import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Random;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchFrameException;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.remote.RemoteWebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.aventstack.extentreports.Status;
import com.github.javafaker.Faker;
import com.google.common.collect.ImmutableMap;
import com.google.common.io.Files;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;

/**
 * Utility class containing WebDriver related helper methods for waiting, scrolling, and swiping actions.
 * Extends ListnerImplementation to integrate with test listeners and logging.
 * 
 * <p>Provides methods to:</p>
 * <ul>
 *   <li>Wait for page load and element visibility</li>
 *   <li>Scroll to elements by visible text or accessibility ID (Android UIAutomator)</li>
 *   <li>Perform horizontal swipe gestures on elements</li>
 * </ul>
 * 
 * @author Debasish
 */
public class WebDriverUtility extends ListnerImplementation {

   // private static final Logger logger = LogManager.getLogger(WebDriverUtility.class);
   // private static final Logger errorLogger = LogManager.getLogger(IpathConstant.error); // Error logger

    /**
     * Waits for the webpage to load by setting an implicit wait timeout.
     * Logs the wait duration for traceability.
     *
     * @param timeout the timeout duration in seconds (as String)
     */
    public void waitForPageLoad(String timeout) {
        WebDriver driver = DriverManager.getWebDriver();
        long time = Long.parseLong(timeout);

        try {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(time));
            BaseTest.getLogger(WebDriverUtility.class).info("Waiting for " + time + " seconds until the page is loaded and elements are located.");
        } catch (Exception e) {
        	BaseTest.getErrorLogger().error("Error while waiting for page load with timeout of " + time + " seconds.", e);
        	throw e;
        }
    }

    /**
     * Waits until the specified WebElement is visible on the page.
     * Logs success or timeout error.
     *
     * @param element the WebElement to wait for visibility
     * @param timeout the timeout duration in seconds (as String)
     * @param driver  the WebDriver instance to use
     */
    public void waitForElementVisibility(WebElement element, String timeout, WebDriver driver) {
        long time = Long.parseLong(timeout);

        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(time));
            wait.until(ExpectedConditions.visibilityOf(element));
            BaseTest.getLogger(WebDriverUtility.class).info("Element is visible on the page: " + element);
        } catch (TimeoutException e) {
        	BaseTest.getErrorLogger().error("Timeout after " + time + " seconds waiting for element visibility: " + element, e);
        	throw e;
        }
    }

    /**
     * Scrolls to an element identified by visible text using Android UIAutomator's scrollIntoView.
     *
     * @param visibleText the visible text of the element to scroll to
     * @param driver      the WebDriver instance to use
     * @return the WebElement if found; otherwise null
     */
    public WebElement scrollToElementByText(String visibleText, WebDriver driver) {
    	
        try {
        	BaseTest.getLogger(WebDriverUtility.class).info("Scrolling to element with text: " + visibleText);
            String uiSelector = "new UiScrollable(new UiSelector().scrollable(true))"
                    + ".scrollIntoView(new UiSelector().text(\"" + visibleText + "\"))";
            WebElement element = driver.findElement(AppiumBy.androidUIAutomator(uiSelector));
            BaseTest.getLogger(WebDriverUtility.class).info("Element found: " + visibleText);
            return element;
        } catch (Exception e) {
        	BaseTest.getErrorLogger().error("Failed to scroll to element with text: " + visibleText, e);
            return null;
        }
    }
    
    public WebElement scrollByText(String visibleText, WebDriver driver,String platformType) {
    	if(platformType.equalsIgnoreCase("android")) {
    		try {
            	BaseTest.getLogger(WebDriverUtility.class).info("Scrolling to element with text: " + visibleText);
                String uiSelector = "new UiScrollable(new UiSelector().scrollable(true))"
                        + ".scrollIntoView(new UiSelector().text(\"" + visibleText + "\"))";
                WebElement element = driver.findElement(AppiumBy.androidUIAutomator(uiSelector));
                BaseTest.getLogger(WebDriverUtility.class).info("Element found: " + visibleText);
                return element;
            } catch (Exception e) {
            	BaseTest.getErrorLogger().error("Failed to scroll to element with text: " + visibleText, e);
                return null;
            }
    	}
    	
    	else
    	{
    		// iOS scroll by visible text
    		
    		    try {
    		        BaseTest.getLogger(WebDriverUtility.class).info("Scrolling to element with text (iOS): " + visibleText);

    		        // iOS locator using NSPredicate (label or name usually contains the text)
    		        String iosPredicate = String.format("label == '%s' OR name == '%s'", visibleText, visibleText);
    		        WebElement element = driver.findElement(AppiumBy.iOSNsPredicateString(iosPredicate));

    		        // Optional: ensure element is visible by using iOS scroll
    		        ((JavascriptExecutor) driver).executeScript("mobile: scroll", 
    		            ImmutableMap.of("element", ((RemoteWebElement) element).getId(), "toVisible", true));

    		        BaseTest.getLogger(WebDriverUtility.class).info("Element found (iOS): " + visibleText);
    		        return element;

    		    } catch (Exception e) {
    		        BaseTest.getErrorLogger().error("Failed to scroll to element with text (iOS): " + visibleText, e);
    		        return null;
    		    }
    		}

    	}
    
    public WebElement scrollToElementByTextIOS(String visibleText, WebDriver driver) {
        try {
            BaseTest.getLogger(WebDriverUtility.class)
                    .info("Scrolling to element with text: " + visibleText);

            WebElement element;

            try {
                // ✅ Try Android scrollable locator
                String uiSelector = String.format(
                        "new UiScrollable(new UiSelector().scrollable(true))" +
                        ".scrollIntoView(new UiSelector().text(\"%s\"))", visibleText
                );
                element = driver.findElement(AppiumBy.androidUIAutomator(uiSelector));

            } catch (Exception androidEx) {
                // ✅ Fallback to iOS predicate locator
                String iosPredicate = String.format("label == '%s' OR name == '%s'", visibleText, visibleText);
                element = driver.findElement(AppiumBy.iOSNsPredicateString(iosPredicate));
            }

            BaseTest.getLogger(WebDriverUtility.class)
                    .info("Element found: " + visibleText);
            return element;

        } catch (Exception e) {
            BaseTest.getErrorLogger()
                    .error("Failed to scroll to element with text: " + visibleText, e);
            return null;
        }
    }

    /**
     * Scrolls to an element identified by accessibility ID using Android UIAutomator's scrollIntoView.
     *
     * @param accessibilityId the accessibility ID of the element to scroll to
     * @param driver          the WebDriver instance to use
     * @return the WebElement if found; otherwise null
     */
    public WebElement scrollToElementByAccessibilityId(String accessibilityId, WebDriver driver) {
        try {
        	BaseTest.getLogger(WebDriverUtility.class).info("Scrolling to element with accessibility ID: " + accessibilityId);
            String uiSelector = "new UiScrollable(new UiSelector().scrollable(true))"
                    + ".scrollIntoView(new UiSelector().description(\"" + accessibilityId + "\"))";
            WebElement element = driver.findElement(AppiumBy.androidUIAutomator(uiSelector));
            BaseTest.getLogger(WebDriverUtility.class).info("Element found with accessibility ID: " + accessibilityId);
            return element;
        } catch (Exception e) {
        	BaseTest.getErrorLogger().error("Failed to scroll to element with accessibility ID: " + accessibilityId, e);
            return null;
        }
    }

    
    public void selectDate(AppiumDriver driver, String day, String month, String year) {
        // Tap calendar icon
        driver.findElement(By.name("iconsCalendarDark")).click();
        
        // Get wheels
        List<WebElement> wheels = driver.findElements(By.className("XCUIElementTypePickerWheel"));
        
        if (wheels.size() == 3) {
            wheels.get(0).sendKeys(day);
            wheels.get(1).sendKeys(month);
            wheels.get(2).sendKeys(year);
        } else {
            throw new RuntimeException("Date picker wheels not found!");
        }
        
        // Tap Done
        driver.findElement(By.name("Done")).click();
    }

    /**
     * Performs a horizontal swipe gesture from right to left on the specified element using W3C Pointer Input.
     *
     * @param driver  the AppiumDriver instance (Android or iOS)
     * @param element the WebElement to swipe on
     * @throws IllegalArgumentException if the element is null
     */
    public static void swipeElementRightToLeft(AppiumDriver driver, WebElement element) {
        if (element == null) {
            throw new IllegalArgumentException("Element to swipe cannot be null.");
        }

        int startX = element.getLocation().getX() + (int) (element.getSize().getWidth() * 0.9);
        int endX = element.getLocation().getX() + (int) (element.getSize().getWidth() * 0.1);
        int y = element.getLocation().getY() + (element.getSize().getHeight() / 2);

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence swipe = new Sequence(finger, 1);

        swipe.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), startX, y));
        swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        swipe.addAction(finger.createPointerMove(Duration.ofMillis(500), PointerInput.Origin.viewport(), endX, y));
        swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        driver.perform(Arrays.asList(swipe));
    }

    /**
     * Performs a swipe gesture from right to left on the specified element using Appium's executeScript 'mobile: swipeGesture'.
     *
     * @param driver  the AppiumDriver instance
     * @param element the WebElement to swipe on
     */
    public void swipeElementRightToLeftusingExecuteScript(AppiumDriver driver, WebElement element) {
        try {
        	BaseTest.getLogger(WebDriverUtility.class).info("Attempting to swipe element from right to left.");

            driver.executeScript("mobile: swipeGesture", ImmutableMap.of(
                    "elementId", ((RemoteWebElement) element).getId(),
                    "direction", "left",
                    "percent", 0.75 // Swipes 75% of the element's width
            ));

            BaseTest.getLogger(WebDriverUtility.class).info("Successfully performed swipe from right to left on the element.");
        } catch (Exception e) {
        	BaseTest.getErrorLogger().error("Failed to perform swipe from right to left on the element.", e);
        	throw e;
        }
    }
    
    /**
     * Performs a mouse hover action over the specified element. Logs the action for traceability.
     *
     * @param element WebElement to perform mouse hover on
     * @param timeout timeout duration in seconds (as String) to wait for element visibility
     * @param driver  WebDriver instance
     */
    public void mouseHover(WebElement element, String timeout, WebDriver driver) {
        try {
            waitForElementVisibility(element, timeout, driver);
            Actions act = new Actions(driver);
            act.moveToElement(element).perform();
            BaseTest.getLogger(WebDriverUtility.class).info("Mouse hover action performed on element: " + element);
        } catch (Exception e) {
        	BaseTest.getErrorLogger().error("Error while performing mouse hover on element: " + element, e);
        	throw e;
        }
    }

    /**
     * Moves the mouse cursor to a specified element and clicks on it.
     * Ensures the element is visible before performing the action.
     *
     * @param element WebElement to be clicked
     * @param timeout timeout duration in seconds (as String) to wait for element visibility
     * @param driver  WebDriver instance
     */
    public void actionsClick(WebElement element, String timeout, WebDriver driver) {
        try {
            waitForElementVisibility(element, timeout, driver);
            Actions act = new Actions(driver);
            act.moveToElement(element).click().perform();
            BaseTest.getLogger(WebDriverUtility.class).info("Mouse moved to and clicked on element: " + element);
        } catch (TimeoutException e) {
        	BaseTest.getErrorLogger().error("Timeout: Element not visible for clicking: " + element, e);
        } catch (Exception e) {
        	BaseTest.getErrorLogger().error("Exception occurred while performing mouse click on element: " + element, e);
        	throw e;
        }
    }

    /**
     * Waits until the specified element located by the given locator is present in the DOM.
     * Logs the presence status and handles any timeout exceptions.
     *
     * @param locator the locator used to find the element
     * @param timeout timeout duration in seconds (as String)
     * @param driver  WebDriver instance
     * @return WebElement if found; null otherwise
     */
    public WebElement waitForElementPresence(By locator, String timeout, WebDriver driver) {
        long time = Long.parseLong(timeout);
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(time));
            WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
            BaseTest.getLogger(WebDriverUtility.class).info("Element located by " + locator + " is present in the DOM.");
            return element;
        } catch (TimeoutException e) {
        	BaseTest.getErrorLogger().error("Timeout after " + time + " seconds waiting for element presence: " + locator, e);
            return null;
        }
    }

    /**
     * Pauses execution for the specified number of milliseconds.
     * Avoid using fixed sleeps; prefer WebDriver waits where possible.
     *
     * @param milliseconds the time to pause in milliseconds (as String)
     */
    public void threadSleep(String milliseconds) {
        int time = Integer.parseInt(milliseconds);
        try {
        	BaseTest.getLogger(WebDriverUtility.class).info("Pausing execution for " + time + " milliseconds.");
            Thread.sleep(time);
        } catch (InterruptedException e) {
        	BaseTest.getErrorLogger().error("InterruptedException occurred while pausing execution for " + time + " milliseconds.", e);
            Thread.currentThread().interrupt(); // Re-interrupt the thread
            
        }
    }

    /**
     * Sends the specified keys to the provided WebElement after ensuring it is visible.
     * Uses explicit wait to check for visibility and logs the result.
     *
     * @param element       the WebElement to send keys to
     * @param fieldName     the name of the field (for logging)
     * @param valueToBeSent the value to send
     * @param timeout       timeout duration in seconds (as String) to wait for element visibility
     * @param driver        WebDriver instance
     */
    public void sendKeys(WebElement element, String fieldName, String valueToBeSent, String timeout, WebDriver driver) {
        try {
            waitForElementVisibility(element, timeout, driver);
            element.sendKeys(valueToBeSent);
            BaseTest.getLogger(WebDriverUtility.class).info("Successfully entered value '" + valueToBeSent + "' in field: " + fieldName);
        } catch (Exception e) {
        	BaseTest.getErrorLogger().error("Failed to enter value '" + valueToBeSent + "' in field: " + fieldName, e);
        	throw e;
        }
    }

    /**
     * Clicks on the specified WebElement after waiting for its visibility.
     *
     * @param element   the WebElement to be clicked
     * @param fieldName the field name for logging purposes
     * @param timeout   timeout duration in seconds (as String) for element visibility wait
     * @param driver    WebDriver instance
     */
    public void clickCustom(WebElement element, String fieldName, String timeout, WebDriver driver) {
        try {
            waitForElementVisibility(element, timeout, driver);
            element.click();
            BaseTest.getLogger(WebDriverUtility.class).info("==> Clicked successfully on field: " + fieldName);
        } catch (Exception e) {
        	BaseTest.getErrorLogger().error("Unable to click on field: " + fieldName + " due to exception: ", e);
        	throw e;
        }
    }

    /**
     * Attempts to click on a web element, retrying if a StaleElementReferenceException occurs.
     *
     * @param element   The WebElement to be clicked
     * @param fieldName The name of the field, used for logging
     * @param timeout   Timeout (in seconds) to wait for visibility before clicking
     * @param driver    WebDriver instance to interact with the element
     * @param locator   By locator to re-find the element if stale
     */
    public void clickCustomForStaleElement(WebElement element, String fieldName, String timeout, WebDriver driver, By locator) {
        try {
            waitForElementVisibility(element, timeout, driver);
            BaseTest.getLogger(WebDriverUtility.class).info("Element " + fieldName + " is visible and clickable. Proceeding with click.");
            element.click();
            BaseTest.getLogger(WebDriverUtility.class).info("==> Clicked successfully on field: " + fieldName);
        } catch (StaleElementReferenceException staleException) {
            BaseTest.getErrorLogger().error("Stale Element Reference exception caught. Retrying click on " + fieldName);
            element = driver.findElement(locator);
            element.click();
            BaseTest.getLogger(WebDriverUtility.class).info("==> Clicked successfully after retrying on field: " + fieldName);
            
        } catch (Exception e) {
            BaseTest.getErrorLogger().error("Unable to click on field: " + fieldName + " due to exception: ", e);
            throw e;
        }
    }

    /**
     * Clears the content of the specified WebElement after waiting for its visibility.
     *
     * @param element   the WebElement to clear
     * @param fieldName the field name for logging purposes
     * @param timeout   timeout duration in seconds (as String) for element visibility wait
     * @param driver    WebDriver instance
     */
    public void clearCustom(WebElement element, String fieldName, String timeout, WebDriver driver) {
        try {
            waitForElementVisibility(element, timeout, driver);
            element.clear();
            BaseTest.getLogger(WebDriverUtility.class).info("==> Data cleared successfully in field: " + fieldName);
        } catch (Exception e) {
            BaseTest.getErrorLogger().error("Unable to clear data in field: " + fieldName + " due to exception: ", e);
            throw e;
        }
    }

    /**F
     * Fetches the visible text from the specified WebElement after waiting for visibility.
     *
     * @param element the WebElement whose text needs to be retrieved
     * @param driver  WebDriver instance
     * @param timeout timeout duration in seconds (as String) for element visibility wait
     * @return the text of the element if found; otherwise, null
     */
    public String getElementText(WebElement element, WebDriver driver, String timeout) {
        try {
            waitForElementVisibility(element, timeout, driver);
            String text = element.getText();
            BaseTest.getLogger(WebDriverUtility.class).info("Text fetched successfully: " + text);
            return text;
        } catch (Exception e) {
            BaseTest.getErrorLogger().error("Unable to fetch text from element due to exception: ", e);
            return null;
        }
    }

    /**
     * Fetches the specified attribute value from the given WebElement after waiting for visibility.
     *
     * @param element   the WebElement from which to get the attribute
     * @param driver    WebDriver instance
     * @param timeout   timeout duration in seconds (as String) for element visibility wait
     * @param attribute the attribute name to retrieve
     * @return the attribute value if found; otherwise, null
     */
    public String getAttributeValue(WebElement element, WebDriver driver, String timeout, String attribute) {
        try {
            waitForElementVisibility(element, timeout, driver);
            String attrValue = element.getAttribute(attribute);
            BaseTest.getLogger(WebDriverUtility.class).info("Attribute '" + attribute + "' fetched successfully: " + attrValue);
            return attrValue;
        } catch (Exception e) {
            BaseTest.getErrorLogger().error("Unable to fetch attribute '" + attribute + "' due to exception: ", e);
            return null;
        }
    }

    /**
     * Fetches the specified DOM attribute value from the given WebElement after waiting for visibility.
     *
     * @param element   the WebElement from which to get the DOM attribute
     * @param driver    WebDriver instance
     * @param timeout   timeout duration in seconds (as String) for element visibility wait
     * @param attribute the DOM attribute name to retrieve
     * @return the DOM attribute value if found; otherwise, null
     */
    public String getDomAttributeValue(WebElement element, WebDriver driver, String timeout, String attribute) {
        try {
            waitForElementVisibility(element, timeout, driver);
            String domAttrValue = element.getDomAttribute(attribute);
            BaseTest.getLogger(WebDriverUtility.class).info("DOM Attribute '" + attribute + "' fetched successfully: " + domAttrValue);
            return domAttrValue;
        } catch (Exception e) {
            BaseTest.getErrorLogger().error("Unable to fetch DOM attribute '" + attribute + "' due to exception: ", e);
            return null;
        }
    }

	
	/**
	 * Fetches the Attribute value from the specified WebElement after waiting for it to become visible.
	 *
	 * @param element The {@link WebElement} whose text needs to be retrieved.
	 * @param driver The {@link AppiumDriver} instance used to interact with the mobile application.
	 * @param timeout The maximum time (in seconds) to wait for the element to become visible.
	 * @param attribute sttribute name required
	 * @return The attribute value of the element if found; otherwise, returns {@code null}.
	 * 
	 * 
	 */
	public String getdomAttributevalueusingproperty(WebElement element,WebDriver driver, String timeout,String attribute) {
		try {
			waitForElementVisibility(element, timeout, driver);
			 BaseTest.getLogger(WebDriverUtility.class).info("text fetched successfully");
			return element.getDomProperty(attribute);
			
		} catch (Exception e) {
			BaseTest.getErrorLogger().error("unable to fetch element"+"due to exception"+e);
			return null;
		}
	}

	/**
	 * Uploads a file using the given WebElement if the element has
	 * 'type="file"' attribute. Verifies that the element is visible before
	 * performing the upload action.
	 *
	 * @param filePath the path to the file that needs to be uploaded
	 * @param element the WebElement representing the file input field
	 * @param timeout the timeout value for waiting for element visibility
	 * @param driver the WebDriver instance
	 */
	public void uploadFile(String filePath, WebElement element, String timeout, WebDriver driver) {
	    try {
	        // Wait until the element is visible
	        waitForElementVisibility(element, timeout, driver);

	        File file = new File(filePath);
	        if (file.exists()) {
	            String absolutePath = file.getAbsolutePath();
	            element.sendKeys(absolutePath);
	            BaseTest.getLogger(WebDriverUtility.class).info("Successfully uploaded file: " + absolutePath);

	        } else {
	            BaseTest.getErrorLogger().error("File not found at path: " + filePath);

	        }
	    } catch (Exception e) {
	        BaseTest.getErrorLogger().error("Failed to upload file at path: " + filePath, e);
	        throw e;

	    }
	}

	/**
	 * Hides the on-screen keyboard if it is visible.
	 * <p>
	 * This method attempts to hide the soft keyboard using Appium's {@code hideKeyboard()} method.
	 * It includes logging for successful and unsuccessful attempts and catches exceptions if the keyboard is already hidden
	 * or if hiding fails for any reason.
	 * </p>
	 *
	 * @param driver The instance of {@link AppiumDriver} being used for automation.
	 */
	public void hideKeyboard(AppiumDriver driver) {
	    try {
	        ((AndroidDriver) driver).hideKeyboard();
	        BaseTest.getLogger(WebDriverUtility.class).info("Keyboard hidden successfully.");
	    } catch (Exception e) {
	        BaseTest.getErrorLogger().warn("Keyboard might already be hidden or could not be hidden.", e);
	        throw e;
	    }
	}

	/**
	 * Switches to a frame using its index.
	 *
	 * @param index Index of the frame
	 */
	public void frameByIndex(int index) {
	    WebDriver driver = DriverManager.getWebDriver();
	    try {
	        driver.switchTo().frame(index);
	        BaseTest.getLogger(WebDriverUtility.class).info("Switched to frame by index: " + index);
	        
	    } catch (NoSuchFrameException e) {
	        BaseTest.getErrorLogger().error("No frame found with index: " + index, e);
	        throw e;
	        
	    }
	}

	/**
	 * Switches to a frame using a WebElement.
	 *
	 * @param element WebElement representing the frame
	 */
	public void frameByElement(WebElement element) {
	    WebDriver driver = DriverManager.getWebDriver();
	    try {
	        driver.switchTo().frame(element);
	        BaseTest.getLogger(WebDriverUtility.class).info("Switched to frame using WebElement: " + element);
	        
	    } catch (NoSuchFrameException e) {
	        BaseTest.getErrorLogger().error("No frame found for the provided WebElement", e);
	        
	    } catch (StaleElementReferenceException e) {
	        BaseTest.getErrorLogger().error("The provided WebElement for the frame is stale or detached", e);
	        throw e;
	       
	    }
	}

	/**
	 * Switches to a frame using its name or ID.
	 *
	 * @param nameOrId Name or ID of the frame
	 */
	public void frameByName(String nameOrId) {
	    WebDriver driver = DriverManager.getWebDriver();
	    try {
	        driver.switchTo().frame(nameOrId);
	        BaseTest.getLogger(WebDriverUtility.class).info("Switched to frame by Name or ID: " + nameOrId);
	        
	    } catch (NoSuchFrameException e) {
	    	 BaseTest.getLogger(WebDriverUtility.class).error("No frame found with name or ID: " + nameOrId, e);
	    	 throw e;
	    }
	}

	/**
	 * Switches back to the parent frame.
	 */
	public void parentFrame() {
	    WebDriver driver = DriverManager.getWebDriver();
	    try {
	        driver.switchTo().parentFrame();
	        BaseTest.getLogger(WebDriverUtility.class).info("Switched to the parent frame.");
	        
	    } catch (NoSuchFrameException e) {
	        BaseTest.getErrorLogger().error("No parent frame found to switch back to", e);
	        throw e;
	    }
	}

	/**
	 * Switches back to the default content (main document).
	 */
	public void defaultFrame() {
	    WebDriver driver = DriverManager.getWebDriver();
	    try {
	        driver.switchTo().defaultContent();
	        BaseTest.getLogger(WebDriverUtility.class).info("Switched back to the default content (main document).");
	        
	    } catch (Exception e) {
	        BaseTest.getErrorLogger().error("Failed to switch back to the default content", e);
	        throw e;
	    }
	}


	/**
	 * Takes a screenshot of the entire webpage.
	 * 
	 * @param driver         WebDriver instance
	 * @param screenshotName Name for the screenshot file
	 * @return The relative path to the saved screenshot file
	 */
	public String screenshotEntirePage(WebDriver driver, String screenshotName) {
	    // Create screenshot folder if it doesn't exist
	    File screenshotFolder = new File(IpathConstant.screenshotpath);

	    if (!screenshotFolder.exists()) {
	        boolean folderCreated = screenshotFolder.mkdirs();
	        if (folderCreated) {
	        	 BaseTest.getLogger(WebDriverUtility.class).info("Screenshot folder created at: " + screenshotFolder.getAbsolutePath());
	        } else {
	            BaseTest.getErrorLogger().error("Failed to create screenshot folder at: " + screenshotFolder.getAbsolutePath());
	            ListnerImplementation.getTest().log(Status.FAIL, "Failed to create screenshot folder");
	            return null;
	        }
	    }

	    // Build the screenshot file path
	    String screenshotPath = IpathConstant.screenshotpath + screenshotName + ".png";
	    File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE); // Take screenshot
	    File dest = new File(screenshotPath); // Destination path for screenshot

	    try {
	        // Copy the screenshot to destination
	        Files.copy(src, dest);
	        BaseTest.getLogger(WebDriverUtility.class).info("Screenshot saved at: " + screenshotPath);
	        ListnerImplementation.getTest().log(Status.PASS, "Screenshot taken successfully");

	    } catch (IOException e) {
	        BaseTest.getErrorLogger().error("IOException occurred while saving screenshot: " + screenshotPath, e);
	        ListnerImplementation.getTest().log(Status.FAIL, "Failed to take screenshot due to IOException");
	        ListnerImplementation.getTest().log(Status.INFO, e);
	    }

	    // Return relative path to screenshot
	    return "../Screenshot/" + screenshotName + ".png";
	}

	/**
	 * Takes a screenshot of the entire webpage using an AppiumDriver.
	 * 
	 * @param driver         AppiumDriver instance
	 * @param screenshotName Name for the screenshot file
	 * @return The relative path to the saved screenshot file
	 */
	public String screenshotEntirePage(AppiumDriver driver, String screenshotName) {
	    // Create screenshot folder if it doesn't exist
	    File screenshotFolder = new File(IpathConstant.screenshotpath);

	    if (!screenshotFolder.exists()) {
	        boolean folderCreated = screenshotFolder.mkdirs();
	        if (folderCreated) {
	        	 BaseTest.getLogger(WebDriverUtility.class).info("Screenshot folder created at: " + screenshotFolder.getAbsolutePath());
	        } else {
	            BaseTest.getErrorLogger().error("Failed to create screenshot folder at: " + screenshotFolder.getAbsolutePath());
	            ListnerImplementation.getTest().log(Status.FAIL, "Failed to create screenshot folder");
	            return null;
	        }
	    }

	    // Build the screenshot file path
	    String screenshotPath = IpathConstant.screenshotpath + screenshotName + ".png";
	    File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE); // Take screenshot
	    File dest = new File(screenshotPath); // Destination path for screenshot

	    try {
	        // Copy the screenshot to destination
	        Files.copy(src, dest);
	        BaseTest.getLogger(WebDriverUtility.class).info("Screenshot saved at: " + screenshotPath);
	        ListnerImplementation.getTest().log(Status.PASS, "Screenshot taken successfully");

	    } catch (IOException e) {
	        BaseTest.getErrorLogger().error("IOException occurred while saving screenshot: " + screenshotPath, e);
	        ListnerImplementation.getTest().log(Status.FAIL, "Failed to take screenshot due to IOException");
	        ListnerImplementation.getTest().log(Status.INFO, e);
	    }

	    // Return relative path to screenshot
	    return "../Screenshot/" + screenshotName + ".png";
	}

	/**
	 * Takes a screenshot of a specific WebElement.
	 * 
	 * @param element        WebElement to capture
	 * @param screenshotName Name for the screenshot file
	 * @return The absolute path to the saved screenshot file
	 */
	public String screenshotElement(WebElement element, String screenshotName) {

	    File screenshotFolder = new File(IpathConstant.screenshotpath);

	    // Check if the folder exists; if not, create it
	    if (!screenshotFolder.exists()) {
	        boolean folderCreated = screenshotFolder.mkdirs();
	        if (folderCreated) {
	        	 BaseTest.getLogger(WebDriverUtility.class).info("Screenshot folder created at: " + screenshotFolder.getAbsolutePath());
	        } else {
	            BaseTest.getErrorLogger().error("Failed to create screenshot folder at: " + screenshotFolder.getAbsolutePath());
	            ListnerImplementation.getTest().log(Status.FAIL, "Failed to create screenshot folder");
	            return null; // Return null if folder creation fails
	        }
	    }

	    String screenshotPath = IpathConstant.screenshotpath + screenshotName + ".png";
	    File src = element.getScreenshotAs(OutputType.FILE);
	    File dest = new File(screenshotPath);

	    try {
	        Files.copy(src, dest);
	        BaseTest.getLogger(WebDriverUtility.class).info("Screenshot of element saved as: " + screenshotPath);
	        ListnerImplementation.getTest().log(Status.PASS, "Screenshot of the element taken successfully");
	    } catch (IOException e) {
	        BaseTest.getErrorLogger().error("IOException occurred while saving the element screenshot to " + screenshotPath, e);
	        ListnerImplementation.getTest().log(Status.FAIL,
	                "Failed to take screenshot of the element due to IOException");
	        ListnerImplementation.getTest().log(Status.INFO, e);
	    }

	    return dest.getAbsolutePath();
	}

	/**
	 * Selects an option from a dropdown by index.
	 * 
	 * @param element WebElement representing the dropdown
	 * @param index   Index of the option to select
	 */
	public void selectDropdownByIndex(WebElement element, int index) {
	    try {
	        Select select = new Select(element);
	        select.selectByIndex(index);
	        BaseTest.getLogger(WebDriverUtility.class).info("Selected option by index " + index);
	        
	    } catch (NoSuchElementException e) {
	        BaseTest.getErrorLogger().error("No option found by index: " + index, e);
	        
	    } catch (Exception e) {
	        BaseTest.getErrorLogger().error("An error occurred while selecting the dropdown option by index", e);
	        throw e;
	    }
	}

	/**
	 * Selects an option from a dropdown by value.
	 * 
	 * @param element WebElement representing the dropdown
	 * @param value   The value attribute of the option to select
	 */
	public void selectDropdownByValue(WebElement element, String value) {
	    try {
	        Select select = new Select(element);
	        select.selectByValue(value);
	        BaseTest.getLogger(WebDriverUtility.class).info("Selected option by value: " + value);
	        
	    } catch (NoSuchElementException e) {
	        BaseTest.getErrorLogger().error("No option found by value: " + value, e);
	        
	    } catch (Exception e) {
	        BaseTest.getErrorLogger().error("An error occurred while selecting the dropdown option by value", e);
	        throw e;
	    }
	}

	

	/**
	 * This method selects the dropdown option using visible text.
	 * 
	 * @param element WebElement of the dropdown
	 * @param text    The visible text of the option to be selected
	 */
	public void selectDropdownByVisibleText(WebElement element, String text) {
		try {
			Select select = new Select(element);
			select.selectByVisibleText(text);
			 BaseTest.getLogger(WebDriverUtility.class).info("Selected option by visible text: " + text);
			ListnerImplementation.getTest().log(Status.PASS, "Dropdown option selected by visible text: " + text);
		} catch (NoSuchElementException e) {
			BaseTest.getErrorLogger().error("No option found with visible text: " + text, e);
			ListnerImplementation.getTest().log(Status.FAIL,
					"Failed to select dropdown option by visible text: " + text);
			ListnerImplementation.getTest().log(Status.INFO, e);
		} catch (Exception e) {
			BaseTest.getErrorLogger().error("An error occurred while selecting the dropdown option by visible text", e);
			ListnerImplementation.getTest().log(Status.FAIL, "Error selecting dropdown option by visible text");
			ListnerImplementation.getTest().log(Status.INFO, e);
		}
	}

	/**
	 * This method gets all the options from the dropdown and clicks on the one that
	 * matches the provided text.
	 * 
	 * @param element WebElement of the dropdown
	 * @param text    The visible text of the option to be selected
	 */
	public void selectDropdownOptionByText(WebElement element, String text) {
		try {
			Select select = new Select(element);
			List<WebElement> options = select.getOptions();

			boolean optionFound = false;
			for (WebElement option : options) {
				if (option.getText().equalsIgnoreCase(text)) {
					option.click();
					 BaseTest.getLogger(WebDriverUtility.class).info("Option with text '" + text + "' selected");
					
					optionFound = true;
					break;
				}
			}

			if (!optionFound) {
				BaseTest.getErrorLogger().error("No option found with text: " + text);
				
			}
		} catch (Exception e) {
			BaseTest.getErrorLogger().error("An error occurred while selecting the dropdown option by text", e);
			throw e;
		}
	}
	
	
	/**
	 * Captures a toast message that contains the expected text fragment within the given timeout.
	 * 
	 * @param driver           The WebDriver instance used to find the toast element.
	 * @param timeoutInSeconds The timeout in seconds to wait for the toast message.
	 * @param expectedTextFragment A fragment of the expected text in the toast message.
	 * @return The text of the toast message if found; otherwise, null.
	 */

	public String captureToastMessage(WebDriver driver, String timeoutInSeconds, String expectedTextFragment) {
	    try {
	    	 BaseTest.getLogger(WebDriverUtility.class).info("Attempting to capture toast message within " + timeoutInSeconds + " seconds.");
	        By toastLocator = By.xpath("//*[contains(@name,'" + expectedTextFragment + "')]");
	        WebElement toast = waitForElementPresence(toastLocator, timeoutInSeconds, driver);
	        String message = toast.getText();
	        BaseTest.getLogger(WebDriverUtility.class).info("Toast message captured: " + message);
	        return message;
	    } catch (Exception e) {
	        BaseTest.getErrorLogger().error("Failed to capture toast message: " + e.getMessage(), e);
	        return null;
	    }
	}

	/**
	 * This method will Highlight a particular WebElement
	 * 
	 * 
	 * @param element webelement should be capture
	 */
	public void highlightField(WebElement element) {
	    WebDriver driver = DriverManager.getWebDriver();
	    JavascriptExecutor js = (JavascriptExecutor) driver;
	    js.executeScript("arguments[0].style.border='3px solid yellow'", element);
	}

	/**
	 * This method performs a JavaScript click on a WebElement and includes logging and visibility checks.
	 * @param driver The WebDriver instance
	 * @param element The WebElement to be clicked
	 */
	public void javascriptClick( WebElement element,WebDriver driver) {
	    try {
	        // Check if the element is visible
	        if (element.isDisplayed() && element.isEnabled()) {
	            JavascriptExecutor js = (JavascriptExecutor) driver;
	            js.executeScript("arguments[0].click()", element);
	            BaseTest.getLogger(WebDriverUtility.class).info("Successfully performed JavaScript click on the element: " + element);
	          
	        } else {
	        	BaseTest.getErrorLogger().warn("The WebElement is not visible or enabled for JavaScript click: " + element);
	        }
	    } catch (Exception e) {
	    	BaseTest.getErrorLogger().error("An error occurred while performing JavaScript click on the WebElement: " + element, e);
	    	throw e;
	    }
	}

	/**
	 * This method will generate the modified system date and time
	 * 
	 * @return modified data
	 * @author Debasish
	 */
	public String getModiedDate() {
		Date d = new Date();
		String[] date = d.toString().split(" ");
		String month = date[1];
		String date1 = date[2];
		String time = date[3].replace(":", "-");
		String year = date[5];
		String ModifiedDate = date1 + " " + month + " " + year + " " + time;
		return ModifiedDate;
	}

	/**
	 * This method will create random number from 1 to 999
	 * @return random number
	 */
	public int random() {
	    int randomNumber = 0;
	    try {
	        Random r = new Random();
	        randomNumber = r.nextInt(1, 999); // Generates a random number between 1 and 999

	        BaseTest.getLogger(WebDriverUtility.class).info("Generated random number: " + randomNumber);
	    } catch (Exception e) {
	    	BaseTest.getErrorLogger().error("Failed to generate random number", e);
	       
	    }
	    return randomNumber;
	}

	/**
	 * This method will create random string
	 * @param length length of the character
	 * @return string data randomly
	 */
	public String randomString(int length) {
	    String alphabet = "abcdefghijklmnopqrstuvwxyz";
	    Random r = new Random();
	    StringBuilder builder = new StringBuilder(length);
	    for (int i = 0; i < length; i++) {
	        int index = r.nextInt(alphabet.length());
	        builder.append(alphabet.charAt(index));
	    }
	    return builder.toString();
	}

	/**
	 * This method will upload file
	 */
	/*public void fileUpload(String filepath) {
		Robot r;
		try {
			r = new Robot();
			StringSelection ss = new StringSelection(filepath);
			Toolkit.getDefaultToolkit().getSystemClipboard().setContents(ss, null);
			r.delay(5000);
			r.keyPress(KeyEvent.VK_CONTROL);
			r.keyPress(KeyEvent.VK_C);
			r.keyRelease(KeyEvent.VK_CONTROL);
			r.keyRelease(KeyEvent.VK_C);
			r.keyPress(KeyEvent.VK_CONTROL);
			r.keyPress(KeyEvent.VK_V);
			r.keyRelease(KeyEvent.VK_CONTROL);
			r.keyRelease(KeyEvent.VK_V);
			r.keyPress(KeyEvent.VK_ENTER);
			r.keyRelease(KeyEvent.VK_ENTER);
		} catch (AWTException e) {

			errorLogger.error("AWTException occured while creating RObot class object", e);
		}

	}*/

	 private static final Faker faker = new Faker();

	 /**
	  * Generates a random first name using the Faker library.
	  *
	  * @return A randomly generated first name as a {@link String}.
	  */
	public String genearteRandomFirstname() {
		return faker.name().firstName();
	}

	/**
	 * Generates a random last name using the Faker library.
	 *
	 * @return A randomly generated first name as a {@link String}.
	 */
	public String genearteRandomLastname() {
		return faker.name().lastName();
	}

	/**
	 * Generates a random email ID using the Faker library.
	 * The email is constructed using a randomly generated username and domain.
	 *
	 * @return A randomly generated email address as a {@link String}.
	 */
	public String generateRandomEmail() {
	    
	    String username = faker.name().username().replaceAll("\\s+", "").toLowerCase();
	    String domain = faker.internet().domainName();
	    return username + "@" + domain;
	}
	
	/**
     * Long presses the source element and drags it to the destination element using mobile:dragGesture.
     *
     * @param driver                Appium driver
     * @param sourceElement         The element to start dragging from
     * @param destinationElement    The element to drop onto
     * @param longPressDurationMillis Duration to hold before drag starts (in milliseconds)
     */
    public static void longPressAndDragAndDrop(AppiumDriver driver, WebElement sourceElement, WebElement destinationElement, int longPressDurationMillis) {
        try {
            RemoteWebElement source = (RemoteWebElement) sourceElement;
            RemoteWebElement destination = (RemoteWebElement) destinationElement;
 
            // Step 1: Get coordinates of destination element
            int endX = destination.getLocation().getX() + (destination.getSize().getWidth() / 2);
            int endY = destination.getLocation().getY() + (destination.getSize().getHeight() / 2);
 
            // Step 2: Perform drag gesture from source to destination
            driver.executeScript("mobile: dragGesture", ImmutableMap.of(
                    "elementId", source.getId(),
                    "endX", endX,
                    "endY", endY,
                    "duration", longPressDurationMillis // optional: how long to press before moving
            ));
 
        } catch (Exception e) {
            BaseTest.getErrorLogger().error("Failed to perform long press and drag-and-drop action using dragGesture.", e);
            throw e;
        }
    }
 
 
    /**
     * Scrolls to an element identified by resource ID using Android UIAutomator's scrollIntoView.
     *
     * @param resourceId the resource ID of the element to scroll to
     * @param driver     the WebDriver instance to use
     * @return the WebElement if found; otherwise null
     */
     public WebElement scrollToElementByResourceId(String resourceId, WebDriver driver) {
         try {
             BaseTest.getLogger(WebDriverUtility.class).info("Scrolling to element with resource ID: " + resourceId);
             String uiSelector = "new UiScrollable(new UiSelector().scrollable(true))"
                     + ".scrollIntoView(new UiSelector().resourceId(\"" + resourceId + "\"))";
             WebElement element = driver.findElement(AppiumBy.androidUIAutomator(uiSelector));
             BaseTest.getLogger(WebDriverUtility.class).info("Element found and scrolled to with resource ID: " + resourceId);
             return element;
         } catch (Exception e) {
             BaseTest.getErrorLogger().error("Failed to scroll to element with resource ID: " + resourceId, e);
             return null;
         }
     }
     
     
     /**
      * Scrolls to an element identified by XPath using JavaScript execution.
      *
      * @param xpath the XPath of the element to scroll to
      * @param driver the WebDriver instance to use
      * @return the WebElement if found; otherwise null
      */
     public WebElement scrollToElementByXPath(String xpath, WebDriver driver) {
         try {
             BaseTest.getLogger(WebDriverUtility.class).info("Scrolling to element with XPath: " + xpath);
             WebElement element = driver.findElement(By.xpath(xpath));
             ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", element);
             BaseTest.getLogger(WebDriverUtility.class).info("Element found and scrolled to with XPath: " + xpath);
             return element;
         } catch (Exception e) {
             BaseTest.getErrorLogger().error("Failed to scroll to element with XPath: " + xpath, e);
             return null;
         }
     }
  
     /**
      * Performs a long press gesture on a given element for the specified duration.
      *
      * @param driver            AppiumDriver instance
      * @param element           The target element to long press
      * @param durationInMillis  Duration of the long press in milliseconds (e.g., 2000 for 2 seconds)
      */
  
     public void longPressElement(AppiumDriver driver, WebElement element,int durationInMillis) {
         try {
             BaseTest.getLogger(WebDriverUtility.class).info("Attempting to long press on the element.");
  
             driver.executeScript("mobile: longClickGesture", ImmutableMap.of(
                     "elementId", ((RemoteWebElement) element).getId(),
                     "duration", durationInMillis
             ));
  
             BaseTest.getLogger(WebDriverUtility.class).info("Successfully performed long press on the element.");
         } catch (Exception e) {
             BaseTest.getErrorLogger().error("Failed to perform long press on the element.", e);
             throw e;
         }
     }
  
  
     /**
 	 * Generates a random dish name using the Faker library.
 	 * <p>
 	 * This method uses {@code faker.food().dish()} to return a realistic
 	 * restaurant-style food item, such as "Chicken Alfredo" or "Beef Tacos".
 	 * It is useful for test data generation in restaurant or food delivery applications.
 	 *
 	 * @return A randomly generated dish name as a {@code String}.
 	 */
 	
 	 public  String getRandomDishName() {
 	        return faker.food().dish();
 	    }
 	
  
 	 	/**
 	     * Generates a random product code with only uppercase letters and digits.
 	     * Example format: ABC123DE45
 	     */
 	    public static String generateRandomProductCode() {
 	        // Format: 3 letters + 3 digits + 2 letters + 2 digits (can be customized)
 	        return faker.bothify("???###??##").toUpperCase();
 	    }
    
 	   /**
 		  * Generates a random 10-digit mobile number that starts with digits commonly used
 		  * in Indian mobile numbers (i.e., 6, 7, 8, or 9).
 		  * <p>
 		  * The first digit is randomly selected between 6 and 9, and the remaining 9 digits
 		  * are randomly generated to form a valid-looking mobile number.
 		  * This is useful for generating test data for mobile number input fields.
 		  *
 		  * @return A randomly generated 10-digit mobile number as a {@code String}.
 		  */
 		
 		 public static String generateRandomMobileNumber() {
 		        Random random = new Random();
 	 
 		        // Start with digits between 6-9 (common in Indian numbers)
 		        int firstDigit = 6 + random.nextInt(4); // 6, 7, 8, or 9
 	 
 		        // Generate remaining 9 digits
 		        long remainingDigits = 100000000L + (long)(random.nextDouble() * 900000000L);
 	 
 		        return firstDigit + String.valueOf(remainingDigits);
 		    }

 		public void handleLocationPermission() {
 		    try {
 		        WebDriverWait wait = new WebDriverWait(DriverManager.getMobileDriver(), Duration.ofSeconds(10));

 		        // Wait for alert to appear
 		        wait.until(ExpectedConditions.alertIsPresent());

 		        // Try the buttons by name
 		        String[] options = {"Allow While Using App", "Allow Once", "Don’t Allow"};

 		        for (String option : options) {
 		            try {
 		                DriverManager.getMobileDriver()
 		                    .findElement(By.xpath("//XCUIElementTypeButton[@name='" + option + "']"))
 		                    .click();
 		                System.out.println("Clicked on: " + option);
 		                return;
 		            } catch (Exception ignore) {}
 		        }

 		        System.out.println("Alert appeared but no expected button was found.");

 		    } catch (Exception e) {
 		        System.out.println("No iOS location permission popup appeared.");
 		    }
 		}




public void longPressElementIOS(AppiumDriver driver, WebElement element,int durationInMillis) {
	 {
try {
       BaseTest.getLogger(WebDriverUtility.class).info("Attempting to long press on the element (iOS).");

       // Appium expects duration in SECONDS (float), not milliseconds
       double durationInSeconds = durationInMillis / 1000.0;

       driver.executeScript("mobile: touchAndHold", ImmutableMap.of(
               "element", ((RemoteWebElement) element).getId(),
               "duration", durationInSeconds
       ));

       BaseTest.getLogger(WebDriverUtility.class).info("Successfully performed long press on the element (iOS).");
   } catch (Exception e) {
       BaseTest.getErrorLogger().error("Failed to perform long press on the element (iOS).", e);
       throw e;
   }
	 }}

public void swipeElementRightToLeftusingExecuteScript(AppiumDriver driver, WebElement element, String platformType) {
	if(platformType.equalsIgnoreCase("android"))
	{
    try {
    	BaseTest.getLogger(WebDriverUtility.class).info("Attempting to swipe element from right to left.");

        driver.executeScript("mobile: swipeGesture", ImmutableMap.of(
                "elementId", ((RemoteWebElement) element).getId(),
                "direction", "left",
                "percent", 0.75 // Swipes 75% of the element's width
        ));

        BaseTest.getLogger(WebDriverUtility.class).info("Successfully performed swipe from right to left on the element.");
    } catch (Exception e) {
    	BaseTest.getErrorLogger().error("Failed to perform swipe from right to left on the element.", e);
    	throw e;
    }
	}
	else {
		 try {
		        BaseTest.getLogger(WebDriverUtility.class)
		                .info("Attempting to swipe element from right to left (iOS).");

		        driver.executeScript("mobile: swipe", ImmutableMap.of(
		                "elementId", ((RemoteWebElement) element).getId(),
		                "direction", "left"
		        ));

		        BaseTest.getLogger(WebDriverUtility.class)
		                .info("Successfully performed swipe from right to left on the element (iOS).");
		    } catch (Exception e) {
		        BaseTest.getErrorLogger()
		                .error("Failed to perform swipe from right to left on the element (iOS).", e);
		        throw e;
		    }
		
		
	}
}

}



