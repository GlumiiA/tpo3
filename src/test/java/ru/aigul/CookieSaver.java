package ru.aigul;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.File;
import java.util.*;


public class CookieSaver {

    public static void main(String[] args) throws Exception {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--no-sandbox", "--disable-dev-shm-usage");
        WebDriver driver = new ChromeDriver(options);

        try {
            driver.get("https://github.com/login");
            System.out.println("Log in manually in the browser window");
            System.out.println("You have 120 seconds...");

            Thread.sleep(120_000);

            Set<Cookie> cookies = driver.manage().getCookies();
            List<Map<String, Object>> cookieList = new ArrayList<>();
            for (Cookie c : cookies) {
                Map<String, Object> map = new LinkedHashMap<>();
                map.put("name", c.getName());
                map.put("value", c.getValue());
                map.put("domain", c.getDomain());
                map.put("path", c.getPath());
                map.put("secure", c.isSecure());
                map.put("httpOnly", c.isHttpOnly());
                cookieList.add(map);
            }

            ObjectMapper mapper = new ObjectMapper();
            mapper.writerWithDefaultPrettyPrinter()
                    .writeValue(new File("github-cookies.json"), cookieList);

            System.out.println("Saved " + cookieList.size() + " cookies to github-cookies.json");
        } finally {
            driver.quit();
        }
    }
}