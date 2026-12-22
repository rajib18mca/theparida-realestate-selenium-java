import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class RealEstateTest extends Browser {
    @Test void re01() {
        assertTrue(driver.getCurrentUrl().endsWith("/realestate/login"));
        assertTrue(el(email).isDisplayed());
        assertTrue(attr(password,"type","password"));
    }
    @Test void re02() {
        visit("login");
        el(email).clear();
        el(password).clear();
        assertFalse(valid(email));
        assertFalse(valid(password));
    }
    @Test void re03() {
        visit("login");
        el(email).clear();
        el(email).sendKeys("no-domain");
        assertFalse(valid(email));
        el(email).clear();
        el(email).sendKeys(java.util.UUID.randomUUID() + "@example.invalid");
        assertTrue(valid(email));
        el(email).clear();
    }
    @Test void re04() {
        visit("login");
        String toggle = "[data-password-toggle]";
        String value = java.util.UUID.randomUUID().toString();
        el(password).sendKeys(value);
        click(toggle);
        assertTrue(attr(password,"type","text"));
        click(toggle);
        assertTrue(attr(password,"type","password"));
        assertEquals(value,el(password).getDomProperty("value"));
        el(password).clear();
    }
    @Test void re05() {
        visit("login");
        narrow();
        assertTrue(el(email).isDisplayed() && el(password).isDisplayed());
    }
    @Test void re06() {
        visit("login");
        click("a[href='/realestate/forgot-password']");
        expect("Recovery email field", () -> driver.getCurrentUrl().contains("/forgot-password")
            && el("input[type=email]").isDisplayed());
    }
    @Test void re07() {
        visit("register");
        for (String field : new String[]{"fullName","phone","portfolio","email","password","confirmation"}) {
            String css = "#entry-" + field;
            assertTrue(el(css).isDisplayed(), field);
            assertFalse(valid(css), field + " must be required");
        }
        assertFalse(el("[name=email_ok]").isSelected());
        assertFalse(el("[name=phone_ok]").isSelected());
    }
    @Test void re08() {
        visit("register");
        el(password).sendKeys(java.util.UUID.randomUUID().toString().substring(0,7));
        assertFalse(valid(password));
        el(password).sendKeys("8");
        assertTrue(valid(password));
        el(password).clear();
    }
}
