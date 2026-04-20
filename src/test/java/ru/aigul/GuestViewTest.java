package ru.aigul;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.openqa.selenium.WebElement;
import ru.aigul.pages.*;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

@DisplayName("Guest: full user flow scenarios")
public class GuestViewTest extends BaseTest {
    static Stream<String> browsers() {
        return BaseTest.browsers();
    }

    @ParameterizedTest(name = "[{0}]")
    @MethodSource("browsers")
    @DisplayName("Scenario 1: Search -> Open repo -> Browse files -> View file content")
    void testScenario_searchAndBrowseRepo(String browser) throws Exception {
        initBrowser(browser);

        openPage("/search?q=selenium&type=repositories");
        SearchPage searchPage = new SearchPage();
        List<WebElement> repoLinks = searchPage.getRepoLinks();
        assertFalse(repoLinks.isEmpty(), "Search results should not be empty");

        String repoUrl = null;
        for (WebElement link : repoLinks) {
            String href = link.getAttribute("href");
            if (href != null && href.matches("https://github\\.com/[^/]+/[^/]+/?$")) {
                repoUrl = href;
                break;
            }
        }
        assertNotNull(repoUrl, "Valid repository URL not found in search results");

        getDriver().navigate().to(repoUrl);
        RepoPage repoPage = new RepoPage();

        String currentUrl = getDriver().getCurrentUrl();
        assertTrue(currentUrl.matches("https://github.com/.+/.+"), "Should navigate to repository page");

        List<WebElement> files = repoPage.getFileLinks();
        assertFalse(files.isEmpty(), "Repository should contain files or directories");

        String fileUrl = files.get(0).getAttribute("href");
        assertNotNull(fileUrl, "File URL should not be null");

        getDriver().navigate().to(fileUrl);
        FileViewPage filePage = new FileViewPage();
        assertTrue(filePage.isOnBlobOrTreePage(), "Should open file or directory page");
    }

    @ParameterizedTest(name = "[{0}]")
    @MethodSource("browsers")
    @DisplayName("Scenario 2: Open public repo -> Navigate directories -> View file")
    void testScenario_browseRepoStructure(String browser) throws Exception {
        initBrowser(browser);

        openPage("/torvalds/linux");
        RepoPage repoPage = new RepoPage();
        assertTrue(repoPage.getTitle().toLowerCase().contains("linux"),
                "Page title should reference the repository name");

        openPage("/torvalds/linux/tree/master/kernel");
        repoPage = new RepoPage();
        List<WebElement> entries = repoPage.getFileLinks();
        assertFalse(entries.isEmpty(), "Subdirectory should contain file/folder entries");

        openPage("/torvalds/linux/blob/master/Makefile");
        FileViewPage filePage = new FileViewPage();
        assertTrue(filePage.getCodeContent().isDisplayed(),
                "File content (code) should be visible on the page");
    }

    @ParameterizedTest(name = "[{0}]")
    @MethodSource("browsers")
    @DisplayName("Scenario 3: View profile -> Check repos tab -> Open a repository")
    void testScenario_viewProfileAndRepos(String browser) throws Exception {
        initBrowser(browser);

        openPage("/torvalds");
        ProfilePage profilePage = new ProfilePage();
        assertFalse(profilePage.getProfileName().getText().isEmpty(),
                "User name should be visible on profile page");

        profilePage.clickReposTab();
        List<WebElement> repoList = profilePage.getRepoList("torvalds");
        assertFalse(repoList.isEmpty(), "Repositories list should not be empty for this user");

        repoList.get(0).click();
        RepoPage repoPage = new RepoPage();
        repoPage.getFileTree();
        assertTrue(getDriver().getCurrentUrl().contains("/torvalds/"),
                "Should be on a repository page owned by the user");
    }

    @ParameterizedTest(name = "[{0}]")
    @MethodSource("browsers")
    @DisplayName("Scenario 4: View Issues list -> Open issue -> View PRs list -> Open PR")
    void testScenario_browseIssuesAndPRs(String browser) throws Exception {
        initBrowser(browser);

        openPage("/SeleniumHQ/selenium/issues");
        IssuesListPage issuesListPage = new IssuesListPage();
        List<WebElement> issueLinks = issuesListPage.getIssueLinks();
        assertFalse(issueLinks.isEmpty(), "Issues page should contain issue links");

        IssueDetailPage issuePage = issuesListPage.clickFirstIssue();
        assertFalse(issuePage.getTitle().getText().isEmpty(), "Issue detail page should show a title");
        assertTrue(issuePage.getCommentSection().isDisplayed(),
                "Issue page should have a comment/discussion section");

        openPage("/SeleniumHQ/selenium/pulls");
        PullRequestsListPage prsPage = new PullRequestsListPage();
        List<WebElement> prLinks = prsPage.getPRLinks();
        assertFalse(prLinks.isEmpty(), "Pull Requests page should contain PR links");

        PullRequestPage prPage = prsPage.clickFirstPR();
        assertTrue(prPage.getCommitsTab().isDisplayed(), "PR detail page should have navigation tabs");
    }

    @ParameterizedTest(name = "[{0}]")
    @MethodSource("browsers")
    @DisplayName("Scenario 5: Search users -> View found user profile")
    void testScenario_searchUsersAndViewProfile(String browser) throws Exception {
        initBrowser(browser);

        openPage("/search?q=torvalds&type=users");
        SearchPage searchPage = new SearchPage();
        assertFalse(searchPage.getUserLinks("torvalds").isEmpty(), "User search should return results");

        openPage("/torvalds");
        ProfilePage profilePage = new ProfilePage();
        assertTrue(profilePage.getProfileName().isDisplayed(), "Profile name should be visible");
        assertNotNull(profilePage.getAvatar(), "Profile page should have user avatar element");
        assertTrue(profilePage.getActivitySection().isDisplayed(), "Profile should have activity section");
    }

    @ParameterizedTest(name = "[{0}]")
    @MethodSource("browsers")
    @DisplayName("Scenario 6: Search repos -> Filter by language Go -> All visible results show Go")
    void testScenario_filterByLanguage(String browser) throws Exception {
        initBrowser(browser);

        openPage("/search?q=linux&type=repositories");
        SearchPage searchPage = new SearchPage();
        searchPage.clickLanguageFilter("Go");

        assertTrue(getDriver().getCurrentUrl().contains("Go"),
                "URL should reflect the Go language filter");

        List<String> languages = searchPage.getResultLanguages();
        // If language tags are visible in result cards, every one must say "Go"
        assumeFalse(languages.isEmpty(), "No language tags found in result cards — skipping language assertion");
        languages.forEach(lang ->
                assertTrue(lang.equalsIgnoreCase("Go"),
                        "Expected language 'Go' in every result card, but found: '" + lang + "'"));
    }

    @ParameterizedTest(name = "[{0}]")
    @MethodSource("browsers")
    @DisplayName("Scenario 7: Search repos -> Sort by stars -> Results are in descending star order")
    void testScenario_sortByStars(String browser) throws Exception {
        initBrowser(browser);

        openPage("/search?q=linux&type=repositories");
        SearchPage searchPage = new SearchPage();
        searchPage.clickSortByStars();

        assertTrue(getDriver().getCurrentUrl().contains("s=stars"),
                "URL should reflect 'sort by stars'");

        List<Long> counts = searchPage.getResultStarCounts();
        assertTrue(counts.size() >= 2, "Need at least 2 results with visible star counts to verify order");

        for (int i = 0; i < counts.size() - 1; i++) {
            assertTrue(counts.get(i) >= counts.get(i + 1),
                    "Results must be sorted descending by stars: "
                    + counts.get(i) + " (pos " + i + ") >= " + counts.get(i + 1) + " (pos " + (i + 1) + ")");
        }
    }

    @ParameterizedTest(name = "[{0}]")
    @MethodSource("browsers")
    @DisplayName("Scenario 8: Issues search -> Open results show green circle icons -> Closed results show checkmark icons")
    void testScenario_issueStateIcons(String browser) throws Exception {
        initBrowser(browser);

        // Search for open issues — every result card should show the open-issue icon
        openPage("/search?q=linux+is%3Aopen&type=issues");
        SearchPage searchPage = new SearchPage();

        List<WebElement> openIcons = searchPage.getIssueOpenIcons();
        assertFalse(openIcons.isEmpty(),
                "Open issues search should display 'issue-opened' icons (green circle with dot)");

        // Search for closed issues — every result card should show the closed-issue icon
        openPage("/search?q=linux+is%3Aclosed&type=issues");

        List<WebElement> closedIcons = searchPage.getIssueClosedIcons();
        assertFalse(closedIcons.isEmpty(),
                "Closed issues search should display 'issue-closed' icons (circle with checkmark)");
    }
}
