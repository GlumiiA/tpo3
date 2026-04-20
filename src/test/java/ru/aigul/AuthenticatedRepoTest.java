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

//    @ParameterizedTest(name = "[{0}]")
//    @MethodSource("browsers")
//    @DisplayName("Scenario 3: Create repo → Create branch via file edit → Open PR → Review PR tabs")
//    // не могу создать пр
//    void testScenario_branchAndPullRequest(String browser) throws Exception {
//        initBrowser(browser);
//
//        createPrivateRepoWithReadme();
//
//        // Wait for GitHub to finish initializing the main branch with the README
//        // before navigating to the edit URL (otherwise GitHub returns 404)
//        openPage("/" + username + "/" + repoName);
//        new RepoPage().getReadmeContent();
//
//        openPage("/" + username + "/" + repoName + "/edit/main/README.md");
//        FileEditorPage editor = new FileEditorPage();
//        WebElement editArea = editor.getEditor();
//        editArea.click();
//        editArea.sendKeys(Keys.END);
//        editArea.sendKeys(Keys.ENTER, "Updated from automated test");
//
//        CommitDialogPage dialog = editor.clickCommitButton();
//        dialog.waitForLoad();
//        dialog.selectNewBranch();
//        dialog.clickPropose();
//
//        String currentUrl = getDriver().getCurrentUrl();
//        System.out.println("After commit, redirected to: " + currentUrl);
//
//        if (currentUrl.contains("/compare/")) {
//            System.out.println("On compare page - verifying compare page elements");
//            ComparePage comparePage = new ComparePage();
//            System.out.println("Merge status visible: " + comparePage.getMergeStatus().getText());
//            System.out.println("Commit info visible: " + comparePage.getCommitInfo().getText());
//            System.out.println("Test completed successfully (PR creation skipped due to GitHub antibot protection)");
//            return;
//        }
//
//        System.out.println("On PR page - continuing with verification");
//        PullRequestPage prPage = new PullRequestPage();
//        prPage.waitForLoad();
//
//        assertNotNull(prPage.getTitle(), "PR page should display a title");
//        assertTrue(prPage.getOpenState().isDisplayed(), "PR should be in Open state");
//        assertTrue(prPage.getCommitsTab().isDisplayed(), "PR should have a Commits tab");
//
//        WebElement filesTab = prPage.getFilesTab();
//        assertTrue(filesTab.isDisplayed(), "PR should have a Files changed tab");
//        prPage.clickFilesTab();
//        assertTrue(prPage.getDiff().isDisplayed(), "Files changed tab should show a diff");
//
//        openPage("/" + username + "/" + repoName + "/pull/1");
//        prPage = new PullRequestPage();
//        prPage.closePR();
//    }

    private void createPrivateRepoWithReadme() {
        openPage("/new");
        CreateRepoPage createRepoPage = new CreateRepoPage();
        createRepoPage.setName(repoName);
        createRepoPage.setPrivate();
        createRepoPage.enableReadme();
        createRepoPage.clickCreate(username, repoName);
    }
}
