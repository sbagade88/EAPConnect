package com.app.roeing.eap;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class LastNameFieldValidation {
    private WebDriver driver;
    private WebDriverWait wait;

    // Locator for the Last Name input field
    private By lastNameFieldLocator = By.id("LastName");

    public LastNameFieldValidation(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // Method to check if the field is present
    public boolean isLastNameFieldPresent() {
        try {
            WebElement lastNameField = wait.until(ExpectedConditions.visibilityOfElementLocated(lastNameFieldLocator));
            return lastNameField.isDisplayed();
        } catch (Exception e) {
            System.out.println("Last Name field not found: " + e.getMessage());
            return false;
        }
    }

    // Method to assert the placeholder attribute
    public boolean isPlaceholderCorrect(String expectedPlaceholder) {
        try {
            WebElement lastNameField = driver.findElement(lastNameFieldLocator);
            String actualPlaceholder = lastNameField.getAttribute("placeholder");
            return actualPlaceholder.equals(expectedPlaceholder);
        } catch (Exception e) {
            System.out.println("Unable to validate placeholder: " + e.getMessage());
            return false;
        }
    }

    // Method to assert the required validation message
    public boolean isValidationMessageCorrect(String expectedMessage) {
        try {
            WebElement lastNameField = driver.findElement(lastNameFieldLocator);
            String actualValidationMessage = lastNameField.getAttribute("data-val-required");
            return actualValidationMessage.equals(expectedMessage);
        } catch (Exception e) {
            System.out.println("Unable to validate required message: " + e.getMessage());
            return false;
        }
    }

    // Combined method for full validation
    public void validateLastNameField() {
        if (isLastNameFieldPresent()) {
            System.out.println("Last Name field is displayed.");
            if (isPlaceholderCorrect("Enter a Last Name")) {
                System.out.println("Placeholder is correct.");
            } else {
                System.out.println("Placeholder is incorrect.");
            }
            if (isValidationMessageCorrect("The Last Name field is required.")) {
                System.out.println("Validation message is correct.");
            } else {
                System.out.println("Validation message is incorrect.");
            }
        } else {
            System.out.println("Last Name field is not present on the page.");
        }
    }
}
