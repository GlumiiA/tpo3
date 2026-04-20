package ru.aigul.pages;

import org.openqa.selenium.support.ui.ExpectedConditions;

public class PasswordResetPage extends BasePage {

    public boolean isOnPage() {
        getWait().until(ExpectedConditions.urlContains("password_reset"));
        return driver().getCurrentUrl().contains("password_reset");
    }
}

