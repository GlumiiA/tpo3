package ru.aigul.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class RepoPage extends BasePage {

    private static final By FILE_TREE = By.xpath(
            "//a[contains(@class,'Link--primary') and (contains(@href,'/blob/') or contains(@href,'/tree/'))]"
            + " | //a[contains(@href,'/blob/main/') or contains(@href,'/tree/main/')]"
            + " | //div[@role='grid'] | //table[contains(@class,'files')]"
            + " | //table[.//a[contains(@href,'/blob/') or contains(@href,'/tree/')]]"
            + " | //div[contains(@aria-label,'files') or contains(@aria-label,'Files')]");
    private static final By README_CONTENT = By.xpath(
            "//*[contains(@class,'markdown-body')] | //article | //div[contains(@id,'readme')]");
    private static final By FILE_LINKS = By.xpath(
            "//a[contains(@class,'Link--primary')"
            + " and (contains(@href,'/blob/') or contains(@href,'/tree/'))]");
    // GitHub uses aria-label on star buttons in newer UI; form-based action as fallback
    private static final By STAR_BUTTON = By.xpath(
            "//button[@aria-label='Star this repository']"
            + " | //form[contains(@action,'/star') and not(contains(@action,'/unstar'))]//button"
            + " | //button[normalize-space(.)='Star']");
    private static final By UNSTAR_BUTTON = By.xpath(
            "//button[@aria-label='Unstar this repository']"
            + " | //form[contains(@action,'/unstar')]//button"
            + " | //button[normalize-space(.)='Unstar' or normalize-space(.)='Starred']");

    public WebElement getFileTree() {
        return getWait().until(ExpectedConditions.presenceOfElementLocated(FILE_TREE));
    }

    public WebElement getReadmeContent() {
        return getWait().until(ExpectedConditions.presenceOfElementLocated(README_CONTENT));
    }

    public List<WebElement> getFileLinks() {
        return getWait().until(ExpectedConditions.presenceOfAllElementsLocatedBy(FILE_LINKS));
    }

    public String getTitle() {
        return driver().getTitle();
    }

    public boolean isStarred() {
        return !driver().findElements(UNSTAR_BUTTON).isEmpty();
    }

    public void clickStar() {
        jsClick(getWait().until(ExpectedConditions.presenceOfElementLocated(STAR_BUTTON)));
        getWait().until(ExpectedConditions.presenceOfElementLocated(UNSTAR_BUTTON));
    }

    public void clickUnstar() {
        jsClick(getWait().until(ExpectedConditions.presenceOfElementLocated(UNSTAR_BUTTON)));
        getWait().until(ExpectedConditions.presenceOfElementLocated(STAR_BUTTON));
    }

    private void jsClick(WebElement element) {
        ((JavascriptExecutor) driver()).executeScript("arguments[0].scrollIntoView(true);", element);
        ((JavascriptExecutor) driver()).executeScript("arguments[0].click();", element);
    }

    public boolean isFork(String sourceRepo) {
        By forkedFrom = By.xpath(
                "//span[contains(.,'forked from')] | //a[contains(@href,'" + sourceRepo + "')]");
        return !driver().findElements(forkedFrom).isEmpty();
    }
}

