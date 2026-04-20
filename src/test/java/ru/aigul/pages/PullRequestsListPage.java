package ru.aigul.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class PullRequestsListPage extends BasePage {

    private static final By PR_LINKS = By.xpath(
            "//a[@data-hovercard-type='pull_request']"
            + " | //a[contains(@href,'/pull/') and not(contains(@href,'new'))]");

    public List<WebElement> getPRLinks() {
        return getWait().until(ExpectedConditions.presenceOfAllElementsLocatedBy(PR_LINKS));
    }

    public PullRequestPage clickFirstPR() {
        getPRLinks().get(0).click();
        return new PullRequestPage();
    }
}

