package ru.aigul.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class ComparePage extends BasePage {

    private static final By MERGE_STATUS = By.xpath(
            "//*[contains(text(), 'Able to merge') or contains(text(), 'can be automatically merged')"
            + " or contains(@class, 'merge')]");
    private static final By COMMIT_INFO = By.xpath(
            "//*[contains(@class, 'commit') or contains(text(), 'commit')]");

    public boolean isOnPage() {
        return driver().getCurrentUrl().contains("/compare/");
    }

    public WebElement getMergeStatus() {
        return getWait().until(ExpectedConditions.presenceOfElementLocated(MERGE_STATUS));
    }

    public WebElement getCommitInfo() {
        return getWait().until(ExpectedConditions.presenceOfElementLocated(COMMIT_INFO));
    }
}

