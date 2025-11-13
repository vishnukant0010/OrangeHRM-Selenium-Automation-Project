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

import webpage_ui_locators.WebPage_UI_Element_Locators.*;

public class LeaveApprovalTest extends BaseTest {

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

    @Test
    public void leaveApprovalFlow() {

        wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        // ====== Test Data ======
        final String adminU = "Admin";
        final String adminP = "admin123";

        final String f = "Roy";
        final String l = "Jakobs";
        final String empU = "roy_jakobs";
        final String empP = "roy_jakobs123";

        // ===== Page Objects =====
        LoginPage loginPage = new LoginPage(driver);
        DashboardPage dash = new DashboardPage(driver);
        Sidemenu_Modules menu = new Sidemenu_Modules(driver);
        AddEmployee_Menu add = new AddEmployee_Menu(driver);
        EmployeeList_Menu list = new EmployeeList_Menu(driver);
        Entitlement_Menu ent = new Entitlement_Menu(driver);
        ApplyLeave_Menu apply = new ApplyLeave_Menu(driver);
        MyLeave_Menu myleave = new MyLeave_Menu(driver);
        LeaveList_Menu leaveList = new LeaveList_Menu(driver);
        ToastMessage toast = new ToastMessage(driver);

        // ================================================================
        // 1. ADMIN → ADD EMPLOYEE
        // ================================================================

        login(adminU, adminP);
        assertEquals(dash.dashboard_label.getText(), "Dashboard");

        menu.pim_module.click();
        add.add_employee_menu.click();

        assertEquals(add.addemp_namelabel.getText(), "Add Employee");

        add.addemp_first_name.sendKeys(f);
        add.addemp_last_name.sendKeys(l);

        String empID = add.addemp_emp_id.getAttribute("value");

        // wait for loader
        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.cssSelector("div.oxd-form-loader")));

        add.addemp_cld_toggle_btn.click();
        add.addemp_cld_unamefield.sendKeys(empU);
        add.addemp_cld_password_field.sendKeys(empP);
        add.addemp_cld_confirm_password_field.sendKeys(empP);
        add.addemp_cld_save_btn.click();

        wait.until(ExpectedConditions.visibilityOf(toast.toast_msg));
        System.out.println("Employee Added → " + toast.toast_msg.getText());

        list.emp_list_menu.click();
        assertEquals(list.emp_information_label.getText(), "Employee Information");

        list.emplist_empname.sendKeys(f);
        list.emplist_empid.sendKeys(empID);
        list.emplist_search_btn.click();

        assertEquals(list.emplist_record_table_label.getText(), "(1) Record Found");

        logout();
        assertTrue(loginPage.login_button.isDisplayed());

        // ================================================================
        // 2. ADMIN → ADD ENTITLEMENT
        // ================================================================

        login(adminU, adminP);
        assertEquals(dash.dashboard_label.getText(), "Dashboard");

        menu.leave_module.click();
        ent.entitlement_dd_menu.click();

        for (WebElement el : ent.entitlement_dd_menu_list) {
            if (el.getText().equals("Add Entitlements")) {
                el.click(); break;
            }
        }

        assertEquals(ent.add_leave_entitlement_label.getText(), "Add Leave Entitlement");

        wait.until(ExpectedConditions.elementToBeClickable(ent.add_leave_entitle_empname));

        ent.add_leave_entitle_empname.sendKeys("Roy");

        for (WebElement el : ent.add_leave_entitle_empname_list) {
            if (el.getText().equals("Roy Jakobs")) {
                el.click(); break;
            }
        }

        ent.add_leave_entitle_leavetype.click();

        for (WebElement el : ent.add_leave_entitle_leavetype_list) {
            if (el.getText().equals("CAN - Personal")) {
                el.click(); break;
            }
        }

        ent.add_leave_entitle_field.sendKeys("12");
        ent.add_leave_entitle_savebtn.click();

        System.out.println(ent.add_leave_entitle_dialogpoup.getText());
        ent.add_leave_entitle_dialogsavebtn.click();

        wait.until(ExpectedConditions.visibilityOf(toast.toast_msg));
        System.out.println("Added Leave Days → " + toast.toast_msg.getText());

        logout();

        // ================================================================
        // 3. EMPLOYEE → CHECK ENTITLEMENT & APPLY LEAVE
        // ================================================================

        login(empU, empP);
        assertEquals(dash.dashboard_label.getText(), "Dashboard");

        menu.leave_module.click();
        ent.entitlement_dd_menu.click();

        for (WebElement el : ent.entitlement_dd_menu_list) {
            if (el.getText().equals("My Entitlements")) {
                el.click(); break;
            }
        }

        assertEquals(ent.my_leave_entitlement_label.getText(), "My Leave Entitlements");
        System.out.println("Entitlement → " + ent.my_entitle_totalday_label.getText());

        // APPLY LEAVE
        apply.apply_leave_menu.click();
        assertEquals(apply.apply_leave_label.getText(), "Apply Leave");

        apply.leavetype_dd.click();

        for (WebElement el : apply.leavetype_dd_list) {
            if (el.getText().equals("CAN - Personal")) {
                el.click(); break;
            }
        }

        wait.until(d -> apply.leavebalance_label.getText().contains("12.00"));

        apply.from_date_field.click();
        apply.fromdate_select.click();
        apply.comment_box.sendKeys("Leave testing");
        apply.apply_btn.click();

        wait.until(ExpectedConditions.visibilityOf(toast.toast_msg));
        System.out.println("Leave Applied → " + toast.toast_msg.getText());

        myleave.my_leave_menu.click();

        wait.until(d -> myleave.myleave_record_table_label.getText().contains("Record Found"));
        assertEquals(myleave.myleave_record_table_label.getText(), "(1) Record Found");

        logout();

        // ================================================================
        // 4. ADMIN → APPROVE LEAVE
        // ================================================================

        login(adminU, adminP);
        assertEquals(dash.dashboard_label.getText(), "Dashboard");

        menu.leave_module.click();
        assertEquals(leaveList.leavelist_label.getText(), "Leave List");

        String empName = leaveList.leavelist_record_table_empname.getText();

        if (empName.equals("Roy Jakobs")) {

            if (leaveList.leavelist_record_table_status.getText().contains("Pending Approval")) {
                leaveList.leavelist_record_table_approvalbtn.click();
                System.out.println("Leave Approved");
            } else {
                System.out.println("Leave already approved");
            }

        } else {
            System.out.println("No Leave Rows Found");
        }

        logout();

        // ================================================================
        // 5. EMPLOYEE → CHECK APPROVAL
        // ================================================================

        login(empU, empP);
        assertEquals(dash.dashboard_label.getText(), "Dashboard");

        menu.leave_module.click();

        String finalStatus = leaveList.leavelist_record_table_status.getText();

        if (finalStatus.contains("Scheduled")) {
            System.out.println("Leave Approved Successfully");
        } else {
            System.out.println("Leave Not Approved");
        }

        logout();
    }
}
