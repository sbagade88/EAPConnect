package com.app.roeing.eap;

import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

public class SidebarPage {
	private WebDriver driver;
	private WebDriverWait wait;

	// Locator for the sidebar toggle button
	private By sidebarToggleButton = By.id("sidebar-toggle-button");

	@FindBy(id = "btnApplications")
	private WebElement applicationsButton;

	@FindBy(id = "btnEditApplication")
	private WebElement editApplicationButton;

	// Locator for "New Application" link inside the sidebar using the link text
	private By newApplicationLocator = By.linkText("New Application");

	private By firstNameFieldLocator = By.id("FirstName");
	private By lastNameFieldLocator = By.id("LastName");
	private By ssnFieldLocator = By.id("SSN");
	private By dobFieldLocator = By.id("DateOfBirth");
	private By searchButtonLocator = By.name("btnSearch"); // Replace with actual locator
	private By applicationDateLocator = By.name("ApplicationDate");
	private By saveButtonLocator = By.name("btnSave");
	private By newPersonButtonLocator = By.name("NewPerson");
	private By headOfHouseholdLocator = By.id("HeadOfHouseholdNameDisplay");

	public SidebarPage(WebDriver driver) {
		this.driver = driver;
		this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
	}

	// Function to click the sidebar toggle button
	public void openSidebar() {
		try {
			WebElement toggleButton = wait.until(ExpectedConditions.elementToBeClickable(sidebarToggleButton));
			toggleButton.click();
			System.out.println("Sidebar opened.");
		} catch (Exception e) {
			System.out.println("Error opening sidebar: " + e.getMessage());
		}
	}

	public String generateRandom9DigitNumber() {
		// Generate a random 9-digit number using ThreadLocalRandom
		long randomNumber = ThreadLocalRandom.current().nextLong(100000000, 1000000000);

		// Return the number as a string
		return String.valueOf(randomNumber);
	}

	// Function to check if "New Application" exists in the sidebar and click it
	public void checkAndClickNewApplication() {
		try {
			// Ensure the sidebar is open
			openSidebar();

			// Wait for the "New Application" link to be clickable
			WebElement newApplicationButton = wait
					.until(ExpectedConditions.elementToBeClickable(newApplicationLocator));

			// Click on "New Application"
			if (newApplicationButton != null && newApplicationButton.isDisplayed()) {
				newApplicationButton.click();
				System.out.println("Clicked 'New Application' successfully.");
			} else {
				System.out.println("'New Application' option not found.");
			}
		} catch (Exception e) {
			System.out.println("Error handling the sidebar or 'New Application' button: " + e.getMessage());
		}
	}

	// Method to check if all required fields are visible
	public boolean areRequiredFieldsPresent() {
		try {
			WebElement firsttNameField = wait
					.until(ExpectedConditions.visibilityOfElementLocated(firstNameFieldLocator));
			WebElement lastNameField = wait.until(ExpectedConditions.visibilityOfElementLocated(lastNameFieldLocator));
			WebElement ssnField = wait.until(ExpectedConditions.visibilityOfElementLocated(ssnFieldLocator));
			WebElement dobField = wait.until(ExpectedConditions.visibilityOfElementLocated(dobFieldLocator));

			return firsttNameField.isDisplayed() && lastNameField.isDisplayed() && ssnField.isDisplayed()
					&& dobField.isDisplayed();
		} catch (Exception e) {
			System.out.println("Required fields not found: " + e.getMessage());
			return false;
		}
	}

	public String formatSSN(String ssn) {
		// Ensure the SSN is a 9-digit number
		if (ssn.matches("\\d{9}")) {
			return ssn.replaceAll("(\\d{3})(\\d{2})(\\d{4})", "$1-$2-$3");
		} else {
			throw new IllegalArgumentException("Invalid SSN format");
		}
	}

	public String convertDate() {
		String formattedDate = null;
		try {
			// Get the current date
			Date currentDate = new Date();

			// Format current date to MM/dd/yyyy (you can adjust this format if needed)
			SimpleDateFormat outputFormat = new SimpleDateFormat("MM/dd/yyyy");
			formattedDate = outputFormat.format(currentDate);

			// Print the formatted date (current date)
			System.out.println("Current Date (MM/dd/yyyy): " + formattedDate);

		} catch (Exception e) {
			System.err.println("Error processing date: " + e.getMessage());
		}
		return formattedDate;
	}

	public String getCurrentYearOnly() {
		String currentYear = null;
		try {
			// Get the current date
			Date currentDate = new Date();

			// Format current date to only get the current year
			SimpleDateFormat yearFormat = new SimpleDateFormat("yyyy");
			currentYear = yearFormat.format(currentDate);

			// Print the current year
			System.out.println("Current Year: " + currentYear);

		} catch (Exception e) {
			System.err.println("Error processing year: " + e.getMessage());
		}
		return currentYear;
	}

	public boolean fillOutFormAndCheckSearchButton(String firstName, String lastName, String dob, String ssn) {
		boolean searchable = false;
		try {
			WebElement firstNameField = wait
					.until(ExpectedConditions.visibilityOfElementLocated(firstNameFieldLocator));
			firstNameField.sendKeys(firstName);

			WebElement lastNameField = wait.until(ExpectedConditions.visibilityOfElementLocated(lastNameFieldLocator));
			lastNameField.sendKeys(lastName);

			WebElement dobField = wait.until(ExpectedConditions.visibilityOfElementLocated(dobFieldLocator));
			dobField.clear();
			// Initialize the KendoDatePickerHandler
			KendoDatePickerHandler datePickerHandler = new KendoDatePickerHandler(driver);

			// Set the date in Kendo DatePicker (format MM/dd/yyyy)
			datePickerHandler.setKendoDatePickerValue(dobFieldLocator, dob);

			dobField.sendKeys(Keys.TAB);

			WebElement ssnField = wait.until(ExpectedConditions.visibilityOfElementLocated(ssnFieldLocator));
			System.out.println(ssn);
			ssnField.sendKeys(formatSSN(ssn));
			ssnField.sendKeys(Keys.TAB);
			WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

			WebElement searchButton = wait.until(ExpectedConditions.elementToBeClickable(searchButtonLocator));

			if (searchButton.isEnabled()) {
				searchable = true;

			} else {
				System.out.println("Search button is not enabled.");
				searchable = false;
			}
		} catch (Exception e) {
			System.out.println("Error while filling out the form or checking the Search button: " + e.getMessage());
		}
		return searchable;
	}

	public String generateRandomDate() {
		try {
			// Define the range of years
			int startYear = 1980;
			int endYear = 2000;

			// Create Calendar instances for the start and end dates
			Calendar start = Calendar.getInstance();
			start.set(startYear, Calendar.JANUARY, 1); // Set to January 1, 1980

			Calendar end = Calendar.getInstance();
			end.set(endYear, Calendar.DECEMBER, 31); // Set to December 31, 2000

			// Generate a random date between the start and end dates
			long randomMillis = ThreadLocalRandom.current().nextLong(start.getTimeInMillis(), end.getTimeInMillis());
			Date randomDate = new Date(randomMillis);

			// Format the date to "MM/dd/yyyy"
			SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy");
			return dateFormat.format(randomDate);

		} catch (Exception e) {
			System.err.println("Error generating random date: " + e.getMessage());
			return null;
		}
	}

	public boolean fillOutDetailsForAppImporting() {
		boolean saveEnabled = false;

		try {
			WebElement applicationDateField = wait
					.until(ExpectedConditions.visibilityOfElementLocated(applicationDateLocator));
			applicationDateField.clear();

			// Use existing KendoDatePickerHandler
			KendoDatePickerHandler datePickerHandler = new KendoDatePickerHandler(driver);
			datePickerHandler.setKendoDatePickerValue(applicationDateLocator, convertDate());

			// Wait for the save button to be visible

			WebElement saveButton = wait.until(ExpectedConditions.visibilityOfElementLocated(saveButtonLocator));

			WebElement searchButton = wait.until(ExpectedConditions.visibilityOfElementLocated(searchButtonLocator));

			System.out.println("Is displayed: " + saveButton.isDisplayed());
			searchButton.click();
			System.out.println("Is enabled: " + saveButton.isEnabled());
			// Wait for the save button to become clickable
			saveButton = wait.until(ExpectedConditions.elementToBeClickable(saveButtonLocator));

			// Verify if the button is enabled
			if (saveButton.isEnabled()) {
				saveEnabled = true;
				System.out.println("Save button is enabled and clickable.");
				saveButton.click();
				System.out.println("Save button clicked successfully.");
			} else {
				System.out.println("Save button is not enabled.");
			}

		} catch (Exception e) {
			System.err.println("Test failed: " + e.getMessage());
		}
		return saveEnabled;

	}

	public boolean verifyNewPersonButton() {
		boolean buttonLocated = false;
		try {
			WebElement newPersonButton = wait
					.until(ExpectedConditions.visibilityOfElementLocated(newPersonButtonLocator));

			// Assert that the New Person button is displayed
			if (newPersonButton.isDisplayed()) {
				System.out.println("New Person button is present and visible on the new page.");
				buttonLocated = true;
			}

		} catch (Exception e) {
			System.err.println("Test failed: " + e.getMessage());
		}
		return buttonLocated;

	}

	public boolean verifyHoH() {
		boolean isHoh = false;
		WebElement headOfHouseholdLabel = wait
				.until(ExpectedConditions.visibilityOfElementLocated(headOfHouseholdLocator));

		// Verify that the label is displayed
		Assert.assertTrue(headOfHouseholdLabel.isDisplayed(), "Head of Household label is not displayed.");
		if (headOfHouseholdLabel.isDisplayed()) {
			isHoh = true;
		}

		// Verify the text of the label
		String expectedText = "Doe jore";
		String actualText = headOfHouseholdLabel.getText();
		Assert.assertEquals(actualText, expectedText, "Head of Household name does not match the expected value.");

		System.out.println("Test passed: Head of Household label is displayed with the correct text.");
		return isHoh;
	}

	public void navigationSliderBar() {
		try {
			// Navigate to the page where the navigation sidebar exists
			driver.get("https://dev-test1.roeing.com/eapconnect-test/EAP/ApplicationAdd");

			// Wait for the navigation sidebar to be visible
			By sidebarLocator = By.id("navigation-sidebar");
			WebElement sidebar = wait.until(ExpectedConditions.visibilityOfElementLocated(sidebarLocator));

			// Verify that the sidebar is displayed
			Assert.assertTrue(sidebar.isDisplayed(), "Navigation sidebar is not displayed.");
			System.out.println("Navigation sidebar is visible.");

			// Click the toggle button to open the drawer
			By toggleButtonLocator = By.cssSelector(".sidebar-toggle-button");
			WebElement toggleButton = wait.until(ExpectedConditions.elementToBeClickable(toggleButtonLocator));
			toggleButton.click();

			// Wait for the drawer to open and verify its visibility
			By drawerLocator = By.id("navigation-drawer");
			WebElement drawer = wait.until(ExpectedConditions.visibilityOfElementLocated(drawerLocator));

			// Verify that the drawer is now visible
			Assert.assertTrue(drawer.isDisplayed(), "Navigation drawer is not opened.");
			System.out.println("Navigation drawer is visible.");

			// Verify menu items are present inside the drawer
			By dashboardMenuLocator = By
					.cssSelector("#navigation-menu .k-item a[href='/eapconnect-test/EAP/Dashboard']");
			WebElement dashboardMenu = wait.until(ExpectedConditions.visibilityOfElementLocated(dashboardMenuLocator));

			Assert.assertTrue(dashboardMenu.isDisplayed(), "Dashboard menu item is not visible.");
			System.out.println("Dashboard menu item is visible.");

			// Click on the 'Dashboard' menu item and verify the page URL
			dashboardMenu.click();

			// Wait for the page to load and check if the URL changes as expected
			String expectedUrl = "https://dev-test1.roeing.com/eapconnect-test/EAP/Dashboard";
			wait.until(ExpectedConditions.urlToBe(expectedUrl));
			Assert.assertEquals(driver.getCurrentUrl(), expectedUrl,
					"URL did not change to the expected Dashboard page.");

			System.out.println("Successfully navigated to the Dashboard page.");

		} catch (Exception e) {
			System.err.println("Test failed: " + e.getMessage());
		}
	}
	

	public void selectApplicationTaken(WebDriver driver, String optionToSelect) {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

		// Wait for spinner to disappear, if shown
		wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("loadingWaitText")));

		// Ensure the dropdown wrapper is present and clickable
		WebElement dropdownWrapper = wait.until(ExpectedConditions.elementToBeClickable(
		    By.cssSelector("span[aria-controls='AppliedAt_listbox']")));
		dropdownWrapper.click();

		// Wait for the dropdown options list to become visible
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("AppliedAt_listbox")));

		// Select the option "Phone"
		WebElement phoneOption = wait.until(ExpectedConditions.elementToBeClickable(
		    By.xpath("//ul[@id='AppliedAt_listbox']//li[.//span[text()='Phone']]")));
		phoneOption.click();

		// Optional: Assert selected value shows "Phone"
		WebElement selectedText = wait.until(ExpectedConditions.visibilityOfElementLocated(
		    By.cssSelector("span.k-input-value-text")));
		Assert.assertEquals(selectedText.getText().trim(), "Phone", "Selected application type is not 'Phone'");

		
	}
	
	
	 private void clickButtonById(String buttonId) {
	        WebElement button = wait.until(ExpectedConditions.elementToBeClickable(By.id(buttonId)));

	        // Scroll into view
	        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", button);

	        // Wait until displayed and enabled
	        wait.until(d -> button.isDisplayed() && button.isEnabled());

	        // Optional short pause to let overlays disappear
	        try {
	            Thread.sleep(500); // adjust as necessary
	        } catch (InterruptedException ignored) {}

	        // Try normal click, fallback to JS click if intercepted
	        try {
	            button.click();
	        } catch (ElementClickInterceptedException e) {
	            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", button);
	        }
	    }

	    // Household buttons
	    public void clickHouseholdNext() {
	        clickButtonById("btnHouseholdNextTab");
	    }

	    public void clickHouseholdSave() {
	        clickButtonById("btnHouseholdSave");
	    }

	    public void clickHouseholdCancel() {
	        clickButtonById("btnHouseholdCancel");
	    }

	    // Application buttons
	    public void clickApplicationNext() {
	        clickButtonById("btnApplicationNextTab");
	    }

	    public void clickApplicationSave() {
	        clickButtonById("btnApplicationSave");
	    }

	    public void clickApplicationCancel() {
	        clickButtonById("btnApplicationCancel");
	    }
	
	public void fillPhysicalAddressHouseNumber(WebDriver driver, String houseNumber) {
	    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
	    WebElement input = wait.until(ExpectedConditions.elementToBeClickable(By.id("PhysicalAddressHouseNumber")));

	    // Clear existing text
	    input.clear();

	    // Enter house number
	    input.sendKeys(houseNumber);

	    // Trigger change event to notify Kendo (via JS)
	    ((JavascriptExecutor) driver).executeScript(
	        "var input = document.getElementById('PhysicalAddressHouseNumber');" +
	        "var event = new Event('change', { bubbles: true });" +
	        "input.dispatchEvent(event);"
	    );
	}

	public void fillPhysicalAddressStreet(WebDriver driver, String streetAddress) {
	    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
	    WebElement input = wait.until(ExpectedConditions.elementToBeClickable(By.id("PhysicalAddressStreet")));

	    // Clear existing text
	    input.clear();

	    // Enter street address
	    input.sendKeys(streetAddress);

	    // Trigger change event to notify Kendo MaskedTextBox
	    ((JavascriptExecutor) driver).executeScript(
	        "var input = document.getElementById('PhysicalAddressStreet');" +
	        "var event = new Event('change', { bubbles: true });" +
	        "input.dispatchEvent(event);"
	    );
	}

	public void fillRandomZipCode(WebDriver driver) {
	    List<String> zipCodes = Arrays.asList(
	        "46507", "46514", "46515", "46516", "46517", "46526", "46527", "46528", "46540",
	        "46543", "46550", "46553", "46573", "46910", "46912", "46922", "46931", "46935",
	        "46939", "46945", "46975", "46502", "46508", "46510", "46524", "46538", "46539",
	        "46542", "46555", "46562", "46982"
	    );

	    String randomZip = zipCodes.get(new Random().nextInt(zipCodes.size()));
	    String zipToEnter = randomZip + "-0000";  // Kendo expects ZIP+4 format

	    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
	    WebElement zipInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("PhysicalAddressFullZipCode")));

	    // Focus the field using JS (Kendo sometimes blocks direct typing)
	    ((JavascriptExecutor) driver).executeScript("arguments[0].focus();", zipInput);

	    // Clear the existing content using JS to avoid masking issues
	    ((JavascriptExecutor) driver).executeScript("arguments[0].value = '';", zipInput);

	    // Type the ZIP
	    zipInput.sendKeys(zipToEnter);

	    // Manually trigger 'change' and 'blur' to make Kendo validate/update the value
	    ((JavascriptExecutor) driver).executeScript(
	        "var input = document.getElementById('PhysicalAddressFullZipCode');" +
	        "input.dispatchEvent(new Event('change', { bubbles: true }));" +
	        "input.dispatchEvent(new Event('blur'));"
	    );

	    // wait for value to reflect
	    try {
	        Thread.sleep(300);
	    } catch (InterruptedException ignored) {}

	   

	    System.out.println("Entered and validated ZIP: " + zipToEnter);
	}
	
	public void clickEditMemberButton() {
	    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

	    WebElement editButton = wait.until(ExpectedConditions.elementToBeClickable(By.id("btnEditMember")));
	    ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", editButton);

	    try {
	        editButton.click();
	    } catch (ElementClickInterceptedException e) {
	        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", editButton);
	    }

	    //Print page source
	    System.out.println("After click: " + driver.getPageSource());

	    WebDriverWait postClickWait = new WebDriverWait(driver, Duration.ofSeconds(40));
	    postClickWait.until(ExpectedConditions.or(
	        ExpectedConditions.visibilityOfElementLocated(By.xpath("//h5[contains(text(), 'Edit')]")),
	        ExpectedConditions.visibilityOfElementLocated(By.xpath("//h3[contains(text(), 'Edit')]")),
	        ExpectedConditions.visibilityOfElementLocated(By.xpath("//h2[contains(text(), 'Edit')]"))
	    ));
	}
	
	public void selectGender(WebDriver driver, String genderToSelect) {
	    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

	    // Open the dropdown wrapper
	    WebElement dropdownWrapper = wait.until(ExpectedConditions.elementToBeClickable(
	        By.xpath("//span[@role='combobox' and @aria-labelledby='GenderKey_label']")));
	    ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", dropdownWrapper);
	    dropdownWrapper.click();

	    // Wait for the listbox to appear
	    wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("GenderKey_listbox")));

	    // Select matching item
	    List<WebElement> options = driver.findElements(By.xpath("//ul[@id='GenderKey_listbox']/li"));
	    boolean found = false;
	    for (WebElement option : options) {
	        if (option.getText().trim().equalsIgnoreCase(genderToSelect)) {
	            wait.until(ExpectedConditions.elementToBeClickable(option)).click();
	            found = true;
	            break;
	        }
	    }

	    Assert.assertTrue(found, "Gender option '" + genderToSelect + "' not found or clickable");

	    // Optional wait for value to appear in UI
	    wait.until(ExpectedConditions.textToBePresentInElementLocated(
	        By.xpath("//span[@role='combobox' and @aria-labelledby='GenderKey_label']//span[contains(@class,'k-input-value-text')]"),
	        genderToSelect));
	}


	public void selectRace(WebDriver driver, String raceToSelect) {
	    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

	    // Click the dropdown wrapper
	    WebElement dropdownWrapper = wait.until(ExpectedConditions.elementToBeClickable(
	        By.xpath("//span[@role='combobox' and @aria-labelledby='RaceKey_label']")
	    ));
	    ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", dropdownWrapper);
	    dropdownWrapper.click();

	    // Wait for dropdown list to appear
	    wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("RaceKey_listbox")));

	    // Select the race
	    List<WebElement> options = driver.findElements(By.xpath("//ul[@id='RaceKey_listbox']/li"));
	    boolean found = false;
	    for (WebElement option : options) {
	        if (option.getText().trim().equalsIgnoreCase(raceToSelect)) {
	            wait.until(ExpectedConditions.elementToBeClickable(option)).click();
	            found = true;
	            break;
	        }
	    }

	    Assert.assertTrue(found, "Race option '" + raceToSelect + "' not found or not clickable");

	    // Wait until the selected value is updated in the UI
	    wait.until(ExpectedConditions.textToBePresentInElementLocated(
	        By.xpath("//span[@role='combobox' and @aria-labelledby='RaceKey_label']//span[contains(@class,'k-input-value-text')]"),
	        raceToSelect));
	}


	public void selectEthnicity(WebDriver driver, String ethnicityToSelect) {
	    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

	    // Wait for the wrapper span (combobox) to be clickable
	    WebElement dropdownWrapper = wait.until(ExpectedConditions.elementToBeClickable(
	        By.xpath("//span[@role='combobox' and @aria-labelledby='EthnicityKey_label']")));
	    
	    // Scroll into view and click to open the dropdown
	    ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", dropdownWrapper);
	    dropdownWrapper.click();

	    // Wait for the dropdown list to appear
	    wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("EthnicityKey_listbox")));

	    // Grab all ethnicity options
	    List<WebElement> options = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(
	        By.xpath("//ul[@id='EthnicityKey_listbox']/li")));

	    boolean found = false;
	    for (WebElement option : options) {
	        if (option.getText().trim().equalsIgnoreCase(ethnicityToSelect)) {
	            wait.until(ExpectedConditions.elementToBeClickable(option)).click();
	            found = true;
	            break;
	        }
	    }

	    Assert.assertTrue(found, "Ethnicity option '" + ethnicityToSelect + "' was not found or clickable.");

	    // Optional short pause
	    try { Thread.sleep(500); } catch (InterruptedException ignored) {}
	}

	public void selectMilitaryStatus(WebDriver driver, String statusToSelect) {
	    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

	    // Find the visible wrapper of the Kendo dropdown using the associated label ID
	    WebElement dropdownWrapper = wait.until(ExpectedConditions.elementToBeClickable(
	        By.xpath("//span[@role='combobox' and @aria-labelledby='MilitaryStatusKey_label']")
	    ));

	    // Confirm dropdown is enabled
	    String ariaDisabled = dropdownWrapper.getAttribute("aria-disabled");
	    Assert.assertEquals("false", ariaDisabled, "Military Status dropdown is disabled");

	    // Scroll into view and click to open dropdown
	    ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", dropdownWrapper);
	    dropdownWrapper.click();

	    // Wait for dropdown list to appear
	    WebElement listBox = wait.until(ExpectedConditions.visibilityOfElementLocated(
	        By.id("MilitaryStatusKey_listbox")
	    ));

	    // Select the option by visible text
	    WebElement optionToClick = wait.until(ExpectedConditions.elementToBeClickable(
	        By.xpath("//ul[@id='MilitaryStatusKey_listbox']/li[normalize-space(text())='" + statusToSelect + "']")
	    ));
	    optionToClick.click();

	    // Wait until selection is reflected in the visible dropdown text
	    WebElement selectedText = wait.until(ExpectedConditions.visibilityOfElementLocated(
	        By.xpath("//span[@role='combobox' and @aria-labelledby='MilitaryStatusKey_label']//span[contains(@class,'k-input-value-text')]")
	    ));

	    String actual = selectedText.getText().trim();
	    Assert.assertEquals(actual, statusToSelect, "Military Status selection mismatch");
	}




	
	public void clickSaveButton(WebDriver driver) {
	    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
	    WebElement saveBtn = wait.until(ExpectedConditions.elementToBeClickable(
	        By.id("Application_Members_Edit_Application_MembersGrid_Edit_btnMemberSave")
	    ));

	    // Scroll into view
	    ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", saveBtn);

	    try {
	        saveBtn.click();
	    } catch (ElementClickInterceptedException e) {
	        // fallback to JavaScript click if normal click fails
	        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", saveBtn);
	    }
	}
	
	public void clickCancelButton(WebDriver driver) {
	    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
	    WebElement cancelBtn = wait.until(ExpectedConditions.elementToBeClickable(
	        By.id("Application_Members_Edit_Application_MembersGrid_Edit_btnMemberCancel")
	    ));

	    // Scroll into view
	    ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", cancelBtn);

	    try {
	        cancelBtn.click();
	    } catch (ElementClickInterceptedException e) {
	        // fallback to JavaScript click if normal click fails
	        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", cancelBtn);
	    }
	}






}
