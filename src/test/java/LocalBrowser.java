import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.io.TempDir;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeOptions;
import java.nio.file.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIfSystemProperty(named="local", matches="true")
abstract class LocalBrowser extends Browser {
    static String fixture(String key) {
        String entry = System.getenv(key);
        if(entry == null || entry.isBlank()) throw new IllegalStateException("Missing local fixture setting " + key);
        return entry;
    }
    @TempDir static Path downloads;
    static final String BASE = "http://localhost:8789";
    final String user = "qa-" + UUID.randomUUID() + "@example.invalid";
    final String sample = "Local-" + UUID.randomUUID();
    String startUrl() { return BASE + "/"; }
    void configure(ChromeOptions options) {
        options.setExperimentalOption("prefs", Map.of("download.default_directory",downloads.toAbsolutePath().toString(),
            "download.prompt_for_download",false));
        options.addArguments("--host-resolver-rules=MAP localhost 127.0.0.1, MAP * ~NOTFOUND");
    }
    void visit(String path) {
        driver.get(BASE + "/" + path);
        assertTrue(driver.getCurrentUrl().startsWith(BASE + "/"));
    }
    String body() { return el("body").getText(); }
    void shows(String text) { expect("Expected " + text, () -> body().contains(text)); }
    void type(String css,String value) {
        WebElement field=el(css);
        field.sendKeys(Keys.chord(Keys.CONTROL,"a"),value);
    }
    void register(String plan, String mail, String confirmation) {
        visit("choose/" + plan);
        visit("register");
        type("#entry-fullName","QA Tester");
        type("#entry-phone",fixture("QA_LOCAL_PHONE"));
        type("#entry-portfolio","QA Estate");
        type(email,mail);
        type(password,sample);
        type("#entry-confirmation",confirmation);
        click("button.primary");
    }
    void workspace() {
        visit("");
        if(driver.getCurrentUrl().contains("/company?plan=")) click("a[href='/']:not(.brand)");
        shows("QA Estate");
    }
    void start(String plan) {
        register(plan,user,sample);
        expect("Registration completed", () -> !driver.getCurrentUrl().contains("/register"));
        workspace();
    }
    void logout() {
        click("#account-menu summary");
        click("form[action='/logout'] button");
        shows("Welcome back");
    }
    Path download(String suffix, String selector) throws Exception {
        driver.executeCdpCommand("Browser.setDownloadBehavior",Map.of("behavior","allow","downloadPath",downloads.toAbsolutePath().toString()));
        Set<Path> before;
        try(var files=Files.list(downloads)){before=new HashSet<>(files.toList());}
        click(selector);
        Path[] result = new Path[1];
        expect("Download " + suffix, () -> {
            try(var files=Files.list(downloads)) {
                result[0]=files.filter(p->!before.contains(p)&&p.toString().endsWith(suffix)).findFirst().orElse(null);
                return result[0]!=null && Files.size(result[0])>0;
            } catch(Exception e){return false;}
        });
        return result[0];
    }
}
