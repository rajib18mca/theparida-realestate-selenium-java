import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class CheckoutTest extends LocalBrowser {
    @BeforeAll void trial(){ start("team"); }
    void checkout(){ visit("company?plan=team"); shows("Total payable"); }
    @Test void re26(){
        checkout();
        shows("₹999.00"); shows("₹179.82"); shows("₹1178.82");
        String uri=el("a[href^='upi:']").getDomAttribute("href");
        assertTrue(uri.contains("am=1178.82") && uri.contains(java.net.URLEncoder.encode(fixture("QA_LOCAL_PAYEE"), java.nio.charset.StandardCharsets.UTF_8)), "Check UPI link parameters");
    }
    @Test void re27(){
        checkout();
        type("[name=reference]","X");
        click("form[action='/payment/request'] button");
        assertTrue(body().contains("valid bank payment reference") ||
            Boolean.FALSE.equals(driver.executeScript("return document.querySelector('[name=reference]').validity.valid")));
    }
    @Test void re28(){
        checkout();
        type("[name=reference]","TEST-"+System.nanoTime());
        click("form[action='/payment/request'] button");
        shows("Payment history"); shows("pending");
        driver.navigate().refresh();
        shows("pending"); shows("Builder Team trial");
        assertTrue(driver.findElements(org.openqa.selenium.By.name("reference")).isEmpty());
    }
    void review(String decision){
        workspace();
        logout();
        type(email,fixture("QA_LOCAL_ADMIN"));
        type(password,fixture("QA_LOCAL_PASSWORD"));
        click("button.primary");
        shows("Verify incoming payments");
        assertEquals(1,driver.findElements(org.openqa.selenium.By.cssSelector("form[action='/payment/review']")).size());
        click("button[value="+decision+"]");
        shows("Confirm payment review");
        click("button.primary");
        expect("Review finished",()->driver.getCurrentUrl().endsWith("/admin"));
        click("form[action='/logout'] button");
        shows("Welcome back");
        type(email,user);type(password,sample);click("button.primary");
        shows("QA Estate");
        visit("company");
        shows(decision);
    }
    @Test void re51(){
        review("rejected");shows("Builder Team trial");
    }
    @Test void re52(){
        checkout();
        type("[name=reference]","LOCAL-"+System.nanoTime());
        click("form[action='/payment/request'] button");
        shows("pending");
        review("approved");
        shows("Builder Team");shows("Active");
        assertFalse(body().contains("Builder Team trial"));
    }
}
