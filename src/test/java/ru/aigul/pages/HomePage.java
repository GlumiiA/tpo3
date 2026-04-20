package ru.aigul.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class HomePage extends BasePage {

    private static final By SIGN_UP_LINK = By.xpath("//a[contains(@href,'signup')]");

    public void waitForLoad() {
        getWait().until(ExpectedConditions.presenceOfElementLocated(By.xpath("//body")));
    }

    public WebElement getSignUpLink() {
        return getWait().until(ExpectedConditions.presenceOfElementLocated(SIGN_UP_LINK));
    }

    public SignUpPage clickSignUp() {
        getSignUpLink().click();
        return new SignUpPage();
    }
}
