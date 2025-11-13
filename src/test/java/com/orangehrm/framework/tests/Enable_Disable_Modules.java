package com.orangehrm.framework.tests;

import static org.testng.Assert.*;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.*;

import org.testng.annotations.Test;

import com.orangehrm.framework.base.BaseTest;

import webpage_ui_locators.WebPage_UI_Element_Locators.*;

public class Enable_Disable_Modules extends BaseTest {

    WebDriverWait wait;

    private void login(String u, String p) {
        LoginPage page = new LoginPage(driver);
        page.login_username.sendKeys(u);
        page.login_password.sendKeys(p);
        page.login_button.click();
    }

    private void logout() {
        DashboardPage dash = new DashboardPage(driver);
        dash.user_account_menu.click();
        dash.user_logout_dd.click();
    }

    private void waitForLoader() {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.cssSelector("div.oxd-form-loader")
        ));
    }

    @Test
    public void enableDisableModules() {

        wait = new WebDriverWait(driver, Duration.ofSeconds(12));

        final String adminU = "Admin";
        final String adminP = "admin123";

        LoginPage loginPage = new LoginPage(driver);
        DashboardPage dash = new DashboardPage(driver);
        Sidemenu_Modules menu = new Sidemenu_Modules(driver);
        Config_Menu config = new Config_Menu(driver);
        ToastMessage toast = new ToastMessage(driver);

        // ======================================================
        // 1) LOGIN AS ADMIN
        // ======================================================

        login(adminU, adminP);
        assertEquals(dash.dashboard_label.getText(), "Dashboard");

        System.out.println("\n--- Sidebar BEFORE disabling modules ---");
        for (WebElement el : menu.sidebar_menulists) {
            System.out.println(el.getText());
        }

        // ======================================================
        // 2) GO TO MODULE CONFIGURATION
        // ======================================================

        menu.admin_module.click();
        config.admin_config_menu.click();

        for (WebElement dd : config.admin_config_dd_lists) {
            if (dd.getText().equals("Modules")) {
                dd.click();
                break;
            }
        }

        assertEquals(config.admin_module_config_label.getText(), "Module Configuration");

        // ======================================================
        // 3) DISABLE ALL MODULES
        // ======================================================

        config.admin_module_toggle_btn.click();
        config.pim_module_toggle_btn.click();
        config.leave_module_toggle_btn.click();
        config.time_module_toggle_btn.click();
        config.recruitment_module_toggle_btn.click();
        config.performance_module_toggle_btn.click();
        config.directory_module_toggle_btn.click();
        config.mainteaance_module_toggle_btn.click();
        config.mobilemodule_toggle_btn.click();
        config.claim_module_toggle_btn.click();
        config.buzz_module_toggle_btn.click();

        config.config_module_save_btn.click();

        wait.until(ExpectedConditions.visibilityOf(toast.toast_msg));
        System.out.println("\nModules Update → " + toast.toast_msg.getText());

        driver.navigate().refresh();

        // ======================================================
        // 4) VERIFY SIDEBAR AFTER DISABLING MODULES
        // ======================================================

        System.out.println("\n--- Sidebar AFTER disabling modules ---");
        for (WebElement el : menu.sidebar_menulists) {
            System.out.println(el.getText());
        }

        // ======================================================
        // 5) LOGOUT
        // ======================================================

        logout();
        assertTrue(loginPage.login_button.isDisplayed());
    }
}
