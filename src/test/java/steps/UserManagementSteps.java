package steps;

import Pages.AdminPage;
import Pages.DashboardPage;
import Pages.LoginPage;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.*;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;

import java.security.SecureRandom;
import java.time.Duration;

public class UserManagementSteps {

    private WebDriver driver;
    private LoginPage loginPage;
    private DashboardPage dashboardPage;
    private AdminPage adminPage;
    private int initialRecords;
    private String newUsername;

    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private String generateRandomString(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            int index = RANDOM.nextInt(CHARACTERS.length());
            sb.append(CHARACTERS.charAt(index));
        }
        return sb.toString();
    }

    @Before
    public void setup() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.manage().window().maximize();

        loginPage = new LoginPage(driver);
        dashboardPage = new DashboardPage(driver);
        adminPage = new AdminPage(driver);
    }

    @Given("I am logged in as Admin")
    public void i_am_logged_in_as_admin() {
        driver.get("https://opensource-demo.orangehrmlive.com/");
        loginPage.loginAs("Admin", "admin123");
    }

    @When("I navigate to Admin page")
    public void i_navigate_to_admin_page() {
        dashboardPage.clickAdminTab();
        initialRecords = adminPage.getNumberOfRecords();
    }

    @When("I add a new user with random username")
    public void i_add_a_new_user_with_random_username() throws InterruptedException {
        newUsername = generateRandomString(8);
        adminPage.clickAddButton();
        adminPage.fillUserForm(newUsername, "Admin", "a", "Enabled", "Password$@12356ytf");
        adminPage.clickSaveButton();

        // Wait for record count to increase
        org.openqa.selenium.support.ui.WebDriverWait wait = new org.openqa.selenium.support.ui.WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(d -> adminPage.getNumberOfRecords() == initialRecords + 1);
    }

    @Then("the user count should increase by 1")
    public void the_user_count_should_increase_by_1() {
        int recordsAfterAdd = adminPage.getNumberOfRecords();
        Assert.assertEquals(recordsAfterAdd, initialRecords + 1);
    }

    @When("I search for the new user")
    public void i_search_for_the_new_user() {
        adminPage.searchByUsername(newUsername);
    }

    @When("I delete the new user")
    public void i_delete_the_new_user() {
        // Click delete icon for the user
        org.openqa.selenium.By deleteIconLocator = org.openqa.selenium.By.xpath("//div[normalize-space(text())='" + newUsername + "']/ancestor::div[@role='row']//i[contains(@class,'bi-trash')]");
        org.openqa.selenium.support.ui.WebDriverWait wait = new org.openqa.selenium.support.ui.WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable(deleteIconLocator)).click();

        // Confirm delete
        adminPage.confirmDelete();

        // Wait for Admin tab to be clickable again
        org.openqa.selenium.By adminTabLocator = org.openqa.selenium.By.id("menu_admin_viewAdminModule");
       // wait.until(org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable(adminTabLocator));

        dashboardPage.clickAdminTab();

        // Wait for record count to decrease
        wait.until(d -> adminPage.getNumberOfRecords() == initialRecords);
    }

    @Then("the user count should decrease by 1")
    public void the_user_count_should_decrease_by_1() {
        int recordsAfterDelete = adminPage.getNumberOfRecords();
        Assert.assertEquals(recordsAfterDelete, initialRecords);
    }



    @After
    public void teardown() {
        if (driver != null) {
            driver.quit();
        }
    }
}