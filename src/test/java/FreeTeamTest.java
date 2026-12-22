import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import java.util.zip.ZipFile;
import static org.junit.jupiter.api.Assertions.*;

class FreeTeamTest extends LocalBrowser {
    final String staff = java.util.UUID.randomUUID()+"@example.invalid";
    @BeforeAll void trial(){ start("team"); }
    @Test void re44(){
        visit("team");shows("0 active staff");
        type("input[name=email]",staff);
        click("form[action='/team/invite'] button");
        shows("Staff invitation");shows("24 hours");
        assertTrue(el("code").getText().startsWith(BASE+"/join-team?token="));
        click("a[href='/team']");shows(staff+" · pending");
    }
    @Test void re45(){
        visit("team");
        click("form[action='/team/revoke'] button");
        shows("0 invitations");
        assertFalse(body().contains(staff));
    }
    @Test void re46(){
        visit("contact-preferences");
        click("[name=email_ok]");
        click("button.primary");
        shows("QA Estate");
        visit("contact-preferences");
        assertTrue(el("[name=email_ok]").isSelected());
        assertFalse(el("[name=phone_ok]").isSelected());
    }
    @Test void re47(){
        visit("portfolio/free");
        for(int i=1;i<5;i++)click("#add-property");
        assertEquals(5,driver.findElements(By.cssSelector("#property-rows fieldset")).size());
        assertFalse(el("#add-property").isEnabled());
        click("#property-rows button");
        assertTrue(el("#add-property").isEnabled());
        assertEquals(4,driver.findElements(By.cssSelector("#property-rows fieldset")).size());
    }
    void fillFree(){
        visit("portfolio/free");
        type("[name=owner]","QA Tester");
        var fields=driver.findElements(By.cssSelector("#property-rows input"));
        String[] values={"Free Cottage","Puri","840","1600000","96000"};
        for(int i=0;i<values.length;i++)fields.get(i).sendKeys(values[i]);
    }
    @Test void re48() throws Exception {
        fillFree();
        try(ZipFile z=new ZipFile(download(".xlsx","#portfolio-editor button:not([type])").toFile())){
            String xml=new String(z.getInputStream(z.getEntry("xl/worksheets/sheet2.xml")).readAllBytes());
            assertTrue(xml.contains("Free Cottage") && xml.contains("1600000"));
        }
    }
    @Test void re49(){
        fillFree();driver.navigate().refresh();
        assertEquals("",el("#property-rows input").getDomProperty("value"));
        assertEquals(1,driver.findElements(By.cssSelector("#property-rows fieldset")).size());
    }
}
