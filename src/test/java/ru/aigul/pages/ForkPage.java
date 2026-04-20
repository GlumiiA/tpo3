package ru.aigul.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class ForkPage extends BasePage {

    private static final By CREATE_FORK_BUTTON = By.xpath(
            "//button[@type='submit' and @data-variant='primary']");
    private static final By NO_DESTINATIONS_MSG = By.xpath(
            "//*[contains(normalize-space(.),'No available destinations')]");

    public boolean isAlreadyForked() {
        return !driver().findElements(NO_DESTINATIONS_MSG).isEmpty();
    }

    public void clickCreateFork() {
        WebElement btn = getWait().until(ExpectedConditions.presenceOfElementLocated(CREATE_FORK_BUTTON));
        ((JavascriptExecutor) driver()).executeScript("arguments[0].scrollIntoView({block:'center'});", btn);
        new Actions(driver()).moveToElement(btn).click().perform();
    }
}