package com.qa.webshop.core;

import com.qa.webshop.config.AppConfig;
import com.qa.webshop.config.ConfigLoader;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Thread-local WebDriver factory.
 *
 * Provides an isolated WebDriver instance per thread, enabling safe parallel
 * test execution without cross-thread contamination.
 *
 * Supports:
 * - Chrome, Firefox, Edge (local)
 * - Remote execution via Selenium Grid (Docker/cloud)
 * - Headless mode for CI pipelines
 */
public class DriverFactory {

    private static final Logger log = LogManager.getLogger(DriverFactory.class);

    // ThreadLocal ensures each parallel test thread gets its own driver instance
    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();

    private static final AppConfig config = ConfigLoader.getInstance().getConfig();

    // Grid URL for remote execution (set via env var in CI/Docker)
    private static final String GRID_URL = System.getenv("SELENIUM_GRID_URL");

    private DriverFactory() {
        // Utility class — instantiation not required
    }

    /**
     * Returns the WebDriver for the current thread.
     * Initializes if not already set.
     */
    public static WebDriver getDriver() {
        if (driverThreadLocal.get() == null) {
            throw new IllegalStateException(
                "WebDriver not initialized for thread: " + Thread.currentThread().getName() +
                ". Call initDriver() before accessing getDriver()."
            );
        }
        return driverThreadLocal.get();
    }

    /**
     * Initializes and binds a WebDriver to the current thread.
     * Called from BaseTest @BeforeMethod.
     *
     * @param browserName override browser (e.g., from DataProvider or CI flag)
     */
    public static void initDriver(String browserName) {
        if (driverThreadLocal.get() != null) {
            log.warn("Driver already initialized for thread {}. Quitting existing driver.",
                Thread.currentThread().getName());
            quitDriver();
        }

        // Remote Grid takes priority when SELENIUM_GRID_URL is set (Docker/CI)
        WebDriver driver = (GRID_URL != null && !GRID_URL.isBlank())
            ? createRemoteDriver(browserName)
            : createLocalDriver(browserName);

        configureBrowser(driver);
        driverThreadLocal.set(driver);
        log.info("WebDriver [{}] initialized for thread [{}]", browserName, Thread.currentThread().getName());
    }

    public static void initDriver() {
        String browser = System.getProperty("browser",
            config.getBrowser().getDefault() != null ? config.getBrowser().getDefault() : "chrome");
        initDriver(browser.toLowerCase());
    }

    /**
     * Tears down the driver for the current thread and removes the ThreadLocal reference.
     * Called from BaseTest @AfterMethod — critical for memory hygiene in parallel execution.
     */
    public static void quitDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver != null) {
            try {
                driver.quit();
                log.info("WebDriver quit for thread [{}]", Thread.currentThread().getName());
            } catch (Exception e) {
                log.error("Error while quitting WebDriver: {}", e.getMessage());
            } finally {
                driverThreadLocal.remove();
            }
        }
    }

    // =========================================================
    //  Local Driver Creation
    // =========================================================

    private static WebDriver createLocalDriver(String browserName) {
        return switch (browserName.toLowerCase()) {
            case "chrome"   -> createChromeDriver();
            case "firefox"  -> createFirefoxDriver();
            case "edge"     -> createEdgeDriver();
            default -> throw new IllegalArgumentException(
                "Unsupported browser: '" + browserName + "'. Supported: chrome, firefox, edge."
            );
        };
    }

    private static WebDriver createChromeDriver() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = buildChromeOptions();
        log.debug("Creating ChromeDriver with options: {}", options);
        return new ChromeDriver(options);
    }

    private static WebDriver createFirefoxDriver() {
        WebDriverManager.firefoxdriver().setup();
        FirefoxOptions options = new FirefoxOptions();
        if (config.getBrowser().isHeadless()) {
            options.addArguments("-headless");
        }
        options.addArguments("--width=1920", "--height=1080");
        log.debug("Creating FirefoxDriver with headless={}", config.getBrowser().isHeadless());
        return new FirefoxDriver(options);
    }

    private static WebDriver createEdgeDriver() {
        WebDriverManager.edgedriver().setup();
        EdgeOptions options = new EdgeOptions();
        if (config.getBrowser().isHeadless()) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1920,1080");
        log.debug("Creating EdgeDriver with headless={}", config.getBrowser().isHeadless());
        return new EdgeDriver(options);
    }

    private static ChromeOptions buildChromeOptions() {
        ChromeOptions options = new ChromeOptions();

        if (config.getBrowser().isHeadless()) {
            // Use new headless mode (Chrome 112+) — avoids detection issues
            options.addArguments("--headless=new");
        }

        // Stability & performance args for CI environments
        options.addArguments(
            "--window-size=1920,1080",
            "--disable-gpu",
            "--no-sandbox",                    // Required in Docker/Linux CI
            "--disable-dev-shm-usage",         // Overcome limited /dev/shm in Docker
            "--disable-extensions",
            "--disable-popup-blocking",
            "--disable-notifications",
            "--disable-infobars",
            "--ignore-certificate-errors",
            "--lang=en-US"
        );

        // Suppress Chrome's automation detection banner
        options.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
        options.setExperimentalOption("useAutomationExtension", false);

        // Prefs: disable password save prompts and download dialogs
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        options.setExperimentalOption("prefs", prefs);

        return options;
    }

    // =========================================================
    //  Remote Driver (Selenium Grid / Docker / Cloud)
    // =========================================================

    private static WebDriver createRemoteDriver(String browserName) {
        log.info("Connecting to Selenium Grid at: {}", GRID_URL);
        try {
            return switch (browserName.toLowerCase()) {
                case "chrome" -> {
                    ChromeOptions opts = buildChromeOptions();
                    yield new RemoteWebDriver(new URL(GRID_URL), opts);
                }
                case "firefox" -> {
                    FirefoxOptions opts = new FirefoxOptions();
                    yield new RemoteWebDriver(new URL(GRID_URL), opts);
                }
                case "edge" -> {
                    EdgeOptions opts = new EdgeOptions();
                    yield new RemoteWebDriver(new URL(GRID_URL), opts);
                }
                default -> throw new IllegalArgumentException("Unsupported remote browser: " + browserName);
            };
        } catch (MalformedURLException e) {
            throw new RuntimeException("Invalid Selenium Grid URL: " + GRID_URL, e);
        }
    }

    // =========================================================
    //  Post-initialization Browser Configuration
    // =========================================================

    private static void configureBrowser(WebDriver driver) {
        AppConfig.Timeouts timeouts = config.getTimeouts();
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(timeouts.getPageLoad()));
        driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(timeouts.getScriptTimeout()));
        // NOTE: Implicit wait intentionally left at 0 — we use explicit waits exclusively
        driver.manage().window().maximize();
    }
}
