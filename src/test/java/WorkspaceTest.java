import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import java.nio.file.*;
import java.util.zip.ZipFile;
import static org.junit.jupiter.api.Assertions.*;

class WorkspaceTest extends LocalBrowser {
    final String villa="Cuttack Villa";
    @BeforeAll void trial(){start("team");}
    void page(String name){visit("#"+name);expect("Workspace loaded",()->el("#profile-name").isDisplayed());}
    void form(String route,String section){
        page(route);
        click("[data-action=form][data-section="+section+"]:not([data-id])");
        expect("Form visible",()->el("#entityForm").isDisplayed());
    }
    void fill(String... pairs){
        for(int i=0;i<pairs.length;i+=2){
            String selector="#entityForm [name="+pairs[i]+"]";
            WebElement field=el(selector);
            String value=pairs[i+1];
            if(field.getTagName().equals("select")){
                field.findElement(By.xpath("./option[normalize-space(.)='"+value+"']")).click();
            }else if("date".equals(field.getDomProperty("type"))){
                driver.executeScript("arguments[0].value=arguments[1];arguments[0].dispatchEvent(new Event('change',{bubbles:true}))",field,value);
            }else type(selector,value);
        }
    }
    void submit(){ click("#entityForm [type=submit]"); }
    boolean stored(String section,String key,String value){
        return Boolean.TRUE.equals(driver.executeAsyncScript("""
            const [section,key,value,done]=arguments;
            fetch('/api/workspace').then(r=>r.json()).then(w=>done(w.data[section].some(r=>String(r[key])===value))).catch(()=>done(false))
            """,section,key,value));
    }
    void save(String section,String key,String value){
        submit();
        expect("Saved "+section+" "+value,()->stored(section,key,value));
        driver.navigate().refresh();
        expect("Reloaded workspace",()->el("#profile-name").isDisplayed());
        assertTrue(stored(section,key,value));
    }
    void add(String title){
        form("assets","properties");
        fill("title",title,"type","Residential","location","Cuttack","price","2500000","area","1200");
        save("properties","title",title);
        shows(title);
    }
    @Test void re29(){ add(villa); }
    @Test void re30(){
        page("assets");
        click("[data-action=form][data-section=properties][data-id]");
        fill("location","Bhubaneswar");
        save("properties","location","Bhubaneswar");
        shows("Bhubaneswar");
    }
    @Test void re31(){
        add("Temporary Plot");
        String remove="[data-action=delete][data-section=properties]";
        click(remove); shows("Temporary Plot");
        click("#modalBody [data-action=close-modal]");
        assertTrue(stored("properties","title","Temporary Plot"));
        click(remove);
        assertTrue(el("#modalBody").getText().contains("Temporary Plot"));
        click("[data-confirm-delete]");
        expect("Only selected property removed",()->!stored("properties","title","Temporary Plot")
            && stored("properties","title",villa));
    }
    void lease(String end){
        form("leases","leases");
        fill("propertyId",villa,"tenant","Sample Tenant","rent","12000","start","2026-12-01","end",end,"dueDay","5");
    }
    @Test void re32(){
        lease("2026-11-01");submit();
        shows("Lease end cannot be before start");
        assertFalse(stored("leases","tenant","Sample Tenant"));
        click("#entityForm [data-action=close-modal]");
    }
    @Test void re33(){
        lease("2027-11-30");save("leases","tenant","Sample Tenant");shows("Sample Tenant");
    }
    @Test void re34(){
        form("deals","leads");
        fill("propertyId",villa,"name","Sample Buyer","phone",fixture("QA_LOCAL_PHONE"),"budget","2600000");
        save("leads","name","Sample Buyer");shows("Sample Buyer");
    }
    @Test void re35(){
        page("deals");click("[data-action=form][data-section=leads][data-id]");
        fill("stage","Negotiating");save("leads","stage","Negotiating");
    }
    @Test void re36(){
        form("build","projects");
        fill("propertyId",villa,"title","Villa Repairs","budget","50000","progress","25");
        save("projects","title","Villa Repairs");shows("Villa Repairs");
    }
    void entry(String kind,String amount,String note){
        form("finance","transactions");
        fill("date","2026-12-01","type",kind,"category","Other","amount",amount,"note",note);
        save("transactions","note",note);
    }
    @Test void re37(){entry("Income","12000","Villa rental");}
    @Test void re38(){entry("Expense","1500","Villa cleaning");shows("10,500");}
    @Test void re39() throws Exception {
        form("assets","documents");
        fill("propertyId",villa,"title","Sample Agreement");
        Path file=Files.writeString(downloads.resolve("agreement.txt"),"Synthetic agreement");
        el("#entityForm [name=file]").sendKeys(file.toAbsolutePath().toString());
        save("documents","fileName","agreement.txt");shows("Sample Agreement");
    }
    @Test void re40() throws Exception {
        page("finance");
        String csv=Files.readString(download(".csv","[data-action=download-csv][data-collection=transactions]"));
        assertTrue(csv.contains("Villa rental") && csv.contains("12000") && csv.contains("Villa cleaning") && csv.contains("1500"));
    }
    @Test void re41() throws Exception {
        page("command");
        String backup=Files.readString(download(".json","[data-action=backup]"));
        for(String value:new String[]{villa,"Sample Tenant","Sample Buyer","Villa Repairs","Villa rental","agreement.txt"})
            assertTrue(backup.contains(value),value);
    }
    void preview(){
        page("statement");
        if(!el("[name=asset]").isSelected())click("[name=asset]");
        type("[name=recipient]","QA Recipient");
        click("#statementForm button[type=submit]");
        shows("QA Recipient");shows(villa);
    }
    @Test void re42(){preview();assertTrue(el("[data-print]").isDisplayed());}
    @Test void re43() throws Exception {
        preview();
        try(ZipFile z=new ZipFile(download(".xlsx","[data-excel]").toFile())){
            String workbook=new String(z.getInputStream(z.getEntry("xl/workbook.xml")).readAllBytes());
            assertTrue(workbook.contains("Dashboard") && workbook.contains("Assets"));
            String records=new String(z.getInputStream(z.getEntry("xl/worksheets/sheet2.xml")).readAllBytes());
            assertTrue(records.contains(villa)&&records.contains("2500000"));
        }
    }
    @Test void re50(){
        preview();
        String pdf=driver.print(new org.openqa.selenium.print.PrintOptions()).getContent();
        assertTrue(pdf.startsWith("JVBERi0") && pdf.length()>2000,"Expected a browser-rendered PDF");
    }
}
