package Pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class AdminPage {
    private WebDriver driver;

    private By recordsCountText =By.xpath("//span[@data-v-7b563373 and @data-v-5a621acd]");
    private By addButton = By.xpath("//button[contains(.,'Add')]");

    private By usernameInput = By.xpath("//label[text()='Username']/parent::div/following-sibling::div//input");
    private By userRoleDropdown = By.xpath("//label[text()='User Role']/parent::div/following-sibling::div//div[contains(@class,'oxd-select-text-input')]");
    private By employeeNameInput = By.xpath("//label[text()='Employee Name']/parent::div/following-sibling::div//input");
    private By statusDropdown =By.xpath("//label[text()='Status']/parent::div/following-sibling::div//div[contains(@class,'oxd-select-text-input')]");
    private By passwordInput =By.xpath("//label[text()='Password']/parent::div/following-sibling::div//input");
    private By confirmPasswordInput =  By.xpath("//label[text()='Confirm Password']/parent::div/following-sibling::div//input");

    private By saveButton =  By.xpath("//button[contains(.,'Save')]");

    private By searchUsernameInput = By.xpath("//label[text()='Username']/parent::div/following-sibling::div//input");
    private By searchButton =By.xpath("//button[@data-v-10d463b7 and @type='submit' and contains(@class,'orangehrm-left-space')]");

    private By userTableRows = By.cssSelector("#resultTable tbody tr");

    private By deleteConfirmButton =  By.xpath("//button[@data-v-10d463b7 and @data-v-8f9701a2 and contains(@class,'oxd-button--label-danger') and contains(@class,'orangehrm-button-margin')]");

    public AdminPage(WebDriver driver) {
        this.driver = driver;
    }

    public int getNumberOfRecords() {
        String text = driver.findElement(recordsCountText).getText();

        // Extract number from text
        String numberStr = text.replaceAll("[^0-9]", "");
        return Integer.parseInt(numberStr);
    }

    public void clickAddButton() {
        driver.findElement(addButton).click();
    }

    public void fillUserForm(String username, String userRole, String employeeName, String status, String password) throws InterruptedException {
        driver.findElement(usernameInput).clear();
        driver.findElement(usernameInput).sendKeys(username);


        driver.findElement(employeeNameInput).click();
        Actions actions;
        actions = new Actions(driver);
        actions.sendKeys(employeeName).perform();

        Thread.sleep(2000);

        actions.sendKeys(Keys.ARROW_DOWN).sendKeys(Keys.ENTER).build().perform();


        driver.findElement(userRoleDropdown).click();
        actions = new Actions(driver);
        actions.sendKeys(Keys.ARROW_DOWN).sendKeys(Keys.ENTER).build().perform();

        driver.findElement(statusDropdown).click();
        actions = new Actions(driver);
        actions.sendKeys(Keys.ARROW_DOWN).sendKeys(Keys.ENTER).build().perform();


        driver.findElement(passwordInput).sendKeys(password);


        driver.findElement(confirmPasswordInput).sendKeys(password);


    }

    public void clickSaveButton() {
        driver.findElement(saveButton).click();
    }

    public void searchByUsername(String username) {
        driver.findElement(searchUsernameInput).clear();
        driver.findElement(searchUsernameInput).sendKeys(username);
        driver.findElement(searchButton).click();
    }

    public boolean isUserPresentInTable(String username) {
        List<WebElement> rows = driver.findElements(userTableRows);
        for (WebElement row : rows) {
            String user = row.findElement(By.xpath("./td[2]/a")).getText();
            if (user.equals(username)) {
                return true;
            }
        }
        return false;
    }

//    public void selectUserCheckbox(String username) {
//        By checkboxLocator = By.xpath(String.format("//a[text()='%s']/parent::td/preceding-sibling::td/input[@type='checkbox']", username));
//        driver.findElement(checkboxLocator).click();
//    }

//    public void clickDeleteButton() {
//        driver.findElement( By.xpath("//div[normalize-space(text())='Admin']/ancestor::div[@role='row']//i[contains(@class,'bi-trash')]");).click();
//    }

    public void confirmDelete() {
        driver.findElement(deleteConfirmButton).click();
    }
}