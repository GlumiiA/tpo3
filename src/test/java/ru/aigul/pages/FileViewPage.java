package ru.aigul.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class FileViewPage extends BasePage {

    private static final By CODE_CONTENT = By.xpath(
            "//div[contains(@class,'react-code')] | //div[contains(@class,'blob-wrapper')]"
            + " | //table[contains(@class,'highlight')] | //div[contains(@class,'react-blob')]"
            + " | //div[contains(@class,'code-navigation')]");

    public WebElement getCodeContent() {
        return getWait().until(ExpectedConditions.presenceOfElementLocated(CODE_CONTENT));
    }

    public boolean isOnBlobOrTreePage() {
        getWait().until(ExpectedConditions.or(
                ExpectedConditions.urlContains("/blob/"),
                ExpectedConditions.urlContains("/tree/")));
        String url = driver().getCurrentUrl();
        return url.contains("/blob/") || url.contains("/tree/");
    }
}

