package ru.aigul;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.openqa.selenium.Cookie;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;


public abstract class AuthenticatedBaseTest extends BaseTest {

    private static final String COOKIE_FILE = "github-cookies.json";

    @Override
    protected void initBrowser(String browser) throws Exception {
        super.initBrowser(browser);
        loadSession();
    }

    private void loadSession() throws IOException {
        File file = new File(COOKIE_FILE);
        if (!file.exists()) {
            throw new IllegalStateException(
                    "Cookie file not found: " + file.getAbsolutePath() +
                    "\nRun CookieSaver first to generate it (log in manually).");
        }

        openPage("/");

        ObjectMapper mapper = new ObjectMapper();
        List<Map<String, Object>> cookies = mapper.readValue(file,
                new TypeReference<>() {});

        for (Map<String, Object> c : cookies) {
            try {
                String name = (String) c.get("name");
                String domain = (String) c.get("domain");

                Cookie.Builder builder = new Cookie.Builder(name, (String) c.get("value"))
                        .path((String) c.get("path"))
                        .isSecure(Boolean.TRUE.equals(c.get("secure")))
                        .isHttpOnly(Boolean.TRUE.equals(c.get("httpOnly")));

                // __Host- cookies must NOT have a Domain attribute — Chrome 147+ enforces this strictly
                if (domain != null && !name.startsWith("__Host-")) {
                    builder.domain(domain);
                }

                getDriver().manage().addCookie(builder.build());
            } catch (Exception e) {
                System.err.println("Skipped cookie: " + c.get("name") + " — " + e.getMessage());
            }
        }

        getDriver().navigate().refresh();
    }
}
