package ru.aigul;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import ru.aigul.pages.*;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Authenticated: repository flow scenarios")
@TestInstance(TestInstance.Lifecycle.PER_METHOD)
public class AuthenticatedRepoTest extends AuthenticatedBaseTest {

    private String repoName;
    private String username;

    static Stream<String> browsers() {
        return BaseTest.browsers();
    }

    @Override
    protected void initBrowser(String browser) throws Exception {
        super.initBrowser(browser);
        WebElement meta = getDriver().findElement(By.xpath("//meta[@name='user-login']"));
        username = meta.getAttribute("content");
        assertFalse(username.isEmpty(), "Should be logged in — username detected from meta tag");
        repoName = "test-repo-" + System.currentTimeMillis() + "-" + Thread.currentThread().getId();
    }

    @ParameterizedTest(name = "[{0}]")
    @MethodSource("browsers")
    @DisplayName("Scenario 1: Create repo → Add file → Edit file → View commit history")
    void testScenario_repoAndCodeManagement(String browser) throws Exception {
        initBrowser(browser);

        createPrivateRepoWithReadme();

        openPage("/" + username + "/" + repoName);
        RepoPage repoPage = new RepoPage();
        assertNotNull(repoPage.getFileTree(), "Repo page should show file area");
        assertNotNull(repoPage.getReadmeContent(), "README should be rendered on the repo page");

        openPage("/" + username + "/" + repoName + "/new/main");
        FileEditorPage editor = new FileEditorPage();
        editor.setFileName("hello.txt");
        editor.typeContent("Hello from automated test!");
        CommitDialogPage dialog = editor.clickCommitButton();
        dialog.setMessage("Add hello.txt");
        dialog.clickConfirm();

        openPage("/" + username + "/" + repoName + "/edit/main/hello.txt");
        editor = new FileEditorPage();
        WebElement editArea = editor.getEditor();
        editArea.click();
        editArea.sendKeys(Keys.CONTROL + "a");
        editArea.sendKeys("Updated content from test");
        dialog = editor.clickCommitButton();
        dialog.setMessage("Update hello.txt");
        dialog.clickConfirm();

        openPage("/" + username + "/" + repoName + "/commits/main");
        CommitsHistoryPage commitsPage = new CommitsHistoryPage();
        List<WebElement> commits = commitsPage.getCommits();
        assertTrue(commits.size() >= 2,
                "Should have at least 2 commits (initial + file add), found: " + commits.size());
    }

    @ParameterizedTest(name = "[{0}]")
    @MethodSource("browsers")
    @DisplayName("Scenario 2: Create repo → Create issue → Comment → Close issue")
    void testScenario_issueManagement(String browser) throws Exception {
        initBrowser(browser);

        createPrivateRepoWithReadme();

        openPage("/" + username + "/" + repoName + "/issues");
        IssuesListPage issuesListPage = new IssuesListPage();
        assertNotNull(issuesListPage.getEmptyState(), "Issues page should show empty state");

        openPage("/" + username + "/" + repoName + "/issues/new");
        NewIssuePage newIssuePage = new NewIssuePage();
        newIssuePage.setTitle("Test issue from automation");
        newIssuePage.setBody("This is an automated test issue. It will be deleted after the test.");
        IssueDetailPage issuePage = newIssuePage.clickSubmit();

        assertTrue(issuePage.getTitle().getText().contains("Test issue from automation"),
                "Issue title should be displayed");
        assertTrue(issuePage.getOpenStateBadge().isDisplayed(), "Issue should be in Open state");

        issuePage.submitComment("Automated comment — verifying comment functionality.");
        issuePage.closeIssue();

        openPage("/" + username + "/" + repoName + "/issues?q=is%3Aissue+is%3Aclosed");
        getWait().until(ExpectedConditions.or(
                ExpectedConditions.urlContains("is%3Aclosed"),
                ExpectedConditions.urlContains("is:closed")));

        WebElement closedIssue = getWait().until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//a[contains(@href,'/" + username + "/" + repoName + "/issues/')"
                        + " and contains(normalize-space(.),'Test issue from automation')]"
                        + " | //*[contains(normalize-space(.),'Test issue from automation')"
                        + " and (self::a or ancestor::a)]")));
        assertNotNull(closedIssue, "Closed issue should appear in closed issues list");
    }

    @ParameterizedTest(name = "[{0}]")
    @MethodSource("browsers")
    @DisplayName("Scenario 3: Star a public repo → verify it appears in profile stars tab")
    void testScenario_starRepository(String browser) throws Exception {
        initBrowser(browser);

        String targetRepo = "octocat/Hello-World";

        openPage("/" + targetRepo);
        RepoPage repoPage = new RepoPage();

        if (repoPage.isStarred()) {
            repoPage.clickUnstar();
        }

        repoPage.clickStar();

        openPage("/" + username + "?tab=stars");
        ProfilePage profilePage = new ProfilePage();
        List<WebElement> starredLinks = profilePage.getStarredRepoLinks();
        boolean found = starredLinks.stream()
                .anyMatch(el -> {
                    String href = el.getAttribute("href");
                    return href != null && href.contains(targetRepo);
                });
        assertTrue(found, "Starred repo '" + targetRepo + "' should appear in profile stars tab");

        // Cleanup
        openPage("/" + targetRepo);
        new RepoPage().clickUnstar();
    }

    @ParameterizedTest(name = "[{0}]")
    @MethodSource("browsers")
    @DisplayName("Scenario 4: Fork a public repo → verify fork is created")
    void testScenario_forkRepository(String browser) throws Exception {
        initBrowser(browser);

        String sourceRepo = "octocat/Hello-World";
        String forkName = "Hello-World";

        openPage("/" + sourceRepo + "/fork");
        ForkPage forkPage = new ForkPage();

        if (forkPage.isAlreadyForked()) {
            // Fork already exists — navigate to it directly
            openPage("/" + username + "/" + forkName);
        } else {
            forkPage.clickCreateFork();
            // Fork creation can take time on GitHub's side
            new org.openqa.selenium.support.ui.WebDriverWait(getDriver(), java.time.Duration.ofSeconds(60))
                    .until(ExpectedConditions.urlContains("/" + username + "/" + forkName));
        }

        String currentUrl = getDriver().getCurrentUrl();
        assertTrue(currentUrl.contains(username + "/" + forkName),
                "Should be on the forked repo page");

        RepoPage forkedRepoPage = new RepoPage();
        assertTrue(forkedRepoPage.isFork(sourceRepo),
                "Forked repo page should contain reference to source repo");
    }


    private void createPrivateRepoWithReadme() {
        openPage("/new");
        CreateRepoPage createRepoPage = new CreateRepoPage();
        createRepoPage.setName(repoName);
        createRepoPage.setPrivate();
        createRepoPage.enableReadme();
        createRepoPage.clickCreate(username, repoName);
    }
}
