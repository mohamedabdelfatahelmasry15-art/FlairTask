package tests;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.*;
import Pages.AdminPage;
import Pages.DashboardPage;
import Pages.LoginPage;

import java.security.SecureRandom;
import java.time.Duration;

public class ManagementTest {
    private WebDriver driver;
    private WebDriverWait wait;
    private LoginPage loginPage;
    private DashboardPage dashboardPage;
    private AdminPage adminPage;

    private final String baseUrl = "https://opensource-demo.orangehrmlive.com/";
    private final String adminUsername = "Admin";
    private final String adminPassword = "admin123";

    private final String newUserRole = "Admin"; // Options: Admin, ESS
    private final String newEmployeeName = "a"; // Must be an existing employee
    private final String newStatus = "Enabled";
    private final String newUserPassword = "Password$@12356ytf";
    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    public static String generateRandomString(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            int index = RANDOM.nextInt(CHARACTERS.length());
            sb.append(CHARACTERS.charAt(index));
        }
        return sb.toString();
    }

    private final String newUsername = generateRandomString(8);

    @BeforeClass
    public void setup() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.manage().window().maximize();

        driver.manage().deleteAllCookies();
        driver.navigate().refresh();

        loginPage = new LoginPage(driver);
        dashboardPage = new DashboardPage(driver);
        adminPage = new AdminPage(driver);
    }

    @Test
    public void testAddAndDeleteUser () throws InterruptedException {
        // 1-4: Login
        driver.get(baseUrl);
        loginPage.loginAs(adminUsername, adminPassword);

        // 5: Click Admin tab
        dashboardPage.clickAdminTab();

        // 6: Get number of records found
        int initialRecords = adminPage.getNumberOfRecords();

        // 7: Click add button
        adminPage.clickAddButton();

        // 8: Fill required data
        adminPage.fillUserForm(newUsername, newUserRole, newEmployeeName, newStatus, newUserPassword);

        // 9: Click save button
        adminPage.clickSaveButton();

        // Wait until the records count updates (wait for number of records to be initialRecords + 1)
        wait.until(driver -> adminPage.getNumberOfRecords() == initialRecords + 1);

        // 10: Verify number of records increased by 1
        int recordsAfterAdd = adminPage.getNumberOfRecords();
        Assert.assertEquals(recordsAfterAdd, initialRecords + 1, "Record count should increase by 1 after adding user");

        // 11: Search with username for new user
        adminPage.searchByUsername(newUsername);

        // Wait until the user row is visible in the table
        By userRowLocator = By.xpath("//div[normalize-space(text())='" + newUsername + "']");
        wait.until(ExpectedConditions.visibilityOfElementLocated(userRowLocator));

        // 12: Delete the new user
        // Click delete icon for the user
        By deleteIconLocator = By.xpath("//div[normalize-space(text())='" + newUsername + "']/ancestor::div[@role='row']//i[contains(@class,'bi-trash')]");
        wait.until(ExpectedConditions.elementToBeClickable(deleteIconLocator)).click();

        // Clear username input in delete confirmation dialog (if applicable)
        By usernameInputInDialog = By.xpath("//label[text()='Username']/parent::div/following-sibling::div//input");
        wait.until(ExpectedConditions.visibilityOfElementLocated(usernameInputInDialog)).clear();

        // Confirm delete
        adminPage.confirmDelete();

        // Wait until Admin tab is clickable again (indicating page reload)
        By adminTabLocator = By.xpath("//a[@href='/web/index.php/admin/viewAdminModule']");
        wait.until(ExpectedConditions.elementToBeClickable(adminTabLocator));

        // Click Admin tab again to refresh the list
        dashboardPage.clickAdminTab();

        // Wait until the records count updates back to initialRecords
        wait.until(driver -> adminPage.getNumberOfRecords() == initialRecords);

        // 13: Verify number of records decreased by 1
        int recordsAfterDelete = adminPage.getNumberOfRecords();
        Assert.assertEquals(recordsAfterDelete, initialRecords, "Record count should decrease by 1 after deleting user");


    }

    @AfterClass
    public void teardown() {
        if (driver != null) {
            driver.quit();
        }
    }
}