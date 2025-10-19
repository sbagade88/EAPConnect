package com.app.roeing.eap;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class KendoDatePickerHandler {

    private WebDriver driver;

    public KendoDatePickerHandler(WebDriver driver) {
        this.driver = driver;
    }

    // the date using Kendo DatePicker's JavaScript API
    public void setKendoDatePickerValue(By dateFieldLocator, String date) {
        try {
            // Locate the input field
            WebElement dateField = driver.findElement(dateFieldLocator);

            // Using JavaScript to set the date using the Kendo UI DatePicker API
            JavascriptExecutor js = (JavascriptExecutor) driver;
            String script = "var datepicker = $('#" + dateField.getAttribute("id") + "').data('kendoDatePicker');" +
                            "datepicker.value(new Date('" + date + "'));";
            js.executeScript(script);

            // Optionally, trigger the change event if needed (to validate changes)
            js.executeScript("datepicker.trigger('change');");

            System.out.println("Date set to: " + date);
        } catch (Exception e) {
            System.err.println("Error setting date: " + e.getMessage());
        }
    }
}
