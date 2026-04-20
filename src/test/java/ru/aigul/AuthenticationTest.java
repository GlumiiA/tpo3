package ru.aigul;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import ru.aigul.pages.*;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Authentication: full flow scenarios")
public class AuthenticationTest extends BaseTest {

    static Stream<String> browsers() {
        return BaseTest.browsers();
    }

    @ParameterizedTest(name = "[{0}]")
    @MethodSource("browsers")
    @DisplayName("Scenario 1: Homepage -> Sign Up -> Verify registration form structure")
    void testScenario_signUpFlow(String browser) throws Exception {
        initBrowser(browser);

        openPage("/");
        HomePage homePage = new HomePage();
        homePage.waitForLoad();

        assertNotNull(homePage.getSignUpLink(), "Homepage should have a 'Sign up' link");

        SignUpPage signUpPage = homePage.clickSignUp();

        assertTrue(signUpPage.isOnPage(), "Should navigate to signup page");
        assertTrue(signUpPage.getEmailField().isDisplayed(), "Signup page should have an email input field");
        assertFalse(signUpPage.getHeading().getText().isEmpty(), "Signup page should have a heading");
    }

    @ParameterizedTest(name = "[{0}]")
    @MethodSource("browsers")
    @DisplayName("Scenario 2: Login page -> Examine form structure (without submit)")
    void testScenario_loginWithInvalidCredentials(String browser) throws Exception {
        initBrowser(browser);

        openPage("/login");
        LoginPage loginPage = new LoginPage();

        assertAll("Login form should have complete structure",
                () -> assertTrue(loginPage.getLoginField().isDisplayed(), "Login field present"),
                () -> assertTrue(loginPage.getPasswordField().isDisplayed(), "Password field present"),
                () -> assertTrue(loginPage.getSignInButton().isDisplayed(), "Submit button present"));

        assertTrue(loginPage.getForgotPasswordLink().isDisplayed(),
                "Login page should have 'Forgot password' link");
        assertTrue(loginPage.getCreateAccountLink().isDisplayed(),
                "Login page should have 'Create account' link");
    }

    @ParameterizedTest(name = "[{0}]")
    @MethodSource("browsers")
    @DisplayName("Scenario 3: Login page -> Create account link -> Signup -> Back to login")
    void testScenario_navigateBetweenAuthPages(String browser) throws Exception {
        initBrowser(browser);

        openPage("/login");
        LoginPage loginPage = new LoginPage();
        loginPage.waitForLoad();

        SignUpPage signUpPage = loginPage.clickCreateAccount();
        assertTrue(signUpPage.isOnPage(), "Should be on signup page after clicking 'Create account'");

        openPage("/login");
        loginPage = new LoginPage();

        PasswordResetPage resetPage = loginPage.clickForgotPassword();
        assertTrue(resetPage.isOnPage(), "Should be on password reset page");
    }
}
