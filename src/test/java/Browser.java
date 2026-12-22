import java.time.Duration;
import java.util.function.BooleanSupplier;
import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.MethodName.class)
abstract class Browser {
    ChromeDriver driver;
    String route() { return "/realestate/"; }
    String startUrl() { return System.getProperty("base","https://www.theparida.com") + route(); }
    String origin;
    String email = "#entry-email", password = "#entry-password";
    boolean valid(String css) {
        return Boolean.TRUE.equals(driver.executeScript("return arguments[0].validity.valid", el(css)));
    }
    void visit(String path) { driver.get(origin + route() + path); }
    void link(String path) { click("a[href='/realestate/" + path + "']"); }
    void narrow() {
        driver.manage().window().setSize(new Dimension(390,844));
        Assertions.assertEquals(true, driver.executeScript(
            "return innerWidth <= 390 && document.documentElement.scrollWidth <= innerWidth"));
    }
    @AfterEach void resetWindow() {
        driver.manage().window().setSize(new Dimension(1440,960));
    }

    @BeforeAll void open() {
        ChromeOptions options = new ChromeOptions();
        configure(options);
        options.addArguments("--headless=new", "--window-size=1440,960");
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        if (System.getenv("CHROME_BIN") != null) options.setBinary(System.getenv("CHROME_BIN"));
        if (System.getenv("QA_PROXY") != null)
            options.addArguments("--proxy-server=" + System.getenv("QA_PROXY"));
        if ("yes".equals(System.getenv("QA_CONTAINER"))) {
            options.addArguments("--no-sandbox");
            options.setAcceptInsecureCerts(true);
        }
        driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(75));
        driver.get(startUrl());
        origin = (String) driver.executeScript("return location.origin");
    }

    void configure(ChromeOptions options) {}
    WebElement el(String css) { return driver.findElement(By.cssSelector(css)); }
    void expect(String message, BooleanSupplier condition) {
        long until = System.nanoTime() + Duration.ofSeconds(5).toNanos();
        do {
            try { if (condition.getAsBoolean()) return; }
            catch (NoSuchElementException | StaleElementReferenceException ignored) {}
            try { Thread.sleep(150); }
            catch (InterruptedException e) { Thread.currentThread().interrupt(); throw new AssertionError(e); }
        } while (System.nanoTime() < until);
        Assertions.fail(message + " at " + driver.getCurrentUrl());
    }
    void click(String css) {
        expect("Clickable " + css, () -> {
            WebElement node = el(css);
            if (!node.isDisplayed() || !node.isEnabled() || "true".equals(node.getDomAttribute("aria-disabled"))) return false;
            try { node.click(); return true; }
            catch (ElementClickInterceptedException blocked) { return false; }
        });
    }
    boolean attr(String css, String name, String value) {
        return value.equals(el(css).getDomAttribute(name));
    }
    @AfterAll void close() { if (driver != null) driver.quit(); }
}
