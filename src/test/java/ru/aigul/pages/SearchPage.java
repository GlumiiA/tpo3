package ru.aigul.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class SearchPage extends BasePage {

    private static final By REPO_LINKS = By.xpath(
            "//h3//a[contains(@href, '/') and not(contains(@href, '/search'))"
            + " and not(contains(@href, '/features'))]");

    // Each result card renders the language as <span aria-label="Go language">Go</span>.
    // The space before "language" in the predicate prevents false matches.
    private static final By RESULT_LANGUAGE = By.xpath(
            "//span[contains(@aria-label,' language')]"
            + " | //span[@itemprop='programmingLanguage']");

    // Star-count anchor: link to /stargazers is the most stable selector
    private static final By RESULT_STAR_ANCHORS = By.xpath(
            "//li//a[contains(@href,'/stargazers')]"
            + " | //article//a[contains(@href,'/stargazers')]"
            + " | //li//a[.//svg[contains(@class,'octicon-star')]]"
            + " | //article//a[.//svg[contains(@class,'octicon-star')]]");

    // Issue-state icons on the issues search results page
    private static final By ISSUE_RESULT_LINKS = By.xpath(
            "//a[contains(@href,'/issues/') and not(contains(@href,'/issues/new'))"
            + " and not(contains(@href,'/issues/labels'))"
            + " and not(contains(@href,'/issues/milestones'))]");
    private static final By ISSUE_OPEN_ICONS = By.cssSelector(
            "svg[class*='octicon-issue-opened']");
    private static final By ISSUE_CLOSED_ICONS = By.cssSelector(
            "svg[class*='octicon-issue-closed'], svg[class*='octicon-skip']");

    public List<WebElement> getRepoLinks() {
        return getWait().until(ExpectedConditions.presenceOfAllElementsLocatedBy(REPO_LINKS));
    }

    public List<WebElement> getUserLinks(String username) {
        return getWait().until(ExpectedConditions.presenceOfAllElementsLocatedBy(
                By.xpath("//a[contains(@href,'/" + username + "')]")));
    }

    // ── Language filter ──────────────────────────────────────────────────────

    public void clickLanguageFilter(String language) {
        By locator = By.xpath(
                "//a[contains(@href,'language%3A" + language + "')]"
                + " | //a[.//div[contains(@class,'prc-Truncate') and @title='" + language + "']]");
        WebElement link = getWait().until(ExpectedConditions.presenceOfElementLocated(locator));
        ((org.openqa.selenium.JavascriptExecutor) driver()).executeScript("arguments[0].click();", link);
        getWait().until(ExpectedConditions.urlContains(language));
    }

    /**
     * Returns the language name for each visible result card.
     * Reads the {@code title} attribute (full name before any truncation),
     * falling back to text content. Returns an empty list if no language
     * elements are present on the page (e.g. GitHub's DOM changed).
     */
    public List<String> getResultLanguages() {
        try {
            return getWait().until(ExpectedConditions.presenceOfAllElementsLocatedBy(RESULT_LANGUAGE))
                    .stream()
                    .map(e -> {
                        String title = e.getAttribute("title");
                        return (title != null && !title.isEmpty()) ? title : e.getText().trim();
                    })
                    .filter(t -> !t.isEmpty())
                    .collect(Collectors.toList());
        } catch (TimeoutException e) {
            return Collections.emptyList();
        }
    }

    // ── Sort by stars ─────────────────────────────────────────────────────────

    public void clickSortByStars() {
        // Append sort params to the current search URL — more reliable than the dropdown UI
        String base = driver().getCurrentUrl()
                .replaceAll("&s=[^&]*", "")
                .replaceAll("&o=[^&]*", "");
        driver().navigate().to(base + "&s=stars&o=desc");
        getWait().until(ExpectedConditions.urlContains("s=stars"));
    }

    public List<WebElement> getIssueOpenIcons() {
        getWait().until(ExpectedConditions.presenceOfElementLocated(ISSUE_RESULT_LINKS));
        return getWait().until(ExpectedConditions.presenceOfAllElementsLocatedBy(ISSUE_OPEN_ICONS));
    }

    public List<WebElement> getIssueClosedIcons() {
        getWait().until(ExpectedConditions.presenceOfElementLocated(ISSUE_RESULT_LINKS));
        return getWait().until(ExpectedConditions.presenceOfAllElementsLocatedBy(ISSUE_CLOSED_ICONS));
    }

    public List<Long> getResultStarCounts() {
        List<WebElement> anchors = getWait()
                .until(ExpectedConditions.presenceOfAllElementsLocatedBy(RESULT_STAR_ANCHORS));
        return anchors.stream()
                .map(e -> parseStarCount(e.getText().trim()))
                .filter(count -> count > 0)
                .collect(Collectors.toList());
    }

    private static long parseStarCount(String text) {
        if (text == null || text.isBlank()) return 0;
        String s = text.replaceAll("[^0-9.,kKmM]", "").trim();
        if (s.isEmpty()) return 0;
        try {
            char last = s.charAt(s.length() - 1);
            if (last == 'k' || last == 'K') {
                return (long)(Double.parseDouble(s.substring(0, s.length() - 1).replace(",", "")) * 1_000);
            }
            if (last == 'm' || last == 'M') {
                return (long)(Double.parseDouble(s.substring(0, s.length() - 1).replace(",", "")) * 1_000_000);
            }
            return Long.parseLong(s.replace(",", ""));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
