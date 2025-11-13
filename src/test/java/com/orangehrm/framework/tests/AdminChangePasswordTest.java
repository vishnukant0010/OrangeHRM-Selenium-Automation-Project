package com.orangehrm.framework.tests;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import com.orangehrm.framework.base.BaseTest;

import webpage_ui_locators.WebPage_UI_Element_Locators.AddEmployee_Menu;
import webpage_ui_locators.WebPage_UI_Element_Locators.DashboardPage;
import webpage_ui_locators.WebPage_UI_Element_Locators.EmployeeList_Menu;
import webpage_ui_locators.WebPage_UI_Element_Locators.LoginPage;
import webpage_ui_locators.WebPage_UI_Element_Locators.Sidemenu_Modules;
import webpage_ui_locators.WebPage_UI_Element_Locators.SystemUser_Screen;
import webpage_ui_locators.WebPage_UI_Element_Locators.ToastMessage;

public class AdminChangePasswordTest extends BaseTest {

    WebDriverWait wait;

    private void login(String username, String password) {
        LoginPage login = new LoginPage(driver);
        login.login_username.sendKeys(username);
        login.login_password.sendKeys(password);
        login.login_button.click();
    }

    private void logout() {
        DashboardPage dashboard = new DashboardPage(driver);
        dashboard.user_account_menu.click();
        dashboard.user_logout_dd.click();
    }

    @Test(description = "Change Admin Password for Employee")
    public void adminChangePasswordForEmployee() {

        wait = new WebDriverWait(driver, Duration.ofSeconds(12));

        // ===== Test Data =====
        final String adminUser = "Admin";
        final String adminPass = "admin123";

        final String fname = "Satya";
        final String lname = "Nadella";
        final String empUser = "satya_nadella";
        final String empPass = "satya_nadella123";
        final String newPass = "satya_nadella1234";

        // ===== Page Objects =====
        LoginPage loginPage = new LoginPage(driver);
        DashboardPage dashboard = new DashboardPage(driver);
        Sidemenu_Modules menu = new Sidemenu_Modules(driver);
        AddEmployee_Menu addEmp = new AddEmployee_Menu(driver);
        EmployeeList_Menu list = new EmployeeList_Menu(driver);
        SystemUser_Screen sys = new SystemUser_Screen(driver);
        ToastMessage toast = new ToastMessage(driver);

        // ================= Admin Login =================
        login(adminUser, adminPass);
        assertEquals(dashboard.dashboard_label.getText(), "Dashboard");

        // ================= Add New Employee =================
        menu.pim_module.click();
        addEmp.add_employee_menu.click();
        assertEquals(addEmp.addemp_namelabel.getText(), "Add Employee");

        addEmp.addemp_first_name.sendKeys(fname);
        addEmp.addemp_last_name.sendKeys(lname);

        String empID = addEmp.addemp_emp_id.getAttribute("value");
        System.out.println("New Emp ID: " + empID);

        // Wait for loader
        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.cssSelector("div.oxd-form-loader")));

        // Create login details
        addEmp.addemp_cld_toggle_btn.click();
        addEmp.addemp_cld_unamefield.sendKeys(empUser);
        assertTrue(addEmp.addemp_cld_status_radio_btn.isSelected());

        addEmp.addemp_cld_password_field.sendKeys(empPass);
        addEmp.addemp_cld_confirm_password_field.sendKeys(empPass);
        addEmp.addemp_cld_save_btn.click();

        wait.until(ExpectedConditions.visibilityOf(toast.toast_msg));
        System.out.println(toast.toast_msg.getText());

        // ================= Verify Employee in List =================
        list.emp_list_menu.click();
        assertEquals(list.emp_information_label.getText(), "Employee Information");

        list.emplist_empname.sendKeys(fname);
        list.emplist_empid.sendKeys(empID);
        list.emplist_search_btn.click();
        assertEquals(list.emplist_record_table_label.getText(), "(1) Record Found");

        // ================= Logout Admin =================
        logout();
        assertTrue(loginPage.login_button.isDisplayed());

        // ================= Employee Login Test =================
        login(empUser, empPass);
        assertEquals(dashboard.dashboard_label.getText(), "Dashboard");

        logout();
        assertTrue(loginPage.login_button.isDisplayed());

        // ================= Wrong Password Test =================
        loginPage.login_username.sendKeys(empUser);
        loginPage.login_password.sendKeys("wrong_pass");
        loginPage.login_button.click();

        assertEquals(loginPage.login_invalid_credentials_label.getText(),
                "Invalid credentials");

        // ================= Admin Changes Employee Password =================
        login(adminUser, adminPass);
        assertEquals(dashboard.dashboard_label.getText(), "Dashboard");

        menu.admin_module.click();
        assertEquals(sys.system_user_label.getText(), "System Users");

        sys.system_user_name_field.sendKeys(fname);

        for (WebElement e : sys.system_user_name_autolist) {
            if (e.getText().equals("Satya Nadella")) {
                e.click();
                break;
            }
        }

        sys.system_user_search_btn.click();
        assertEquals(sys.system_user_record_label.getText(), "(1) Record Found");

        sys.system_record_table_editbutton.click();
        assertEquals(sys.edit_user_label.getText(), "Edit User");

        // Select employee name again
        sys.edit_user_empname.click();
        for (WebElement e : sys.edit_user_empname_autolist) {
            if (e.getText().equals("Satya Nadella")) {
                e.click();
                break;
            }
        }

        sys.change_password_chkbox.click();
        sys.change_password_input.sendKeys(newPass);
        sys.change_confirm_passwInput.sendKeys(newPass);
        sys.edituser_save_btn.click();

        wait.until(ExpectedConditions.visibilityOf(toast.toast_msg));
        System.out.println("Password Changed: " + toast.toast_msg.getText());

        logout();
        assertTrue(loginPage.login_button.isDisplayed());

        // ================= Employee Logs In With New Password =================
        login(empUser, newPass);
        assertEquals(dashboard.dashboard_label.getText(), "Dashboard");

        logout();
        assertTrue(loginPage.login_button.isDisplayed());
    }
}
