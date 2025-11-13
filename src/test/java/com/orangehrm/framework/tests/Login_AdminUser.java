package com.orangehrm.framework.tests;

import static org.testng.Assert.*;

import org.testng.annotations.Test;

import com.orangehrm.framework.base.BaseTest;

import webpage_ui_locators.WebPage_UI_Element_Locators.DashboardPage;
import webpage_ui_locators.WebPage_UI_Element_Locators.LoginPage;

public class Login_AdminUser extends BaseTest {

    private void login(String username, String password) {
        LoginPage lpage = new LoginPage(driver);
        lpage.login_username.sendKeys(username);
        lpage.login_password.sendKeys(password);
        lpage.login_button.click();
    }

    private void logout() {
        DashboardPage dashboard = new DashboardPage(driver);
        dashboard.user_account_menu.click();
        dashboard.user_logout_dd.click();
    }

    @Test(description = "Admin Login Test")
    public void adminLoginTest() {

        final String USERNAME = "Admin";
        final String PASSWORD = "admin123";

        LoginPage loginPage = new LoginPage(driver);
        DashboardPage dashboard = new DashboardPage(driver);

        // ------------------ LOGIN ------------------
        login(USERNAME, PASSWORD);

        // ------------------ VERIFY DASHBOARD ------------------
        assertEquals(dashboard.dashboard_label.getText(), "Dashboard", "Dashboard Not Loaded");

        System.out.println("Logged in as: " + dashboard.user_name_txt.getText());

        // ------------------ LOGOUT ------------------
        logout();

        // ------------------ VERIFY LOGOUT ------------------
        assertTrue(loginPage.login_button.isDisplayed(), "Logout Failed: Login button not visible");
    }
}
