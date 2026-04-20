package ru.aigul.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class IssueDetailPage extends BasePage {

    private static final By ISSUE_TITLE = By.xpath(
            "//h1//span[contains(@class,'title')] | //h1//bdi | //h1/span"
            + " | //*[contains(@class,'gh-header-title')]");
    private static final By COMMENT_SECTION = By.xpath(
            "//div[contains(@class,'comment')] | //div[contains(@class,'timeline')]"
            + " | //div[contains(@class,'discussion')]");
    private static final By OPEN_STATE = By.xpath(
            "//*[contains(@class,'State') and contains(text(),'Open')]"
            + " | //*[contains(@title,'Open')]"
            + " | //*[@data-testid='state-label']"
            + " | //*[contains(@class,'open')]//span[contains(text(),'Open')]");
    private static final By CLOSED_STATE = By.xpath(
            "//*[@data-testid='header-state' and @data-status='issueClosed']"
            + " | //*[@data-testid='header-state' and contains(.,'Closed')]"
            + " | //*[contains(@class,'State--closed')]");
    private static final By COMMENT_BOX = By.xpath(
            "//textarea[contains(@placeholder,'Markdown')] | //textarea[@name='comment[body]']"
            + " | //textarea[contains(@placeholder,'comment') or contains(@placeholder,'Comment')]"
            + " | //textarea[contains(@id,'new_comment')]");
    private static final By COMMENT_BUTTON = By.xpath(
            "//button[@data-variant='primary' and .//span[text()='Comment']]"
            + " | //button[.//span[text()='Comment'] and not(.//span[contains(text(),'Close')])]"
            + " | //button[contains(text(),'Comment') and not(contains(text(),'Close'))]");
    private static final By CLOSE_BUTTON = By.xpath(
            "//button[.//span[text()='Close issue']]"
            + " | //button[.//span[contains(text(),'Close with comment')]]"
            + " | //button[contains(text(),'Close issue')]"
            + " | //button[contains(@name,'comment_and_close')]");

    public boolean isOnPage() {
        getWait().until(ExpectedConditions.urlContains("/issues/"));
        return driver().getCurrentUrl().contains("/issues/");
    }

    public WebElement getTitle() {
        return getWait().until(ExpectedConditions.presenceOfElementLocated(ISSUE_TITLE));
    }

    public WebElement getCommentSection() {
        return getWait().until(ExpectedConditions.presenceOfElementLocated(COMMENT_SECTION));
    }

    public WebElement getOpenStateBadge() {
        return getWait().until(ExpectedConditions.presenceOfElementLocated(OPEN_STATE));
    }

    public void submitComment(String text) {
        WebElement commentBox = getWait().until(ExpectedConditions.presenceOfElementLocated(COMMENT_BOX));
        commentBox.sendKeys(text);
        WebElement commentButton = getWait().until(ExpectedConditions.elementToBeClickable(COMMENT_BUTTON));
        ((JavascriptExecutor) driver()).executeScript("arguments[0].click();", commentButton);
        String waitText = text.length() > 20 ? text.substring(0, 20) : text;
        getWait().until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//*[contains(@class,'comment-body') or contains(@class,'timeline-comment')"
                        + " or contains(@class,'markdown-body')]"
                        + "//*[contains(text(),'" + waitText + "')]")));
    }

    public void closeIssue() {
        WebElement closeButton = getWait().until(ExpectedConditions.elementToBeClickable(CLOSE_BUTTON));
        ((JavascriptExecutor) driver()).executeScript("arguments[0].click();", closeButton);
        getWait().until(ExpectedConditions.presenceOfElementLocated(CLOSED_STATE));
    }
}

