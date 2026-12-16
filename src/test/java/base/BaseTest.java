package base;

import com.microsoft.playwright.*;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.AfterMethod;

import java.io.InputStream;
import java.util.Properties;

public class BaseTest {

    protected Playwright playwright;
    protected Browser browser;
    protected BrowserContext context;
    protected Page page;

    protected Properties properties;

    @BeforeMethod
    public void setUp() throws Exception {

        properties = new Properties();

        try (InputStream input = getClass()
                .getClassLoader()
                .getResourceAsStream("config.properties")) {

            if (input == null) {
                throw new RuntimeException(
                        "config.properties not found"
                );
            }

            properties.load(input);
        }

        playwright = Playwright.create();

        BrowserType.LaunchOptions options =
                new BrowserType.LaunchOptions()
                        .setHeadless(Boolean.parseBoolean(
                                getProperty("headless")))
                        .setSlowMo(Double.parseDouble(
                                getProperty("slowMo")));

        switch (getProperty("browser").toLowerCase()) {

            case "chromium":
                browser = playwright.chromium()
                        .launch(options);
                break;

            case "firefox":
                browser = playwright.firefox()
                        .launch(options);
                break;

            case "webkit":
                browser = playwright.webkit()
                        .launch(options);
                break;

            default:
                throw new IllegalArgumentException(
                        "Invalid browser name"
                );
        }

        context = browser.newContext();

        page = context.newPage();

        page.setDefaultTimeout(
                Double.parseDouble(
                        getProperty("timeout"))
        );

        page.navigate(getProperty("baseUrl"));

        System.out.println(
                "Browser launched successfully"
        );
    }

    public String getProperty(String key) {
        return properties.getProperty(key);
    }

    public Page getPage() {
        return page;
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {

        try {

            if (context != null) {
                context.close();
            }

        } finally {

            try {

                if (browser != null) {
                    browser.close();
                }

            } finally {

                if (playwright != null) {
                    playwright.close();
                }
            }
        }

        System.out.println(
                "Browser closed successfully"
        );
    }
}