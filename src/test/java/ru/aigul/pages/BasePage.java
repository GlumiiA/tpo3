package ru.aigul.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import ru.aigul.BaseTest;

public abstract class BasePage {
    protected WebDriver driver() {
        return BaseTest.getDriver();
    }

    protected WebDriverWait getWait() {
        return BaseTest.getWait();
    }
}
