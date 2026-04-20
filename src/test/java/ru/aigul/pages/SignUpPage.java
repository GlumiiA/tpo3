package ru.aigul.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class SignUpPage extends BasePage {

    private static final By EMAIL_FIELD = By.xpath(
            "//input[@type='email' or @name='email']"
            + " | //input[contains(@placeholder,'mail') or contains(@placeholder,'Email')]");
    private static final By HEADING = By.xpath("//h1 | //h2 | //*[contains(@class,'heading')]");

    public boolean isOnPage() {
        getWait().until(ExpectedConditions.urlContains("/signup"));
        return driver().getCurrentUrl().contains("/signup");
    }

    public WebElement getEmailField() {
        return getWait().until(ExpectedConditions.presenceOfElementLocated(EMAIL_FIELD));
    }

    public WebElement getHeading() {
        return getWait().until(ExpectedConditions.presenceOfElementLocated(HEADING));
    }
}

