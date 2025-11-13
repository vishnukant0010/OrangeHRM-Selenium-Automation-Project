package com.orangehrm.framework.tests;

import com.orangehrm.framework.base.BaseTest;
import com.orangehrm.framework.utils.ConfigReader;
import org.testng.Assert;
import org.testng.annotations.Test;
import webpage_ui_locators.WebPage_UI_Element_Locators.LoginPage;
import webpage_ui_locators.WebPage_UI_Element_Locators.DashboardPage;

public class LoginTest extends BaseTest {

    @Test(description = "Verify login with valid credentials")
    public void testValidLogin() {
        LoginPage login = new LoginPage(driver);
        DashboardPage dashboard = new DashboardPage(driver);

        login.login_username.sendKeys(ConfigReader.getProperty("username"));
        login.login_password.sendKeys(ConfigReader.getProperty("password"));
        login.login_button.click();

        Assert.assertTrue(
                dashboard.dashboard_label.isDisplayed(),
                "Valid login failed → Dashboard not visible!"
        );
    }


    @Test(description = "Verify login fails with invalid credentials")
    public void testInvalidLogin() {
        LoginPage login = new LoginPage(driver);

        login.login_username.sendKeys("wrongUser");
        login.login_password.sendKeys("wrongPass");
        login.login_button.click();

        String error = login.login_invalid_credentials_label.getText();

        Assert.assertTrue(
                error.contains("Invalid") || error.contains("invalid"),
                "Expected error message not displayed! Actual: " + error
        );
    }


    @Test(description = "Verify validation for empty username & password fields")
    public void testEmptyLogin() {
        LoginPage login = new LoginPage(driver);

        login.login_button.click(); // Click without entering anything

        boolean isUsernameRequiredVisible = login.login_username
                .getAttribute("class")
                .contains("oxd-input--error");

        boolean isPasswordRequiredVisible = login.login_password
                .getAttribute("class")
                .contains("oxd-input--error");

        Assert.assertTrue(
                isUsernameRequiredVisible || isPasswordRequiredVisible,
                "Required validation not triggered for empty login!"
        );
    }
}
