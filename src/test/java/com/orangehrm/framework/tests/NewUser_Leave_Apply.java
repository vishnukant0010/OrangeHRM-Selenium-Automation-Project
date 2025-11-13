package com.orangehrm.framework.tests;
import static org.testng.Assert.*;
import java.time.Duration;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

import org.testng.annotations.Test;

import com.orangehrm.framework.base.BaseTest;

import webpage_ui_locators.WebPage_UI_Element_Locators.*;

public class NewUser_Leave_Apply extends BaseTest {

    WebDriverWait wait;

    // ---------- Reusable Methods ----------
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

    private void selectFromDropdown(java.util.List<WebElement> list, String value) {
        for (WebElement e : list) {
            if (e.getText().trim().equals(value)) {
                e.click();
                break;
            }
        }
    }

    @Test(description = "Verify UserLeave")
    public void newUserLeaveApplyFlow() {

        wait = new WebDriverWait(driver, Duration.ofSeconds(12));

        // -------------------------------------------------------------
        // Test Data
        // -------------------------------------------------------------
        String adminU = "Admin";
        String adminP = "admin123";

        String fn = "Hiroki";
        String ln = "Totoki";
        String empU = "hiroki_totoki";
        String empP = "hiroki_totoki123";

        // -------------------------------------------------------------
        // Page Objects
        // -------------------------------------------------------------
        LoginPage loginPage = new LoginPage(driver);
        DashboardPage dash = new DashboardPage(driver);
        Sidemenu_Modules menu = new Sidemenu_Modules(driver);
        AddEmployee_Menu add = new AddEmployee_Menu(driver);
        EmployeeList_Menu list = new EmployeeList_Menu(driver);
        Entitlement_Menu ent = new Entitlement_Menu(driver);
        ApplyLeave_Menu apply = new ApplyLeave_Menu(driver);
        MyLeave_Menu myleave = new MyLeave_Menu(driver);
        ToastMessage toast = new ToastMessage(driver);

        // -------------------------------------------------------------
        // 1) ADMIN → ADD NEW EMPLOYEE
        // -------------------------------------------------------------
        login(adminU, adminP);
        assertEquals(dash.dashboard_label.getText(), "Dashboard");

        menu.pim_module.click();
        add.add_employee_menu.click();
        assertEquals(add.addemp_namelabel.getText(), "Add Employee");

        add.addemp_first_name.sendKeys(fn);
        add.addemp_last_name.sendKeys(ln);

        String empID = add.addemp_emp_id.getAttribute("value");

        add.addemp_cld_toggle_btn.click();
        add.addemp_cld_unamefield.sendKeys(empU);

        assertTrue(add.addemp_cld_status_radio_btn.isSelected());

        add.addemp_cld_password_field.sendKeys(empP);
        add.addemp_cld_confirm_password_field.sendKeys(empP);

        add.addemp_cld_save_btn.click();

        wait.until(ExpectedConditions.visibilityOf(toast.toast_msg));
        System.out.println("Employee Created → " + toast.toast_msg.getText());

        // -------------------------------------------------------------
        // 2) ADMIN → VERIFY EMPLOYEE IN EMPLOYEE LIST
        // -------------------------------------------------------------
        menu.pim_module.click();
        list.emplist_empname.sendKeys(fn);
        list.emplist_empid.sendKeys(empID);
        list.emplist_search_btn.click();

        assertEquals(list.emplist_record_table_label.getText(), "(1) Record Found");

        // -------------------------------------------------------------
        // 3) ADMIN → ADD LEAVE ENTITLEMENT
        // -------------------------------------------------------------
        menu.leave_module.click();

        ent.entitlement_dd_menu.click();
        selectFromDropdown(ent.entitlement_dd_menu_list, "Add Entitlements");

        assertEquals(ent.add_leave_entitlement_label.getText(), "Add Leave Entitlement");

        ent.add_leave_entitle_empname.sendKeys(fn);
        selectFromDropdown(ent.add_leave_entitle_empname_list, fn + " " + ln);

        ent.add_leave_entitle_leavetype.click();
        selectFromDropdown(ent.add_leave_entitle_leavetype_list, "CAN - Personal");

        ent.add_leave_entitle_field.sendKeys("12");
        ent.add_leave_entitle_savebtn.click();

        wait.until(ExpectedConditions.visibilityOf(ent.add_leave_entitle_dialogpoup));
        ent.add_leave_entitle_dialogsavebtn.click();

        wait.until(ExpectedConditions.visibilityOf(toast.toast_msg));
        System.out.println("Leave Entitlement Added → " + toast.toast_msg.getText());

        logout();
        assertTrue(loginPage.login_button.isDisplayed());

        // -------------------------------------------------------------
        // 4) EMPLOYEE → VERIFY ENTITLEMENT
        // -------------------------------------------------------------
        login(empU, empP);
        assertEquals(dash.dashboard_label.getText(), "Dashboard");

        menu.leave_module.click();
        ent.entitlement_dd_menu.click();
        selectFromDropdown(ent.entitlement_dd_menu_list, "My Entitlements");

        assertEquals(ent.my_leave_entitlement_label.getText(), "My Leave Entitlements");

        // -------------------------------------------------------------
        // 5) EMPLOYEE → APPLY LEAVE
        // -------------------------------------------------------------
        apply.apply_leave_menu.click();
        assertEquals(apply.apply_leave_label.getText(), "Apply Leave");

        apply.leavetype_dd.click();
        selectFromDropdown(apply.leavetype_dd_list, "CAN - Personal");

        wait.until(d -> apply.leavebalance_label.getText().contains("12.00"));
        String beforeBalance = apply.leavebalance_label.getText();
        System.out.println("Balance BEFORE Apply → " + beforeBalance);

        apply.from_date_field.click();
        apply.fromdate_select.click();
        apply.comment_box.sendKeys("Testing Purpose");
        apply.apply_btn.click();

        wait.until(ExpectedConditions.visibilityOf(toast.toast_msg));
        System.out.println("Leave Apply Toast → " + toast.toast_msg.getText());

        apply.leavetype_dd.click();
        selectFromDropdown(apply.leavetype_dd_list, "CAN - Personal");

        wait.until(d -> !apply.leavebalance_label.getText().equals(beforeBalance));
        String afterBalance = apply.leavebalance_label.getText();
        System.out.println("Balance AFTER Apply → " + afterBalance);

        // -------------------------------------------------------------
        // 6) EMPLOYEE → VERIFY RECORD IN MY LEAVE
        // -------------------------------------------------------------
        myleave.my_leave_menu.click();

        wait.until(d -> myleave.myleave_record_table_label.getText().contains("Record Found"));
        assertEquals(myleave.myleave_record_table_label.getText(), "(1) Record Found");

        System.out.println(
                "Date: " + myleave.myleave_record_table_date.getText() +
                        " | Name: " + myleave.myleave_record_table_empname.getText() +
                        " | Type: " + myleave.myleave_record_table_leavetype.getText() +
                        " | Balance: " + myleave.myleave_record_table_leavebalance_days.getText() +
                        " | Days: " + myleave.myleave_record_table_nofdays.getText() +
                        " | Status: " + myleave.myleave_record_table_status.getText()
        );

        logout();
        assertTrue(loginPage.login_button.isDisplayed());
    }
}
