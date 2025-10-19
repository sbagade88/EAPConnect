package com.app.roeing.eap;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.net.UrlChecker.TimeoutException;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;

public class MicrosoftLoginPage {
    private WebDriver driver;
    private WebDriverWait wait;

    @FindBy(id = "i0116") // Email input
    private WebElement emailField;

    @FindBy(id = "idSIButton9") // Next or Sign In button
    private WebElement nextButton;

    public MicrosoftLoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        PageFactory.initElements(driver, this);
    }

    public void enterEmail(String email) {
        wait.until(ExpectedConditions.visibilityOf(emailField));
        emailField.clear();
        emailField.sendKeys(email);
        nextButton.click();
        System.out.println("Email entered: " + email);
    }

    // Use this method if you're manually entering the password
    public void waitForManualLoginToComplete() {
        System.out.println("Waiting for manual login...");

        WebDriverWait manualWait = new WebDriverWait(driver, Duration.ofMinutes(3)); // Give yourself time

        try {
            boolean redirected = manualWait.until(driver -> {
                String currentUrl = driver.getCurrentUrl();
                System.out.println("Current URL: " + currentUrl);
                return !currentUrl.contains("login.microsoftonline.com");
            });

            if (redirected) {
                System.out.println("Manual login completed. Redirected to app.");
            } else {
                throw new RuntimeException("Still on Microsoft login page. Timeout?");
            }

        } catch (Exception e) {
            throw new RuntimeException("Manual login did not complete in time: " + e.getMessage());
        }
    }

    public void enterPassword(String password) throws TimeoutException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

        String currentUrl = driver.getCurrentUrl();
        String pageTitle = driver.getTitle();

        System.out.println("enterPassword() called");
        System.out.println("Current URL: " + currentUrl);
        System.out.println("Title: " + pageTitle);

        if (currentUrl.contains("/eapconnect-test") || pageTitle.contains("Welcome")) {
            System.out.println("Already on target page. Skipping Microsoft login.");
            return;
        }

        wait.until(ExpectedConditions.urlContains("login.microsoftonline.com"));

        WebElement passwordField = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("i0118")));
        passwordField.sendKeys(password);
        WebElement signInBtn = wait.until(ExpectedConditions.elementToBeClickable(By.id("idSIButton9")));
        signInBtn.click();
        System.out.println("Password entered and login submitted.");
    }

    public void handleStaySignedInPrompt() {
        try {
            WebElement yesButton = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//input[@value='Yes']")));
            yesButton.click();
            System.out.println("Clicked 'Yes' on stay signed in prompt.");
        } catch (Exception e) {
            List<WebElement> iframes = driver.findElements(By.tagName("iframe"));
            for (WebElement iframe : iframes) {
                driver.switchTo().frame(iframe);
                try {
                    WebElement yesButton = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//input[@value='Yes']")));
                    yesButton.click();
                    System.out.println("Clicked 'Yes' inside iframe.");
                    driver.switchTo().defaultContent();
                    return;
                } catch (Exception ignored) {
                    driver.switchTo().defaultContent();
                }
            }
            System.out.println("Stay signed in prompt not found.");
        }
    }

    public void takeScreenshot(String filePath) {
        File srcFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        try {
            FileUtils.copyFile(srcFile, new File(filePath));
            System.out.println("Screenshot saved at: " + filePath);
        } catch (IOException e) {
            System.out.println("Failed to save screenshot: " + e.getMessage());
        }
    }
}
