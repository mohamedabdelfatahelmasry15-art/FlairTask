package Pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class DashboardPage {
    private WebDriver driver;

    private By adminTab = By.xpath("//a[@href='/web/index.php/admin/viewAdminModule']");

    public DashboardPage(WebDriver driver) {
        this.driver = driver;
    }

    public void clickAdminTab() {
        driver.findElement(adminTab).click();
    }
}