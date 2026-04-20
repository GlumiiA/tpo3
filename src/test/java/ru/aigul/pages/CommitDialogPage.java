package ru.aigul.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class CommitDialogPage extends BasePage {

    private static final By COMMIT_MESSAGE_INPUT = By.id("commit-message-input");
    private static final By CONFIRM_BUTTON = By.xpath(
            "//button[@data-variant='primary' and .//span[text()='Commit changes']]"
            + " | //button[@data-hotkey='Mod+Enter']");
    private static final By NEW_BRANCH_LABEL = By.xpath(
            "//label[contains(.,'Create a new branch') and contains(.,'pull request')]");

    public void waitForLoad() {
        getWait().until(ExpectedConditions.visibilityOfElementLocated(COMMIT_MESSAGE_INPUT));
    }

    public void setMessage(String message) {
        WebElement input = getWait().until(ExpectedConditions.visibilityOfElementLocated(COMMIT_MESSAGE_INPUT));
        input.clear();
        input.sendKeys(message);
    }

    public void selectNewBranch() {
        WebElement label = getWait().until(ExpectedConditions.elementToBeClickable(NEW_BRANCH_LABEL));
        ((JavascriptExecutor) driver()).executeScript("arguments[0].click();", label);
    }

    public void clickConfirm() {
        String beforeUrl = driver().getCurrentUrl();
        WebElement button = getWait().until(ExpectedConditions.elementToBeClickable(CONFIRM_BUTTON));
        ((JavascriptExecutor) driver()).executeScript("arguments[0].click();", button);
        getWait().until(d -> !d.getCurrentUrl().equals(beforeUrl));
    }

    public void clickPropose() {
        WebElement button = getWait().until(ExpectedConditions.elementToBeClickable(CONFIRM_BUTTON));
        ((JavascriptExecutor) driver()).executeScript("arguments[0].click();", button);
        getWait().until(ExpectedConditions.or(
                ExpectedConditions.urlContains("/compare/"),
                ExpectedConditions.urlContains("/pull/")));
    }
}

