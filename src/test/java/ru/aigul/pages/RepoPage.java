package ru.aigul.pages;

import org.openqa.selenium.By;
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
}

