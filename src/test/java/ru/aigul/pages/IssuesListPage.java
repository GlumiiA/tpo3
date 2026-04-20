package ru.aigul.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class IssuesListPage extends BasePage {

    // data-hovercard-type is the most stable GitHub attribute for issue links
    private static final By ISSUE_LINKS = By.xpath(
            "//a[@data-hovercard-type='issue']"
            + " | //a[contains(@href,'/issues/') and not(contains(@href,'/issues/new'))]");
    private static final By EMPTY_STATE = By.xpath(
            "//*[contains(@class,'blankslate')] | //*[contains(text(),'Welcome to issues')]"
            + " | //*[contains(text(),'There aren')]");

    // Closed-tab link: href contains %3Aclosed or :closed
    private static final By CLOSED_TAB = By.xpath(
            "//a[contains(@href,'%3Aclosed') or contains(@href,':closed')]");

    // SVG icons for each issue row
    private static final By OPEN_ISSUE_ICONS = By.xpath(
            "//svg[contains(@class,'octicon-issue-opened')]");
    private static final By CLOSED_ISSUE_ICONS = By.xpath(
            "//svg[contains(@class,'octicon-issue-closed')]");

    public List<WebElement> getIssueLinks() {
        return getWait().until(ExpectedConditions.presenceOfAllElementsLocatedBy(ISSUE_LINKS));
    }

    public WebElement getEmptyState() {
        return getWait().until(ExpectedConditions.presenceOfElementLocated(EMPTY_STATE));
    }

    public IssueDetailPage clickFirstIssue() {
        getIssueLinks().get(0).click();
        return new IssueDetailPage();
    }

    // ── Open / Closed tab navigation ─────────────────────────────────────────

    public void clickClosedTab() {
        String before = driver().getCurrentUrl();
        getWait().until(ExpectedConditions.elementToBeClickable(CLOSED_TAB)).click();
        getWait().until(d -> !d.getCurrentUrl().equals(before));
    }

    // ── Issue-state icon accessors ────────────────────────────────────────────

    public List<WebElement> getOpenIssueIcons() {
        return getWait().until(ExpectedConditions.presenceOfAllElementsLocatedBy(OPEN_ISSUE_ICONS));
    }

    public List<WebElement> getClosedIssueIcons() {
        return getWait().until(ExpectedConditions.presenceOfAllElementsLocatedBy(CLOSED_ISSUE_ICONS));
    }
}
