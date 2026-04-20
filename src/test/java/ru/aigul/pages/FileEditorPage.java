package ru.aigul.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class FileEditorPage extends BasePage {

    private static final By FILENAME_INPUT = By.xpath(
            "//input[@name='filename' or @placeholder='Name your file\u2026'"
            + " or @placeholder='Name your file...']");
    private static final By EDITOR = By.xpath(
            "//div[contains(@class,'cm-content') and @contenteditable='true']"
            + " | //div[contains(@class,'CodeMirror')]//textarea"
            + " | //textarea[@name='value']"
            + " | //div[@role='textbox' and @contenteditable='true']");
    private static final By COMMIT_BUTTON = By.xpath(
            "//button[@data-hotkey='Mod+s'] | //button[.//span[text()='Commit changes...']]");

    public void setFileName(String name) {
        WebElement input = getWait().until(ExpectedConditions.presenceOfElementLocated(FILENAME_INPUT));
        input.sendKeys(name);
    }

    public WebElement getEditor() {
        WebDriverWait longWait = new WebDriverWait(driver(), Duration.ofSeconds(30));
        return longWait.until(ExpectedConditions.presenceOfElementLocated(EDITOR));
    }

    public void typeContent(String content) {
        WebElement editor = getEditor();
        editor.click();
        editor.sendKeys(content);
    }

    public CommitDialogPage clickCommitButton() {
        WebElement button = getWait().until(ExpectedConditions.elementToBeClickable(COMMIT_BUTTON));
        ((JavascriptExecutor) driver()).executeScript("arguments[0].click();", button);
        return new CommitDialogPage();
    }
}

