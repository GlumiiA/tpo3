package ru.aigul.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class CreateRepoPage extends BasePage {

    private static final By NAME_INPUT = By.xpath(
            "//input[@id='repository-name-input' or @id='repository_name' or @name='repository[name]']");
    private static final By NAME_AVAILABLE = By.xpath(
            "//*[contains(@id,'RepoNameInput-is-available') or contains(text(),'is available')]"
            + " | //*[contains(@class,'is-autocheck-successful')]"
            + " | //dd[contains(@class,'success')] | //auto-check[contains(@class,'successful')]");
    private static final By README_CHECKBOX = By.xpath(
            "//input[@id='repository_auto_init' or @name='repository[auto_init]']");
    private static final By README_TOGGLE = By.xpath(
            "//button[@aria-labelledby='add-readme']"
            + " | //button[@aria-pressed and ancestor::*[contains(.,'README')]]"
            + " | //button[@role='switch' and ancestor::*[contains(.,'README')]]");

    public void setName(String name) {
        WebElement nameInput = getWait().until(ExpectedConditions.presenceOfElementLocated(NAME_INPUT));
        nameInput.clear();
        nameInput.sendKeys(name);
        getWait().until(ExpectedConditions.presenceOfElementLocated(NAME_AVAILABLE));
    }

    public void setPrivate() {
        try {
            WebElement visibilityButton = getWait().until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//button[@id='visibility-anchor-button']"
                            + " | //button[contains(@class,'prc-Button') and .//span[text()='Public']]")));
            visibilityButton.click();
            WebElement privateOption = getWait().until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//*[@role='menuitemradio' and .//text()[contains(.,'Private')]]"
                            + " | //label[contains(text(),'Private')]"
                            + " | //button[contains(text(),'Private')]"
                            + " | //*[@role='option' and contains(.,'Private')]")));
            privateOption.click();
        } catch (Exception e) {
            try {
                WebElement privateRadio = getWait().until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//input[@id='repository_visibility_private']")));
                ((JavascriptExecutor) driver()).executeScript("arguments[0].click();", privateRadio);
            } catch (Exception e2) {
                WebElement privateLabel = getWait().until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//label[.//input[@value='private']] | //label[contains(text(),'Private')]")));
                privateLabel.click();
            }
        }
    }

    public void enableReadme() {
        try {
            WebElement readmeCb = getWait().until(ExpectedConditions.presenceOfElementLocated(README_CHECKBOX));
            if (!readmeCb.isSelected()) {
                ((JavascriptExecutor) driver()).executeScript("arguments[0].click();", readmeCb);
                getWait().until(d -> d.findElement(README_CHECKBOX).isSelected());
            }
        } catch (TimeoutException te) {
            try {
                WebElement toggle = getWait().until(ExpectedConditions.presenceOfElementLocated(README_TOGGLE));
                if (!"true".equals(toggle.getAttribute("aria-pressed"))) {
                    toggle.click();
                    getWait().until(d -> "true".equals(
                            d.findElement(README_TOGGLE).getAttribute("aria-pressed")));
                }
            } catch (Exception ignored) {}
        }
    }

    public void clickCreate(String username, String repoName) {
        WebElement createButton = getWait().until(d -> {
            List<WebElement> btns = d.findElements(By.xpath(
                    "//button[@type='submit' and @data-variant='primary' and not(@disabled) and not(@aria-disabled='true')]"
                    + " | //button[.//span[text()='Create repository'] and not(@disabled)]"
                    + " | //button[contains(text(),'Create repository') and not(@disabled)]"));
            return btns.isEmpty() ? null : btns.get(0);
        });
        ((JavascriptExecutor) driver()).executeScript("arguments[0].scrollIntoView(true);", createButton);
        ((JavascriptExecutor) driver()).executeScript("arguments[0].click();", createButton);
        getWait().until(d -> {
            String url = d.getCurrentUrl();
            return url.contains("/" + username + "/" + repoName) && !url.contains("/new");
        });
    }
}

