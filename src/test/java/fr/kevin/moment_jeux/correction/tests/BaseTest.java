package fr.kevin.moment_jeux.correction.tests;

import io.qameta.allure.Allure;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.LocalFileDetector;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.MalformedURLException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Date;
import java.util.Map;
import java.util.Properties;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@ActiveProfiles("test")
public abstract class BaseTest {

    protected WebDriver driver;

    @BeforeEach
    public void setUp() throws IOException {
        boolean headless = "true".equalsIgnoreCase(System.getenv("HEADLESS"));
        String gridUrl = System.getenv("GRID_URL");
        String browser = System.getenv().getOrDefault("BROWSER", "chrome");

        switch (browser.toLowerCase()) {
            case "chrome" -> {
                ChromeOptions options = new ChromeOptions();

                if (headless) {
                    options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage", "--window-size=1920,1080");
                }

                // Disable the check password security from the web browser
                options.setExperimentalOption("prefs", Map.of(
                        "profile.password_manager_leak_detection", false
                ));

                if (gridUrl != null) {
                    driver = new RemoteWebDriver(URI.create(gridUrl).toURL(), options);
                } else {
                    driver = new ChromeDriver(options);
                }
            }

            case "firefox" -> {
                FirefoxOptions options = new FirefoxOptions();

                if (headless) {
                    options.addArguments("-headless");
                }

                if (gridUrl != null) {
                    driver = new RemoteWebDriver(URI.create(gridUrl).toURL(), options);
                } else {
                    driver = new FirefoxDriver(options);
                }
            }

            default -> throw new IllegalArgumentException("Unsupported browser: " + browser);
        }

        driver.manage().window().setSize(new Dimension(1920, 1080));
        writeAllureEnvironment(driver);

        if (gridUrl != null && driver instanceof RemoteWebDriver remote) {
            remote.setFileDetector(new LocalFileDetector());
        }
    }

    @RegisterExtension
    AfterTestExecutionCallback screenshotOnFailure = context -> {
        if (context.getExecutionException().isPresent()) {
            Allure.addAttachment(
                "Screenshot-" + Date.from(Instant.now()),
                "image/png",
                new ByteArrayInputStream(((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES)),
                "png"
            );
        }
    };

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    private static synchronized void writeAllureEnvironment(WebDriver driver) throws IOException {
        Capabilities capabilities = ((HasCapabilities) driver).getCapabilities();

        Properties properties = new Properties();

        properties.setProperty("Browser", capabilities.getBrowserName());
        properties.setProperty("Browser.Version", capabilities.getBrowserVersion());
        properties.setProperty("Grid.URL", System.getenv().getOrDefault("GRID_URL", "Local"));

        Path directory = Path.of(System.getProperty(
                "allure.results.directory",
                "target/allure-results"
        ));

        Files.createDirectories(directory);

        try (OutputStream output = Files.newOutputStream(directory.resolve("environment.properties"))) {
            properties.store(output, null);
        }
    }

}
