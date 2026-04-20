package ru.aigul.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class ProfilePage extends BasePage {

    private static final By PROFILE_NAME = By.xpath(
            "//span[@itemprop='name'] | //span[contains(@class,'vcard-fullname')]"
            + " | //h1[contains(@class,'vcard')]//span");
    private static final By AVATAR = By.xpath("//img[contains(@class,'avatar')]");
    private static final By REPOS_TAB = By.xpath(
            "//a[contains(@href,'tab=repositories')] | //a[@data-tab='repositories']"
            + " | //nav//a[contains(text(),'Repositories')]");
    private static final By ACTIVITY_SECTION = By.xpath(
            "//div[contains(@class,'contribution')] | //h2[contains(text(),'Contribution')]"
            + " | //*[contains(@class,'js-yearly-contributions')]");
    private static final By STARRED_REPO_LINKS = By.xpath(
            "//div[@id='user-starred-repos']//h3//a"
            + " | //article//h3//a"
            + " | //div[contains(@class,'col-12')]//h3//a");

    public WebElement getProfileName() {
        return getWait().until(ExpectedConditions.presenceOfElementLocated(PROFILE_NAME));
    }

    public WebElement getAvatar() {
        return getWait().until(ExpectedConditions.presenceOfElementLocated(AVATAR));
    }

    public WebElement getActivitySection() {
        return getWait().until(ExpectedConditions.visibilityOfElementLocated(ACTIVITY_SECTION));
    }

    public void clickReposTab() {
        getWait().until(ExpectedConditions.elementToBeClickable(REPOS_TAB)).click();
        getWait().until(ExpectedConditions.urlContains("tab=repositories"));
    }

    public List<WebElement> getStarredRepoLinks() {
        return getWait().until(ExpectedConditions.presenceOfAllElementsLocatedBy(STARRED_REPO_LINKS));
    }

    public List<WebElement> getRepoList(String username) {
        return getWait().until(ExpectedConditions.presenceOfAllElementsLocatedBy(
                By.xpath("//div[contains(@id,'user-repositories-list')]//a[contains(@href,'/" + username + "/')]"
                        + " | //li[contains(@class,'repo')]//a"
                        + " | //a[@itemprop='name codeRepository']")));
    }
}

