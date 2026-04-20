package ru.aigul.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class PullRequestPage extends BasePage {

    private static final By PR_STATE_OPEN = By.xpath(
            "//*[contains(@class,'State') and contains(@title,'Open')]"
            + " | //*[contains(@class,'State--open')]");
    // On a PR page the commits tab href always contains /pull/<n>/commits
    private static final By COMMITS_TAB = By.xpath(
            "//a[contains(@href,'/pull/') and contains(@href,'/commits')]"
            + " | //a[contains(@href,'commits') and (contains(@class,'tabnav-tab')"
            + "       or contains(@class,'UnderlineNav-item') or @role='tab')]"
            + " | //*[contains(@id,'commits_tab')]");
    private static final By FILES_TAB = By.xpath(
            "//a[contains(@href,'/pull/') and contains(@href,'/files')]"
            + " | //a[contains(@href,'files') and (contains(@class,'tabnav-tab')"
            + "       or contains(@class,'UnderlineNav-item') or @role='tab')]"
            + " | //*[contains(@id,'files_tab')]");
    private static final By DIFF = By.xpath(
            "//div[contains(@class,'diff')] | //div[contains(@id,'diff')] | //div[contains(@class,'file-diff')]");
    private static final By CLOSE_BUTTON = By.xpath(
            "//button[.//span[contains(text(),'Close pull request')]]"
            + " | //button[contains(text(),'Close pull request')]"
            + " | //button[contains(@name,'comment_and_close')]");
    private static final By CLOSED_STATE = By.xpath(
            "//*[contains(@class,'State--closed')] | //*[contains(@title,'Closed')]");

    public void waitForLoad() {
        boolean pageLoaded = false;
        int maxRetries = 5;
        int attempt = 0;

        while (!pageLoaded && attempt < maxRetries) {
            try {
                List<WebElement> errorElements = driver().findElements(By.xpath(
                        "//*[contains(text(),'Your browser did something unexpected')]"));
                if (!errorElements.isEmpty() && errorElements.get(0).isDisplayed()) {
                    driver().navigate().refresh();
                    getWait().until(ExpectedConditions.jsReturnsValue("return document.readyState === 'complete';"));
                    attempt++;
                    continue;
                }
                getWait().until(ExpectedConditions.presenceOfElementLocated(By.xpath("//h1")));
                getWait().until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[contains(@class,'State')]")));
                pageLoaded = true;
            } catch (TimeoutException e) {
                attempt++;
                if (attempt < maxRetries) {
                    driver().navigate().refresh();
                    getWait().until(ExpectedConditions.jsReturnsValue("return document.readyState === 'complete';"));
                }
            }
        }

        if (!pageLoaded) {
            throw new RuntimeException("PR page failed to load after " + maxRetries
                    + " attempts. Final URL: " + driver().getCurrentUrl());
        }
    }

    public WebElement getTitle() {
        return getWait().until(d -> {
            try {
                WebElement el = d.findElement(By.xpath("//h1//bdi[contains(@class,'js-issue-title')]"));
                if (!el.getText().trim().isEmpty()) return el;
            } catch (NoSuchElementException ignored) {}
            try {
                WebElement el = d.findElement(By.xpath("//h1//span[contains(@class,'markdown-title')]"));
                if (!el.getText().trim().isEmpty()) return el;
            } catch (NoSuchElementException ignored) {}
            try {
                WebElement el = d.findElement(By.xpath("//h1//*[text()]"));
                if (!el.getText().trim().isEmpty()) return el;
            } catch (NoSuchElementException ignored) {}
            return null;
        });
    }

    public WebElement getOpenState() {
        return getWait().until(ExpectedConditions.presenceOfElementLocated(PR_STATE_OPEN));
    }

    public WebElement getCommitsTab() {
        return getWait().until(ExpectedConditions.presenceOfElementLocated(COMMITS_TAB));
    }

    public WebElement getFilesTab() {
        return getWait().until(ExpectedConditions.presenceOfElementLocated(FILES_TAB));
    }

    public void clickFilesTab() {
        getFilesTab().click();
    }

    public WebElement getDiff() {
        return getWait().until(ExpectedConditions.presenceOfElementLocated(DIFF));
    }

    public void closePR() {
        WebElement closeButton = getWait().until(ExpectedConditions.elementToBeClickable(CLOSE_BUTTON));
        ((JavascriptExecutor) driver()).executeScript("arguments[0].click();", closeButton);
        getWait().until(ExpectedConditions.presenceOfElementLocated(CLOSED_STATE));
    }
}

