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
import webpage_ui_locators.WebPage_UI_Element_Locators.Entitlement_Menu;
import webpage_ui_locators.WebPage_UI_Element_Locators.LoginPage;
import webpage_ui_locators.WebPage_UI_Element_Locators.Sidemenu_Modules;
import webpage_ui_locators.WebPage_UI_Element_Locators.ToastMessage;

public class LeaveEntitlementTest extends BaseTest {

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

    @Test
    public void leaveEntitlementFlow() throws InterruptedException {

        wait = new WebDriverWait(driver, Duration.ofSeconds(12));

        LoginPage login = new LoginPage(driver);
        DashboardPage dashboard = new DashboardPage(driver);
        Sidemenu_Modules smenu = new Sidemenu_Modules(driver);
        AddEmployee_Menu addEmp = new AddEmployee_Menu(driver);
        ToastMessage toast = new ToastMessage(driver);
        EmployeeList_Menu empList = new EmployeeList_Menu(driver);
        Entitlement_Menu entitle = new Entitlement_Menu(driver);

        // ================= Admin Login =================
        login("Admin", "admin123");
        assertEquals(dashboard.dashboard_label.getText(), "Dashboard");

        // ============ Create New Employee ==============
        smenu.pim_module.click();
        addEmp.add_employee_menu.click();
        assertEquals(addEmp.addemp_namelabel.getText(), "Add Employee");

        addEmp.addemp_first_name.sendKeys("Tim");
        addEmp.addemp_last_name.sendKeys("Cook");

        String empID = addEmp.addemp_emp_id.getAttribute("value");
        System.out.println("New Emp ID: " + empID);

        // Wait for loader before clicking toggle
        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.cssSelector("div.oxd-form-loader")));

        addEmp.addemp_cld_toggle_btn.click();
        addEmp.addemp_cld_unamefield.sendKeys("tim_cook");

        assertTrue(addEmp.addemp_cld_status_radio_btn.isSelected());

        addEmp.addemp_cld_password_field.sendKeys("tim_cook123");
        addEmp.addemp_cld_confirm_password_field.sendKeys("tim_cook123");
        addEmp.addemp_cld_save_btn.click();

        wait.until(ExpectedConditions.visibilityOf(toast.toast_msg));
        System.out.println(toast.toast_msg.getText());

        // ============ Verify Employee in List =============
        empList.emp_list_menu.click();
        assertEquals(empList.emp_information_label.getText(), "Employee Information");

        empList.emplist_empname.sendKeys("Tim");
        empList.emplist_empid.sendKeys(empID);
        empList.emplist_search_btn.click();

        assertEquals(empList.emplist_record_table_label.getText(), "(1) Record Found");

        // ============ Logout Admin ===============
        logout();
        assertTrue(login.login_button.isDisplayed());

        // ============ Login as New Employee ===============
        login("tim_cook", "tim_cook123");
        assertEquals(dashboard.dashboard_label.getText(), "Dashboard");

        // ============ Check “My Entitlements” =============
        smenu.leave_module.click();
        entitle.entitlement_dd_menu.click();

        for (WebElement el : entitle.entitlement_dd_menu_list) {
            if (el.getText().equals("My Entitlements")) {
                el.click(); break;
            }
        }

        assertEquals(entitle.my_leave_entitlement_label.getText(), "My Leave Entitlements");
        System.out.println("Initial Leave: " + entitle.my_entitle_totalday_label.getText());

        // Logout Employee
        logout();

        // ================= Admin Adds Leave Entitlement =================
        login("Admin", "admin123");
        assertEquals(dashboard.dashboard_label.getText(), "Dashboard");

        smenu.leave_module.click();
        entitle.entitlement_dd_menu.click();

        for (WebElement el : entitle.entitlement_dd_menu_list) {
            if (el.getText().equals("Add Entitlements")) {
                el.click();
                break;
            }
        }

        assertEquals(entitle.add_leave_entitlement_label.getText(), "Add Leave Entitlement");

        wait.until(ExpectedConditions.elementToBeClickable(entitle.add_leave_entitle_empname));
        entitle.add_leave_entitle_empname.sendKeys("Tim");

        for (WebElement el : entitle.add_leave_entitle_empname_list) {
            if (el.getText().equals("Tim Cook")) {
                el.click(); break;
            }
        }

        entitle.add_leave_entitle_leavetype.click();

        for (WebElement el : entitle.add_leave_entitle_leavetype_list) {
            if (el.getText().equals("CAN - Personal")) {
                el.click(); break;
            }
        }

        entitle.add_leave_entitle_field.sendKeys("12");
        entitle.add_leave_entitle_savebtn.click();

        System.out.println(entitle.add_leave_entitle_dialogpoup.getText());
        entitle.add_leave_entitle_dialogsavebtn.click();

        wait.until(ExpectedConditions.visibilityOf(toast.toast_msg));
        System.out.println("Entitlement Added: " + toast.toast_msg.getText());

        logout();

        // ================= Employee Verifies Entitlement =================
        login("tim_cook", "tim_cook123");
        assertEquals(dashboard.dashboard_label.getText(), "Dashboard");

        smenu.leave_module.click();
        entitle.entitlement_dd_menu.click();

        for (WebElement el : entitle.entitlement_dd_menu_list) {
            if (el.getText().equals("My Entitlements")) {
                el.click(); break;
            }
        }

        assertEquals(entitle.my_leave_entitlement_label.getText(), "My Leave Entitlements");

        System.out.println("Final Leave: " + entitle.my_entitle_totalday_label.getText());

        logout();
        assertTrue(login.login_button.isDisplayed());
    }
}
