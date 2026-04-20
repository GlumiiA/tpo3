package ru.aigul.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class NewIssuePage extends BasePage {

    private static final By TITLE_INPUT = By.xpath(
            "//input[@placeholder='Title' or @aria-label='Add a title'"
            + " or @id='issue_title' or @name='issue[title]']");
    private static final By BODY_INPUT = By.xpath(
            "//textarea[@id='issue_body' or @name='issue[body]']"
            + " | //textarea[@placeholder='Leave a comment']"
            + " | //div[contains(@class,'CommentBox')]//textarea"
            + " | //div[@role='textbox']"
            + " | //textarea[contains(@aria-label,'Markdown')]");
    private static final By SUBMIT_BUTTON = By.xpath(
            "//button[@data-testid='create-issue-button']"
            + " | //button[.//span[text()='Create']]"
            + " | //button[contains(text(),'Submit new issue')]");

    public void setTitle(String title) {
        WebElement input = getWait().until(ExpectedConditions.presenceOfElementLocated(TITLE_INPUT));
        input.sendKeys(title);
    }

    public void setBody(String body) {
        WebElement input = getWait().until(ExpectedConditions.presenceOfElementLocated(BODY_INPUT));
        input.sendKeys(body);
    }

    public IssueDetailPage clickSubmit() {
        WebElement button = getWait().until(ExpectedConditions.elementToBeClickable(SUBMIT_BUTTON));
        ((JavascriptExecutor) driver()).executeScript("arguments[0].click();", button);
        getWait().until(ExpectedConditions.urlContains("/issues/"));
        return new IssueDetailPage();
    }
}

