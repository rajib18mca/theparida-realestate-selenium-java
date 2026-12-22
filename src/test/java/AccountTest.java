import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class AccountTest extends Browser {
    @Test void re09() {
        visit("login");
        link("register");
        assertTrue(el("#entry-fullName").isDisplayed());
        link("login");
        assertTrue(driver.getCurrentUrl().endsWith("/realestate/login"));
        assertTrue(el(email).isDisplayed());
    }
    @Test void re10() {
        visit("register");
        click("[aria-controls=entry-confirmation]");
        assertTrue(attr("#entry-confirmation","type","text"));
        assertTrue(attr(password,"type","password"));
        click("[aria-controls=entry-confirmation]");
        assertTrue(attr("#entry-confirmation","type","password"));
    }
    @Test void re11() {
        visit("forgot-password");
        String field = "input[type=email]";
        assertFalse(valid(field));
        el(field).sendKeys("broken");
        assertFalse(valid(field));
        el(field).sendKeys("@example.invalid");
        assertTrue(valid(field));
        link("login");
        assertTrue(el(password).isDisplayed());
    }
    void policy(String name, String close) {
        visit("login");
        click("[data-policy=" + name + "]");
        assertTrue(el("#" + name).isDisplayed());
        assertEquals(name, el("#" + name + "-title").getText());
        click("#" + name + " " + close);
        assertFalse(el("#" + name).isDisplayed());
    }
    @Test void re12() { policy("Privacy","button.ok"); }
    @Test void re13() { policy("Terms","button:not(.ok)"); }
    @Test void re14() {
        visit("register");
        narrow();
        assertTrue(el("#entry-phone").isDisplayed());
        assertTrue(el("#entry-confirmation").isDisplayed());
    }
}
