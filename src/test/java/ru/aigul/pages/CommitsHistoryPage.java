package ru.aigul.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class CommitsHistoryPage extends BasePage {

    private static final By COMMITS = By.xpath(
            "//li[contains(@class,'commit')]"
            + " | //div[contains(@class,'TimelineItem')]"
            + " | //a[contains(@href,'/commit/')]");

    public List<WebElement> getCommits() {
        return getWait().until(ExpectedConditions.presenceOfAllElementsLocatedBy(COMMITS));
    }
}

