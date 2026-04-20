package ru.aigul.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class LoginPage extends BasePage {

    private static final By LOGIN_FIELD = By.xpath(
            "//form[@action='/session']//input[(@name='login' or @id='login_field')"
            + " and not(@type='hidden') and not(@disabled)]");
    private static final By PASSWORD_FIELD = By.xpath(
            "//form[@action='/session']//input[(@name='password' or @id='password')"
            + " and @type='password' and not(@disabled)]");
    private static final By SIGN_IN_BUTTON = By.xpath(
            "//form[@action='/session']//input[@type='submit' and not(@disabled)]"
            + " | //form[@action='/session']//button[@type='submit' and not(@disabled)]");
    private static final By FORGOT_PASSWORD_LINK = By.xpath(
            "//a[contains(@href,'password_reset') or contains(text(),'Forgot password')]");
    private static final By CREATE_ACCOUNT_LINK = By.xpath(
            "//a[contains(@href,'signup') or contains(text(),'Create an account')"
            + " or contains(text(),'create an account')]");

    public void waitForLoad() {
        getWait().until(ExpectedConditions.presenceOfElementLocated(By.xpath("//input[@name='login']")));
    }

    public WebElement getLoginField() {
        return getWait().until(ExpectedConditions.visibilityOfElementLocated(LOGIN_FIELD));
    }

    public WebElement getPasswordField() {
        return getWait().until(ExpectedConditions.visibilityOfElementLocated(PASSWORD_FIELD));
    }

    public WebElement getSignInButton() {
        return getWait().until(ExpectedConditions.elementToBeClickable(SIGN_IN_BUTTON));
    }

    public WebElement getForgotPasswordLink() {
        return getWait().until(ExpectedConditions.presenceOfElementLocated(FORGOT_PASSWORD_LINK));
    }

    public WebElement getCreateAccountLink() {
        return getWait().until(ExpectedConditions.presenceOfElementLocated(CREATE_ACCOUNT_LINK));
    }

    public SignUpPage clickCreateAccount() {
        getWait().until(ExpectedConditions.elementToBeClickable(CREATE_ACCOUNT_LINK)).click();
        return new SignUpPage();
    }

    public PasswordResetPage clickForgotPassword() {
        getWait().until(ExpectedConditions.elementToBeClickable(FORGOT_PASSWORD_LINK)).click();
        return new PasswordResetPage();
    }
}

