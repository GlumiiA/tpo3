package ru.aigul;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.AfterEach;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.stream.Stream;

public abstract class BaseTest {

    private static final String BASE_URL = "https://github.com";
    private static final Duration WAIT_TIMEOUT = Duration.ofSeconds(20);

    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();
    private static final ThreadLocal<WebDriverWait> waitThreadLocal = new ThreadLocal<>();

    public static WebDriver getDriver() {
        return driverThreadLocal.get();
    }

    public static WebDriverWait getWait() {
        return waitThreadLocal.get();
    }

    public static String getBaseUrl() {
        return BASE_URL;
    }

    // Returns browsers to test: one specific browser if -Dbrowser=<name>, otherwise both.
    static Stream<String> browsers() {
        String browser = System.getProperty("browser", "");
        if (!browser.isBlank()) {
            return Stream.of(browser);
        }
        return Stream.of("chrome", "firefox");
    }

    protected void initBrowser(String browser) throws Exception {
        WebDriver driver;
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "false"));
        if ("firefox".equalsIgnoreCase(browser)) {
            WebDriverManager.firefoxdriver().setup();
            FirefoxOptions options = new FirefoxOptions();
            options.setBinary("C:\\Users\\ibraa\\AppData\\Local\\Mozilla Firefox\\firefox.exe");
            if (headless) options.addArguments("-headless");
            driver = new FirefoxDriver(options);
        } else {
            WebDriverManager.chromedriver().setup();
            ChromeOptions options = new ChromeOptions();
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            if (headless) options.addArguments("--headless=new");
            driver = new ChromeDriver(options);
        }

        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));

        driverThreadLocal.set(driver);
        waitThreadLocal.set(new WebDriverWait(driver, WAIT_TIMEOUT));
    }

    @AfterEach
    void tearDown() {
        WebDriver driver = driverThreadLocal.get();
        if (driver != null) {
            driver.quit();
            driverThreadLocal.remove();
            waitThreadLocal.remove();
        }
    }

    protected void openPage(String path) {
        getDriver().get(BASE_URL + path);
    }
}
