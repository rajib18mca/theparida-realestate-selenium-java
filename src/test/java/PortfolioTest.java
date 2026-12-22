import java.util.List;
import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import static org.junit.jupiter.api.Assertions.*;

class PortfolioTest extends Browser {
    @Test void re15() {
        visit("login");
        link("plans");
        assertEquals(List.of("Portfolio Only","Individual Owner","Builder","Builder Team"),
            driver.findElements(By.cssSelector(".plan-box h2")).stream().map(e -> e.getText()).toList());
    }
    @Test void re16() {
        visit("plans");
        String[][] amounts = {{"month","49","57.82"},{"year","499","588.82"},{"five","999","1178.82"}};
        for (String[] row : amounts) {
            String text = el("a[href='/realestate/choose/owner_" + row[0] + "']").getText();
            assertTrue(text.startsWith("₹" + row[1] + " ") && text.contains("18% GST")
                && text.contains("₹" + row[2] + " total"), text);
        }
    }
    @Test void re17() {
        visit("plans");
        link("portfolio/free");
        assertEquals("Contact details", el("h1").getText());
        for (String name : List.of("name","email","phone")) {
            String field = "input[name=" + name + "]";
            assertTrue(el(field).isDisplayed());
            assertFalse(valid(field));
        }
    }
    @Test void re18() {
        visit("login");
        link("portfolio/free");
        String field = "input[type=email]";
        el(field).sendKeys("invalid");
        assertFalse(valid(field));
        el(field).sendKeys("@example.invalid");
        assertTrue(valid(field));
    }
    @Test void re19() {
        visit("portfolio/free");
        String mail = "[name=email_ok]", phone = "[name=phone_ok]";
        assertFalse(el(mail).isSelected() || el(phone).isSelected());
        click(mail);
        assertTrue(el(mail).isSelected());
        assertFalse(el(phone).isSelected());
        click(mail);
        assertFalse(el(mail).isSelected());
    }
    @Test void re20() {
        visit("plans");
        narrow();
        assertTrue(el("a[href='/realestate/portfolio/free']").isDisplayed());
        assertTrue(el("a[href='/realestate/choose/team']").isDisplayed());
    }
}
