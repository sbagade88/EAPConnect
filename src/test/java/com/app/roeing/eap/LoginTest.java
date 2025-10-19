package com.app.roeing.eap;

import io.github.bonigarcia.wdm.WebDriverManager;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.net.UrlChecker.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.*;

import java.time.Duration;

public class LoginTest {
	private WebDriver driver;
	private LoginPage loginPage;
	private MicrosoftLoginPage microsoftLoginPage;
	private SidebarPage sidebarPage;
	private WebDriverWait wait;

	@BeforeClass
	public void setup() throws TimeoutException {
		WebDriverManager.chromedriver().setup();
		driver = new ChromeDriver();
		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
		driver.manage().window().maximize();

		// Correct URL for app login
		driver.get("https://dev-test1.roeing.com/eapconnect-test/Account/UserLogin?ReturnUrl=%2Feapconnect-test");

		loginPage = new LoginPage(driver);
		microsoftLoginPage = new MicrosoftLoginPage(driver);

		// Microsoft SSO login flow
		loginPage.clickLoginButton();
		microsoftLoginPage.enterEmail("ritsagency@outlook.com");
		// microsoftLoginPage.enterPassword("RoeTest^2433");
		microsoftLoginPage.handleStaySignedInPrompt();
		// microsoftLoginPage.handleStaySignedInPrompt();

		// Confirm redirected to dashboard or home
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
		wait.until(ExpectedConditions.urlContains("eapconnect-test"));
		String actualUrl = driver.getCurrentUrl();
		String expectedUrl = "https://dev-test1.roeing.com/eapconnect-test";
		Assert.assertTrue(actualUrl.contains(expectedUrl), "Login failed. Redirected to: " + actualUrl);
		sidebarPage = new SidebarPage(driver);
	}

	@Test(priority = 1)
	public void testLoginWithMicrosoftSSO() {
		String currentUrl = driver.getCurrentUrl();
		Assert.assertTrue(currentUrl.contains("eapconnect-test"),
				"Login verification failed. Current URL: " + currentUrl);
	}

	@Test
	public void testSlideBarNewApplication() {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

		String currentUrl = driver.getCurrentUrl();
		String expectedBaseUrl = "https://dev-test1.roeing.com/eapconnect-test";
		String expectedEditUrl = expectedBaseUrl + "/EAP/ApplicationCreate/Edit";

		Assert.assertTrue(currentUrl.startsWith(expectedBaseUrl),
				"Slidebar not at expected page. Current: " + currentUrl);

		sidebarPage.checkAndClickNewApplication();
		sidebarPage.areRequiredFieldsPresent();

		boolean isSearchEnabled = sidebarPage.fillOutFormAndCheckSearchButton("Doe", "jore",
				sidebarPage.generateRandomDate(), sidebarPage.generateRandom9DigitNumber());
		Assert.assertTrue(isSearchEnabled, "Search button is not enabled.");

		boolean isSaveEnabled = sidebarPage.fillOutDetailsForAppImporting();
		Assert.assertTrue(isSaveEnabled, "Save button is not enabled.");

		wait.until(ExpectedConditions.urlToBe(expectedEditUrl));
		Assert.assertEquals(driver.getCurrentUrl(), expectedEditUrl, "Redirection to Edit page failed.");

		WebElement newPersonButton = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("NewPerson")));
		Assert.assertTrue(newPersonButton.isDisplayed(), "New Person button is not displayed.");
		newPersonButton.click();

		boolean isHohDisplayed = sidebarPage.verifyHoH();
		Assert.assertTrue(isHohDisplayed, "Head of Household not displayed.");
		// Select "Phone" in Application Taken dropdown
		sidebarPage.selectApplicationTaken(driver, "Phone");
		
		testApplicationButtons(driver);
		
		
		sidebarPage.fillPhysicalAddressHouseNumber(driver, "1234");

		// Add assertion if needed
		WebElement input = driver.findElement(By.id("PhysicalAddressHouseNumber"));
		Assert.assertEquals(input.getAttribute("value"), "1234", "House Number input value mismatch.");

		sidebarPage.fillPhysicalAddressStreet(driver, "123 Main Street");

		// Assert value entered correctly
		WebElement addinput = driver.findElement(By.id("PhysicalAddressStreet"));
		Assert.assertEquals(addinput.getAttribute("value"), "123 Main Street", "Street address input value mismatch.");
		testFillRandomZipCode(driver);
		
		testHouseholdButtons(driver);
		testClickEditMemberButton(driver);
		testSelectGenderDropdown(driver);
		testSelectRaceDropdown(driver);
		testSelectEthnicity(driver);
		testSelectMilitaryStatus(driver);
		testClickSaveButton(driver);
	}
	
	
    public void testHouseholdButtons(WebDriver driver) {
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
      

        // Click Next and verify expected element on next tab
        sidebarPage.clickHouseholdNext();
        WebElement nextTabElement = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("btnHouseholdNextTab")));
        Assert.assertTrue(nextTabElement.isDisplayed(), "Household Next button did not navigate to expected tab.");

        // Click Save and verify save confirmation
        sidebarPage.clickHouseholdSave();
        WebElement saveMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("btnHouseholdSave")));
        Assert.assertTrue(saveMsg.isDisplayed(), "Household Save confirmation message not displayed.");

        // Click Cancel and verify reverted state or initial element visible
        sidebarPage.clickHouseholdCancel();
        WebElement cancelState = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("btnHouseholdCancel")));
        Assert.assertTrue(cancelState.isDisplayed(), "Household Cancel button did not revert or exit as expected.");
    }


    public void testApplicationButtons(WebDriver driver) {
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        // Click Next and verify expected element on next tab
        sidebarPage.clickApplicationNext();
        WebElement nextTabElement = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("btnApplicationNextTab")));
        Assert.assertTrue(nextTabElement.isDisplayed(), "Application Next button did not navigate to expected tab.");

        // Click Save and verify save confirmation
        sidebarPage.clickApplicationSave();
        WebElement saveMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("btnApplicationSave")));
        Assert.assertTrue(saveMsg.isDisplayed(), "Application Save confirmation message not displayed.");

        // Click Cancel and verify reverted state or initial element visible
        sidebarPage.clickApplicationCancel();
        WebElement cancelState = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("btnApplicationCancel")));
        Assert.assertTrue(cancelState.isDisplayed(), "Application Cancel button did not revert or exit as expected.");
    }

	public void testFillRandomZipCode(WebDriver driver) {
		sidebarPage.fillRandomZipCode(driver);

		WebElement zipInput = driver.findElement(By.id("PhysicalAddressFullZipCode"));
		Assert.assertTrue(
				zipInput.getAttribute("value").startsWith("465") || zipInput.getAttribute("value").startsWith("469"),
				"Zip code input does not start with expected prefixes");
	}
	
	
	public void testClickEditMemberButton(WebDriver driver) {
	    // Trigger the edit button
	    sidebarPage.clickEditMemberButton();

	    boolean isEditHeaderVisible = new WebDriverWait(driver, Duration.ofSeconds(40))
	    	    .until(ExpectedConditions.or(
	    	        ExpectedConditions.visibilityOfElementLocated(By.xpath("//h5[contains(text(), 'Edit')]")),
	    	        ExpectedConditions.visibilityOfElementLocated(By.xpath("//h3[contains(text(), 'Edit')]")),
	    	        ExpectedConditions.visibilityOfElementLocated(By.xpath("//h2[contains(text(), 'Edit')]"))
	    	    )) != null;

	    	Assert.assertTrue(isEditHeaderVisible, "Edit form not displayed after clicking Edit button");
	}
	
	public void testSelectGenderDropdown(WebDriver driver) {
	    sidebarPage.selectGender(driver, "Male");

	    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
	    WebElement selectedValue = wait.until(ExpectedConditions.visibilityOfElementLocated(
	        By.xpath("//span[@role='combobox' and @aria-labelledby='GenderKey_label']//span[contains(@class,'k-input-value-text')]")
	    ));

	    String actualGender = selectedValue.getText().trim();
	    Assert.assertEquals(actualGender, "Male", "Gender dropdown selection failed");
	}
	
	public void testSelectRaceDropdown(WebDriver driver) {
	    sidebarPage.selectRace(driver, "Asian");

	    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
	    WebElement selectedValue = wait.until(ExpectedConditions.visibilityOfElementLocated(
	        By.xpath("//span[@role='combobox' and @aria-labelledby='RaceKey_label']//span[contains(@class,'k-input-value-text')]")
	    ));

	    String actualRace = selectedValue.getText().trim();
	    Assert.assertEquals(actualRace, "Asian", "Race dropdown selection failed");
	}
	
	public void testSelectEthnicity(WebDriver driver) {
	    sidebarPage.selectEthnicity(driver, "Not Hispanic or Latino");  
	    // Verify the selected option text is shown
	    WebElement selectedValue = driver.findElement(
	        By.xpath("//span[@id='e13ba47d-c117-4c1a-9e0b-c9ca923b354a']/span[@class='k-input-value-text']")
	    );
	    String actual = selectedValue.getText();

	    Assert.assertEquals(actual, "Not Hispanic or Latino", "Ethnicity dropdown selection failed");
	}
	
	public void testSelectMilitaryStatus(WebDriver driver) {
	    String statusToSelect = "None"; // Define the expected value
	    sidebarPage.selectMilitaryStatus(driver, statusToSelect);  // Select from dropdown

	  
	}
	
	public void testClickSaveButton(WebDriver driver) {
	  
	    
	    sidebarPage.clickSaveButton(driver);
	    
	    // Now wait for some expected outcome after save, e.g., success message
	    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
	    
	    WebElement successMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(
	        By.xpath("//div[contains(@class,'alert-success') and contains(text(),'saved')]")
	    ));
	    
	    Assert.assertTrue(successMsg.isDisplayed(), "Success message should be displayed after saving");
	}
	
	@AfterClass
	public void tearDown() {
		if (driver != null) {
			// driver.quit();
		}
	}
}
