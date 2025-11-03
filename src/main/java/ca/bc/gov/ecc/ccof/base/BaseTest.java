package ca.bc.gov.ecc.ccof.base;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

import org.apache.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;

import io.github.bonigarcia.wdm.WebDriverManager;

public abstract class BaseTest {

	protected ExtentReports extent;
	protected ExtentTest test;
	protected WebDriver driver;
	public static final String CRM_USERNAME;
	public static final String CRM_PASSWORD;
	public static final String QA_CRM_URL;
	public static final String UAT_CRM_URL;
	public static final String BROWSER;
	private static final String PROPERTY_FILE = System.getProperty("user.dir") + "//config.properties";
	protected static final Logger logger;
	private static final Properties properties;

	// Static initialization block
	static {
		logger = Logger.getLogger("CCOFCRM");
		properties = new Properties();
		FileInputStream fileInputStream = null;
		try {
			fileInputStream = new FileInputStream(PROPERTY_FILE);
			properties.load(fileInputStream);
		} catch (IOException e) {
			logger.error("Failed to load properties file: " + e.getMessage());
		}

		CRM_USERNAME = properties.getProperty("crm_username");
		CRM_PASSWORD = properties.getProperty("crm_password");
		QA_CRM_URL = properties.getProperty("qa_crm_url");
		UAT_CRM_URL = properties.getProperty("uat_crm_url");
		// Provide a safe default for browser to avoid NPE when property is missing
		BROWSER = properties.getProperty("browser", "chrome");
	}

	public void browserSetup(String browser, String url) {
		// Ensure browser string is safe
		String effectiveBrowser = (browser == null || browser.trim().isEmpty()) ? BROWSER : browser.trim();

		logger.info("Using browser: " + effectiveBrowser);

		if (effectiveBrowser.equalsIgnoreCase("chrome")) {
			WebDriverManager.chromedriver().setup();
			ChromeOptions options = new ChromeOptions();

			// Check if headless mode is enabled in config.properties
			String headless = properties.getProperty("headless");
			logger.info("Launching browser in headless mode: " + headless);

			if ("true".equalsIgnoreCase(headless)) {
				options.addArguments("--headless");
				options.addArguments("--disable-gpu");
				options.addArguments("--window-size=1920,1080");
				options.addArguments("--no-sandbox");
				options.addArguments("--disable-dev-shm-usage");
			}

			driver = new ChromeDriver(options);

		} else if (effectiveBrowser.equalsIgnoreCase("edge")) {
			WebDriverManager.edgedriver().setup();
			driver = new EdgeDriver();
		} else if (effectiveBrowser.equalsIgnoreCase("firefox")) {
			WebDriverManager.firefoxdriver().setup();
			driver = new FirefoxDriver();
		} else {
			logger.warn("Unsupported browser specified: " + effectiveBrowser + ". Falling back to Chrome.");
			WebDriverManager.chromedriver().setup();
			driver = new ChromeDriver();
		}

		// Only interact with driver if initialization succeeded
		if (driver != null) {
			try {
				driver.manage().window().maximize();
				String effectiveUrl = url;
				if (effectiveUrl == null || effectiveUrl.trim().isEmpty()) {
					if (QA_CRM_URL != null && !QA_CRM_URL.trim().isEmpty()) {
						effectiveUrl = QA_CRM_URL;
					} else if (UAT_CRM_URL != null && !UAT_CRM_URL.trim().isEmpty()) {
						effectiveUrl = UAT_CRM_URL;
					} else {
						effectiveUrl = "about:blank";
						logger.warn("No CRM URL configured. Defaulting to about:blank");
					}
				}
				driver.get(effectiveUrl);
			} catch (Exception e) {
				logger.error("Error during driver navigation: " + e.getMessage(), e);
			}
		} else {
			logger.error("WebDriver was not initialized for browser: " + effectiveBrowser);
		}
	}

	@BeforeMethod
	public void initDriver() {
		browserSetup(BROWSER, QA_CRM_URL);
	}

	@AfterMethod
	public void tearDown() {
		if (driver != null) {
			try {
				driver.quit();
			} catch (Exception e) {
				logger.warn("Exception while quitting driver: " + e.getMessage());
			}
		}
	}

}