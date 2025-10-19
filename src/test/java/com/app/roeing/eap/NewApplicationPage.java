package com.app.roeing.eap;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class NewApplicationPage {
    private WebDriver driver;
    private WebDriverWait wait;

    // Locators for the New Application page header and form fields
    private By pageHeaderLocator = By.xpath("//label[contains(text(),'Enter the basic information for the Head of Household')]");

    private By firstNameFieldLocator = By.id("FirstName");
    private By lastNameFieldLocator = By.id("LastName");
    private By ssnFieldLocator = By.id("SSN");
    private By dobFieldLocator = By.id("DateOfBirth");

    public NewApplicationPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // Method to verify if the New Application page has loaded
    public boolean isNewApplicationPageLoaded() {
        try {
            WebElement pageHeader = wait.until(ExpectedConditions.visibilityOfElementLocated(pageHeaderLocator));
            this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));

            return pageHeader.isDisplayed();
        } catch (Exception e) {
            System.out.println("New Application page not loaded: " + e.getMessage());
            return false;
        }
    }

    // Method to check if all required fields are visible
    public boolean areRequiredFieldsPresent() {
        try {
        	WebElement firsttNameField = wait.until(ExpectedConditions.visibilityOfElementLocated(firstNameFieldLocator));
            WebElement lastNameField = wait.until(ExpectedConditions.visibilityOfElementLocated(lastNameFieldLocator));
            WebElement ssnField = wait.until(ExpectedConditions.visibilityOfElementLocated(ssnFieldLocator));
            WebElement dobField = wait.until(ExpectedConditions.visibilityOfElementLocated(dobFieldLocator));

            return firsttNameField.isDisplayed() && lastNameField.isDisplayed() && ssnField.isDisplayed() && dobField.isDisplayed();
        } catch (Exception e) {
            System.out.println("Required fields not found: " + e.getMessage());
            return false;
        }
    }

    // Method to fill out the form
    public void fillOutForm(String firstName, String lastName, String ssn, String dateOfBirth) {
        try {
        	WebElement firstNameField = wait.until(ExpectedConditions.visibilityOfElementLocated(firstNameFieldLocator));
        	WebElement lastNameField = wait.until(ExpectedConditions.visibilityOfElementLocated(lastNameFieldLocator));
            WebElement ssnField = wait.until(ExpectedConditions.visibilityOfElementLocated(ssnFieldLocator));
            WebElement dobField = wait.until(ExpectedConditions.visibilityOfElementLocated(dobFieldLocator));
            
            firstNameField.sendKeys(firstName);
            lastNameField.sendKeys(lastName);
            ssnField.sendKeys(ssn);
            dobField.sendKeys(dateOfBirth);
        } catch (Exception e) {
            System.out.println("Error while filling out the form: " + e.getMessage());
        }
    }

    // Combined method to verify the page and form fields
    public boolean verifyNewApplicationForm() {
        if (!isNewApplicationPageLoaded()) {
            System.out.println("Page did not load successfully.");
            return false;
        }
        if (!areRequiredFieldsPresent()) {
            System.out.println("Required fields are missing.");
            return false;
        }
        return true;
    }
}