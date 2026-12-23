package com.egypt.utills;

import java.io.File;
//import java.io.IOException;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

import org.apache.commons.io.FileUtils;
import org.jspecify.annotations.Nullable;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.HasCapabilities;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WrapsDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.interactions.Interactive;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.Wait;
import org.openqa.selenium.support.ui.WebDriverWait;

public class BaseClass {
	private static final ThreadLocal<WebDriver> DRIVER_TL = new ThreadLocal<>();

	private static final WebDriver THREAD_LOCAL_PROXY = createThreadLocalDriverProxy();

	/**
	 * ThreadLocal-delegating WebDriver proxy kept on the legacy static `driver` field so
	 * every step/page class referencing `BaseClass.driver` automatically uses its own thread's
	 * browser session during parallel execution.
	 */
	public static WebDriver driver = THREAD_LOCAL_PROXY;

	Alert alert;
	JavascriptExecutor js;
	Select s;
	TakesScreenshot ts;
	Actions actions;
	
	int milliSeconds= 5000;

	private static WebDriver createThreadLocalDriverProxy() {
		return (WebDriver) Proxy.newProxyInstance(
				BaseClass.class.getClassLoader(),
				new Class<?>[] {
						WebDriver.class,
						JavascriptExecutor.class,
						TakesScreenshot.class,
						HasCapabilities.class,
						Interactive.class,
						WrapsDriver.class
				},
				(proxy, method, args) -> {
					String name = method.getName();
					if ("getWrappedDriver".equals(name)) {
						return DRIVER_TL.get();
					}
					if ("toString".equals(name)) {
						WebDriver target = DRIVER_TL.get();
						return target == null ? "ThreadLocalWebDriverProxy[null]" : target.toString();
					}
					if ("hashCode".equals(name)) {
						WebDriver target = DRIVER_TL.get();
						return target == null ? System.identityHashCode(proxy) : target.hashCode();
					}
					if ("equals".equals(name) && args != null && args.length == 1) {
						if (proxy == args[0]) {
							return true;
						}
						WebDriver target = DRIVER_TL.get();
						return target != null && target.equals(args[0]);
					}
					WebDriver target = DRIVER_TL.get();
					if (target == null) {
						throw new IllegalStateException(
								"WebDriver is not initialized for thread [" + Thread.currentThread().getName()
										+ "]. Ensure browserLaunch() is called before interacting with driver.");
					}
					try {
						return method.invoke(target, args);
					} catch (InvocationTargetException e) {
						throw e.getTargetException();
					}
				});
	}

	public static WebDriver getDriver() {
		return DRIVER_TL.get();
	}

	public static void setDriver(WebDriver webDriver) {
		if (webDriver == null) {
			DRIVER_TL.remove();
		} else {
			DRIVER_TL.set(webDriver);
		}
		driver = THREAD_LOCAL_PROXY;
	}

	public static void quitDriver() {
		WebDriver current = DRIVER_TL.get();
		DRIVER_TL.remove();
		if (current != null) {
			try {
				current.quit();
			} catch (Exception e) {
				System.out.println("Browser already closed: " + e.getMessage());
			}
		}
	}
	//Create Cell 
//	public void createCellAndSetData(String sheetName, int rownum, int cellnum, String data) throws IOException {
//		File file = new File(
//				"C:\\Users\\User\\eclipse-workspacemagi\\MavenProject_9_30Am\\Excel Sheet\\place order.xlsx");
//		FileInputStream fileInputStream = new FileInputStream(file);
//		Workbook workbook = new XSSFWorkbook(fileInputStream);
//		Sheet sheet = workbook.getSheet(sheetName);
//		Row row = sheet.getRow(rownum);
//		Cell cell = row.createCell(cellnum);
//		cell.setCellValue(data);
//		FileOutputStream fileOutputStream = new FileOutputStream(file);
//		workbook.write(fileOutputStream);
//		workbook.close();
//
//	}
//	
//	// Update Cell Value
//	public void updateCellData(String sheetName, int rownum, int cellnum, String oldData, String newData)
//			throws IOException {
//		File file = new File(
//				"C:\\Users\\Velmurugan\\eclipse-workspace\\FrameworkClass930AMBatch\\Excel Sheet\\TestData.xlsx");
//		FileInputStream fileInputStream = new FileInputStream(file);
//		Workbook workbook = new XSSFWorkbook(fileInputStream);
//		Sheet sheet = workbook.getSheet(sheetName);
//		Row row = sheet.getRow(rownum);
//		Cell cell = row.getCell(cellnum);
//		String value = cell.getStringCellValue();
//		if (value.equals(oldData)) {
//			cell.setCellValue(newData);
//		}
//		FileOutputStream fileOutputStream = new FileOutputStream(file);
//		workbook.write(fileOutputStream);
//	}
//	
//	// Get the Cell Data
//	public static String getCellData(String sheetName, int rownum, int cellnum) throws IOException, InterruptedException {
//		String res = null;
//		File file = new File(
//				"C:\\Users\\User\\eclipse-workspacemagi\\MavenProject_9_30Am\\Excel Sheet\\place order.xlsx");
//		FileInputStream fileInputStream = new FileInputStream(file);
//		Workbook workbook = new XSSFWorkbook(fileInputStream);
//		Sheet sheet = workbook.getSheet(sheetName);
//		Row row = sheet.getRow(rownum);
//		Cell cell = row.getCell(cellnum);
//		CellType cellType = cell.getCellType();
//		switch (cellType) {
//		case STRING:
//			res = cell.getStringCellValue();
//
//			break;
//		case NUMERIC:
//			if (DateUtil.isCellDateFormatted(cell)) {
//				Date dateCellValue = cell.getDateCellValue();
//				SimpleDateFormat dateForma = new SimpleDateFormat("dd-MMM-yy");
//				res = dateForma.format(dateCellValue);
//			} else {
//				double numericCellValue = cell.getNumericCellValue();
//
//				long round = Math.round(numericCellValue);
//				if (round == numericCellValue) {
//					res = String.valueOf(round);
//				} else {
//					res = String.valueOf(numericCellValue);
//				}
//
//			}
//
//			break;
//
//		default:
//			break;
//		}
//		return res;
//	}
	//1. Chrome Driver (ThreadLocal isolated for parallel execution; supports -Dheadless=true and CI=true for CI/CD)
		public static void browserLaunch() {
			if (getDriver() != null) {
				quitDriver();
			}
			ChromeOptions options = new ChromeOptions();
			boolean headless = isHeadlessMode();
			if (headless) {
				options.addArguments(
						"--headless=new",
						"--window-size=1920,1080",
						"--window-position=0,0",
						"--force-device-scale-factor=1",
						"--no-sandbox",
						"--disable-dev-shm-usage",
						"--disable-gpu",
						"--disable-extensions",
						"--disable-notifications",
						"--disable-popup-blocking",
						"--disable-background-timer-throttling",
						"--disable-renderer-backgrounding",
						"--disable-backgrounding-occluded-windows",
						"--remote-allow-origins=*");
			}
			setDriver(new ChromeDriver(options));
			int pageLoadSec = headless
					? Math.max(90, ConfigReader.getInt("wait.pageload"))
					: Math.max(60, ConfigReader.getInt("wait.pageload"));
			getDriver().manage().timeouts().pageLoadTimeout(Duration.ofSeconds(pageLoadSec));
			getDriver().manage().timeouts().scriptTimeout(Duration.ofSeconds(headless ? 60 : 45));
			if (headless) {
				getDriver().manage().window().setSize(new Dimension(1920, 1080));
			}
		}

		public static boolean isHeadlessMode() {
			return "true".equalsIgnoreCase(System.getProperty("headless", "false"))
					|| "true".equalsIgnoreCase(System.getenv("CI"));
		}

	//2. get Url (retries once on transient CI/QA timeout or connection blip)
		public static void enterApplnUrl(String url) {
			try {
				getDriver().get(url);
			} catch (WebDriverException firstFailure) {
				try {
					((JavascriptExecutor) getDriver()).executeScript("window.stop();");
				} catch (Exception ignored) {
				}
				try {
					Thread.sleep(2000);
				} catch (InterruptedException ie) {
					Thread.currentThread().interrupt();
				}
				getDriver().get(url);
			}
		}

		
	//3. maximize (uses explicit 1920x1080 in headless/CI because window().maximize() shrinks headless Linux Chrome to 800x600)
		public static void maximizeWindow() {
			if (isHeadlessMode()) {
				getDriver().manage().window().setSize(new Dimension(1920, 1080));
			} else {
				getDriver().manage().window().maximize();
			}
		}

	//4.sendkeys
		public  void elementSendKeys(WebElement element, String data) {
			webdriverWait(20, element);
			try {
				element.sendKeys(data);
			} catch (ElementNotInteractableException e) {
				scrollElementToCenter(element);
				element.sendKeys(data);
			}

		}

	//5.Click
		public  void elementClick(WebElement element) {
			try {
				clickableOfElementWait(15, element);
			} catch (TimeoutException e) {
				webdriverWait(15, element);
			}
			if (displayedMethod(element) && enabledMethod(element)) {
				try {
					element.click();
				} catch (ElementNotInteractableException e) {
					scrollElementToCenter(element);
					jsClick(element);
				}
			}

		}

	//6. Get title
		public String getTitle() {
			return getDriver().getTitle();
		}

	//7. find the locator by Id
		public WebElement findLocatorById(String attributeValue) {
			return getDriver().findElement(By.id(attributeValue));
		}

	//8. find the locator by Name
		public WebElement findLocatorByName(String attributeValue) {
			return getDriver().findElement(By.name(attributeValue));
		}

	//9.find the locator by ClassName
		public WebElement findLocatorByClassName(String attributeValue) {
			return getDriver().findElement(By.className(attributeValue));
		}

	//10. find the locator by Xpath
		public  WebElement findLocatorByXpath(String exp) {
			return getDriver().findElement(By.xpath(exp));
		}

	//11. Current Url
		public String getApplnUrl() {
			return getDriver().getCurrentUrl();
		}

	//12. Close Window
		public static void closeWindow() {
			quitDriver();
		}

	//13. Get Text
		public String elementGetText(WebElement element) {
			webdriverWait(10, element);
			String text = element.getText();
			System.out.println(text);
			return text;
		}

	//14. Attribute Value
	//99%-->value is fixed
		public String getDomProperty(WebElement element) {
			webdriverWait(10, element);
			String domProperty = element.getDomProperty("value");
			return domProperty;
		}

		// 1%-->value is NOT fixed
		public String getDomProperty(WebElement element, String attributeName) {
			String domProperty = element.getDomProperty(attributeName);
			return domProperty;
		}

		// 16. Alert accept
		public void alertDriverAccept() {
			Alert localAlert = getDriver().switchTo().alert();
			localAlert.accept();

		}

		//16.1 Atert Accept
//		public static String getAlertMsg() {
//
//			String msg = null;
//
//			try {
//				Alert alert1 = driver.switchTo().alert();
//				msg = alert1.getText();
//				alert1.accept();
//			} catch (Exception e) {
//				msg = null;
//			}
//
//			System.out.println("Alert Msg: " + msg);
//
//			return msg;
//
//		}
		// 17. Alert dismiss

		public void alertDriverDismiss() {
			Alert localAlert = getDriver().switchTo().alert();
			localAlert.dismiss();
		}

		// 18. Select By Visisble Text
		public void selectByVisiableText(WebElement dropdown, String visibleText) {
			webdriverWait(10, dropdown);
			if (displayedMethod(dropdown) && enabledMethod(dropdown)) {
				s = new Select(dropdown);
				s.selectByVisibleText(visibleText);
			}

		}

		// 19. SelectByValue
		public void selectByValue(WebElement dropdown, String value) {
			webdriverWait(10, dropdown);
			if (displayedMethod(dropdown) && enabledMethod(dropdown)) {
				s = new Select(dropdown);
				s.selectByValue(value);
			}

		}
		// 20. selectByIndex

		public void selectByIndex(WebElement dropdown, int index) {
			webdriverWait(10, dropdown);
			if (displayedMethod(dropdown) && enabledMethod(dropdown)) {
				s = new Select(dropdown);
				s.selectByIndex(index);
			}

		}

		// 21. JS insert Value
		public void jsInsertValue(WebElement element, String data) {
			webdriverWait(10, element);

			JavascriptExecutor localJs = (JavascriptExecutor) getDriver();
			localJs.executeScript("arguments[0].setAttribute('value', '" + data + "')", element);

		}

		// 22. JS click
		public void jsClick(WebElement element) {

			JavascriptExecutor localJs = (JavascriptExecutor) getDriver();
			localJs.executeScript("arguments[0].click()", element);
		}

		// 23. Frame Using by Index
		public void frameIndex(int index) {

			getDriver().switchTo().frame(index);
		}

		// 24. Frame Using by name
		public void frameName(String name) {
			getDriver().switchTo().frame(name);

		}

		// 25. Frame Using by element
		public void frameElement(WebElement element) {
			getDriver().switchTo().frame(element);
		}
		// 26. Enabled

		public static boolean enabledMethod(WebElement element) {
			boolean enabled = element.isEnabled();
			return enabled;
		}

	//27. Selected
		public boolean selectedMethod(WebElement element) {
			boolean select = element.isSelected();
			return select;
		}
		// 28. Displayed

		public static boolean displayedMethod(WebElement element) {
			boolean display = element.isDisplayed();
			return display;
		}

		// 29. get all options
		public List<String> getAllOptions(WebElement ddn) {

			if (displayedMethod(ddn) && enabledMethod(ddn)) {

				List<String> li = new ArrayList<String>();
				s = new Select(ddn);
				List<WebElement> allOptions = s.getOptions();
				for (WebElement webElement : allOptions) {
					String text = webElement.getText();
					li.add(text);

				}
				return li;
			}
			;
			return null;
		}

		// 30. get all optons using value
		public List<String> getAllOptionsValue(WebElement ddn, String value) {
			webdriverWait(10, ddn);
			if (displayedMethod(ddn)&&enabledMethod(ddn)) {
				
			
			List<String> li = new ArrayList<String>();
			s = new Select(ddn);
			List<WebElement> allSelectedOptions = s.getOptions();
			for (WebElement webElement : allSelectedOptions) {
				@Nullable
				String attribute = webElement.getDomProperty(value);
				boolean b = li.add(attribute);

			}
			return li;
			}
			return null;
		}

		// 31. get first option

		public String getfirstOption(WebElement element) {
			if (displayedMethod(element) && enabledMethod(element)) {

				s = new Select(element);
				WebElement first = s.getFirstSelectedOption();
				String text = first.getText();
				return text;
			}
			return null;
		}

		// 32. impllicitly wait

		public static  void implicitlyWait(long sec) {

			getDriver().manage().timeouts().implicitlyWait(Duration.ofSeconds(sec));
		}
		
		// Thread sleep
		public void waitForSeconds() {
	        try {
	            Thread.sleep(milliSeconds); // converting seconds to milliseconds
	        } catch (InterruptedException e) {
	            e.printStackTrace();
	        }
	    }

		// 33. WebdriveWait (auto-scales normal waits up to wait.explicit in headless/CI mode)

		public  WebElement webdriverWait(long sec, WebElement element) {
			long effectiveSec = (isHeadlessMode() && sec >= 5) ? Math.max(sec, getExplicitTimeout()) : sec;
			WebDriverWait wait = new WebDriverWait(getDriver(), Duration.ofSeconds(effectiveSec));
			WebElement time = wait.until(ExpectedConditions.visibilityOf(element));
			return time;
		}
		
		//33.1. Webdriver Wait to be click
		
		public WebElement clickableOfElementWait(long sec, WebElement element) {
			long effectiveSec = (isHeadlessMode() && sec >= 5) ? Math.max(sec, getExplicitTimeout()) : sec;
			WebDriverWait wait = new WebDriverWait(getDriver(), Duration.ofSeconds(effectiveSec));
			return wait.until(ExpectedConditions.elementToBeClickable(element));
		}

		// 34. FluentWait
		public void fluentWait(long sec, long sec1) {
			Wait wait = new FluentWait(getDriver()).withTimeout(Duration.ofSeconds(sec)).pollingEvery(Duration.ofSeconds(sec1))
					.ignoring(Throwable.class);
		}

	//35. deselectbyIndex
		public void deselectByIndex(WebElement element, int index) {
			webdriverWait(10, element);
			if (displayedMethod(element)&&enabledMethod(element)) {
				
			
			s = new Select(element);
			s.deselectByIndex(index);
			}
		}

		// 36. deselectbyValue
		public void deselectByValue(WebElement element, String value) {
			webdriverWait(10, element);
			if (displayedMethod(element)&&enabledMethod(element)) {
			s = new Select(element);
			s.deselectByValue(value);
			}
		}

		// 37. deselectbyVisibleText
		public void deselectByVisibleText(WebElement element, String text) {
			webdriverWait(10, element);
			if (displayedMethod(element)&&enabledMethod(element)) {
			s = new Select(element);
			s.deselectByVisibleText(text);
			}
		}

		// 38. deselectAll
		public void deselectAll(WebElement element) {
			webdriverWait(10, element);
			if (displayedMethod(element)&&enabledMethod(element)) {
			s = new Select(element);
			s.deselectAll();
			}
		}

		// 39. clear
		public void clear(WebElement element) {
			webdriverWait(10, element).clear();
		}

		// 40. screenshot (cross-platform path for Windows & Linux CI/CD)
		public void getScreenShot(String name) throws IOException {

			TakesScreenshot localTs = (TakesScreenshot) getDriver();
			File screenshotAs = localTs.getScreenshotAs(OutputType.FILE);
			File destDir = new File("target", "screenshots");
			if (!destDir.exists()) {
				destDir.mkdirs();
			}
			FileUtils.copyFile(screenshotAs, new File(destDir, name + ".png"));
			
		}

		// 41. single element screenshot
		public void getScreenShotElement(WebElement element, String name, String formate) throws IOException {
			webdriverWait(20, element);
			Date date = new Date();
			SimpleDateFormat simple = new SimpleDateFormat(formate);
			File screenshotAs = element.getScreenshotAs(OutputType.FILE);
//			FileUtils.copyFile(screenshotAs,
//					new File("C:\\Users\\User\\eclipse-workspacemagi\\OMRBranchSeleniumTasks_Mahendran\\"+name+".png"));
			//FileUtils.copyFile(screenshotAs, System.getProperty("user.dir") +simple.format(date)+".png");
			
		}

		// 42. MouseOverActions
		public void moveToElement(WebElement element) {
			webdriverWait(20, element);
			new Actions(getDriver()).moveToElement(element).perform();
		}

		// 43. dragAndDrop
		public void dragAndDrop(WebElement element, WebElement element2) {
			webdriverWait(20, element);
			new Actions(getDriver()).dragAndDrop(element, element2).perform();
		}

		// 44. RightClick
		public void rightClick(WebElement element) {
			webdriverWait(20, element);
			new Actions(getDriver()).contextClick(element).perform();
		}

		// 45.doubleClick
		public void doubleClick(WebElement element) {
			webdriverWait(20, element);
			new Actions(getDriver()).doubleClick(element).perform();
		}

		// 46. sendkey with enter
		public void sendKeysAndEnter(WebElement element, String text) {
			webdriverWait(20, element);
			if (enabledMethod(element) && displayedMethod(element)) {
				element.sendKeys(text+ Keys.ENTER);
			}

		}

		// 47. Navigation Commands
		public void goToUrl(String url) {
			getDriver().navigate().to(url);
		}

		public void back() {
			getDriver().navigate().back();
		}

		public void forward() {
			getDriver().navigate().forward();
		}

		public void refresh() {
			getDriver().navigate().refresh();
		}

		// 48. Scroll down and Scroll up
		public void scrollDownAndScrollUp(boolean con, WebElement element) {
			JavascriptExecutor localJs = (JavascriptExecutor) getDriver();
			localJs.executeScript("arguments[0].scrollIntoView(" + con + ")", element);
		}
		// 49. Window Handle

		public String ParentWindow() {
			return getDriver().getWindowHandle();
		}

		public Set<String> allWindows() {
			return getDriver().getWindowHandles();
		}

		public boolean windowHandle() {
			String windowHandle = ParentWindow();
			Set<String> windowHandles = allWindows();
			for (String string : windowHandles) {
				if (!windowHandle.equals(string)) {
					getDriver().switchTo().window(string);
					return true;
				}
			}
			return false;
		}

		// 50. CI/CD Explicit & FluentWait helpers (configurable via config.properties / -D CLI)

		private int getConfigIntOrDefault(String key, int fallback) {
			try {
				return ConfigReader.getInt(key);
			} catch (Exception e) {
				return fallback;
			}
		}

		public int getExplicitTimeout() {
			return getConfigIntOrDefault("wait.explicit", 20);
		}

		public int getFluentTimeout() {
			int configured = getConfigIntOrDefault("wait.fluent",
					getConfigIntOrDefault("wait.fluent.timeout", 25));
			return isHeadlessMode() ? Math.max(configured, getExplicitTimeout()) : configured;
		}

		public long getFluentPollingMs() {
			return getConfigIntOrDefault("wait.fluent.polling.ms", 300);
		}

		public int getPageLoadTimeout() {
			int configured = getConfigIntOrDefault("wait.pageload",
					getConfigIntOrDefault("wait.pageLoad", 30));
			return isHeadlessMode() ? Math.max(configured, 60) : configured;
		}

		public WebDriverWait explicitWaitDriver() {
			return explicitWaitDriver(getExplicitTimeout());
		}

		public WebDriverWait explicitWaitDriver(long timeoutSec) {
			long effectiveSec = (isHeadlessMode() && timeoutSec >= 5)
					? Math.max(timeoutSec, getExplicitTimeout())
					: timeoutSec;
			return new WebDriverWait(getDriver(), Duration.ofSeconds(effectiveSec));
		}

		public FluentWait<WebDriver> fluentWaitFor() {
			return fluentWaitFor(getFluentTimeout(), getFluentPollingMs());
		}

		public FluentWait<WebDriver> fluentWaitFor(long timeoutSec, long pollingMs) {
			return new FluentWait<>(getDriver())
					.withTimeout(Duration.ofSeconds(timeoutSec))
					.pollingEvery(Duration.ofMillis(pollingMs))
					.ignoring(NoSuchElementException.class)
					.ignoring(StaleElementReferenceException.class)
					.ignoring(ElementClickInterceptedException.class)
					.ignoring(ElementNotInteractableException.class);
		}

		public <T> T waitUntilFluent(Function<WebDriver, T> condition) {
			return fluentWaitFor().until(condition);
		}

		public WebElement waitForVisibleLocator(By locator) {
			return explicitWaitDriver().until(ExpectedConditions.visibilityOfElementLocated(locator));
		}

		public WebElement waitForClickableLocator(By locator) {
			return explicitWaitDriver().until(ExpectedConditions.elementToBeClickable(locator));
		}

		public void scrollElementToCenter(WebElement element) {
			JavascriptExecutor localJs = (JavascriptExecutor) getDriver();
			localJs.executeScript(
					"arguments[0].scrollIntoView({behavior: 'instant', block: 'center', inline: 'nearest'});",
					element);
		}

		public void waitForPageReady() {
			By spinners = By.cssSelector(".ant-spin-spinning");
			fluentWaitFor(getPageLoadTimeout(), getFluentPollingMs()).until(d -> {
				Object state = ((JavascriptExecutor) d).executeScript("return document.readyState");
				if (!"complete".equals(state)) {
					return false;
				}
				for (WebElement spinner : d.findElements(spinners)) {
					try {
						if (displayedMethod(spinner)) {
							return false;
						}
					} catch (StaleElementReferenceException ignored) {
						return false;
					}
				}
				return true;
			});
		}

		public void waitForAntSpinnersToDisappear() {
			By spinners = By.cssSelector(".ant-spin-spinning");
			try {
				fluentWaitFor(getExplicitTimeout(), 250).until(d -> {
					for (WebElement spinner : d.findElements(spinners)) {
						try {
							if (displayedMethod(spinner)) {
								return false;
							}
						} catch (StaleElementReferenceException ignored) {
							return false;
						}
					}
					return true;
				});
			} catch (TimeoutException ignored) {
			}
		}

		public void safeClickLocator(By locator) {
			fluentWaitFor().withMessage("safeClickLocator timed out for: " + locator).until(d -> {
				try {
					WebElement el = d.findElement(locator);
					if (!displayedMethod(el) || !enabledMethod(el)) {
						return false;
					}
					scrollElementToCenter(el);
					try {
						el.click();
					} catch (ElementClickInterceptedException e) {
						jsClick(el);
					}
					return true;
				} catch (StaleElementReferenceException e) {
					return false;
				}
			});
		}

		public void safeTypeLocator(By locator, String value) {
			fluentWaitFor().withMessage("safeTypeLocator timed out for: " + locator).until(d -> {
				try {
					WebElement el = d.findElement(locator);
					if (!displayedMethod(el) || !enabledMethod(el)) {
						return false;
					}
					scrollElementToCenter(el);
					el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
					if (value != null && !value.isEmpty()) {
						el.sendKeys(value);
					}
					return true;
				} catch (StaleElementReferenceException e) {
					return false;
				}
			});
		}

		public String waitForToastMessage(int timeoutSec) {
			By toastLocator = By.xpath(
					"//div[contains(@class,'ant-message-notice') or contains(@class,'ant-notification-notice') or (@role='alert' and contains(@class,'ant-alert'))]");
			try {
				return fluentWaitFor(timeoutSec, 200).until(d -> {
					StringBuilder sb = new StringBuilder();
					for (WebElement notice : d.findElements(toastLocator)) {
						try {
							if (displayedMethod(notice)) {
								String text = notice.getText().trim();
								if (!text.isEmpty() && !sb.toString().contains(text)) {
									sb.append(text).append(' ');
								}
							}
						} catch (StaleElementReferenceException ignored) {
						}
					}
					String combined = sb.toString().trim();
					return combined.isEmpty() ? null : combined;
				});
			} catch (TimeoutException e) {
				return "";
			}
		}

		public List<WebElement> waitForDropdownOptions(By optionsLocator, int timeoutSec) {
			try {
				return fluentWaitFor(timeoutSec, 250).until(d -> {
					List<WebElement> opts = d.findElements(optionsLocator);
					for (WebElement opt : opts) {
						try {
							String title = opt.getDomAttribute("title");
							String text = (title != null && !title.trim().isEmpty()) ? title.trim() : opt.getText().trim();
							if (!text.isEmpty() && !text.equalsIgnoreCase("Select One") && !text.equalsIgnoreCase("SELECT")) {
								return opts;
							}
						} catch (StaleElementReferenceException ignored) {
						}
					}
					return null;
				});
			} catch (TimeoutException e) {
				return getDriver().findElements(optionsLocator);
			}
		}

		public void waitForTableSettled(By rowsLocator, By emptyLocator) {
			By spinners = By.cssSelector(".ant-spin-spinning");
			fluentWaitFor().withMessage("waitForTableSettled timed out for: " + rowsLocator).until(d -> {
				for (WebElement spinner : d.findElements(spinners)) {
					try {
						if (displayedMethod(spinner)) {
							return false;
						}
					} catch (StaleElementReferenceException ignored) {
						return false;
					}
				}
				return !d.findElements(rowsLocator).isEmpty() || !d.findElements(emptyLocator).isEmpty();
			});
		}

}
