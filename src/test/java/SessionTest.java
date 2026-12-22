import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class SessionTest extends LocalBrowser {
    @Test void re21() {
        register("owner_month",user,java.util.UUID.randomUUID().toString());
        shows("two passwords must match");
    }
    @Test void re22() {
        start("owner_month");
        shows("Individual Owner trial");
        shows("7 days remaining");
    }
    @Test void re23() {
        workspace();
        logout();
        visit("");
        assertTrue(driver.getCurrentUrl().endsWith("/login"));
        assertTrue(el(password).isDisplayed());
    }
    @Test void re24() {
        register("owner_month",user,sample);
        shows("email is already in use");
    }
    @Test void re25() {
        visit("login");
        type(email,user);
        type(password,sample);
        click("button.primary");
        expect("Sign-in completed", () -> !driver.getCurrentUrl().contains("/login"));
        workspace();
        shows("Individual Owner trial");
    }
}
