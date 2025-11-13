package com.orangehrm.framework.tests;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.time.Duration;

import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import com.orangehrm.framework.base.BaseTest;

import webpage_ui_locators.WebPage_UI_Element_Locators.AddEmployee_Menu;
import webpage_ui_locators.WebPage_UI_Element_Locators.DashboardPage;
import webpage_ui_locators.WebPage_UI_Element_Locators.EmployeeList_Menu;
import webpage_ui_locators.WebPage_UI_Element_Locators.LoginPage;
import webpage_ui_locators.WebPage_UI_Element_Locators.Sidemenu_Modules;
import webpage_ui_locators.WebPage_UI_Element_Locators.ToastMessage;

public class AdminTest extends BaseTest {

    @Test(description = "Adding new User Admin")
    public void adminAddingNewUser() {

        // ====== Test Data ======
        final String Username = "Admin";
        final String Password = "admin123";

        // ====== Page Objects ======
        LoginPage login = new LoginPage(driver);
        DashboardPage dashboard = new DashboardPage(driver);
        Sidemenu_Modules sidemenu = new Sidemenu_Modules(driver);
        AddEmployee_Menu addEmp = new AddEmployee_Menu(driver);
        ToastMessage toast = new ToastMessage(driver);
        EmployeeList_Menu empList = new EmployeeList_Menu(driver);

        // ====== Login ======
        login.login_username.sendKeys(Username);
        login.login_password.sendKeys(Password);
        login.login_button.click();

        // ====== Verify Dashboard ======
        assertEquals(dashboard.dashboard_label.getText(), "Dashboard", "Dashboard not visible");

        System.out.println("Logged in as: " + dashboard.user_name_txt.getText());

        // ====== Navigate to Add Employee ======
        sidemenu.pim_module.click();
        addEmp.add_employee_menu.click();

        // ====== Verify Add Employee Screen ======
        assertEquals(addEmp.addemp_namelabel.getText(), "Add Employee", "Add Employee screen not visible");

        // ====== Add New Employee ======
        addEmp.addemp_first_name.sendKeys("Bndy");
        addEmp.addemp_last_name.sendKeys("Jassy");

        String empID = addEmp.addemp_emp_id.getAttribute("value");
        System.out.println("Generated Employee ID: " + empID);

        addEmp.addemp_cld_toggle_btn.click();
        addEmp.addemp_cld_unamefield.sendKeys("andy_jaassy");

        assertTrue(addEmp.addemp_cld_status_radio_btn.isSelected(), "Status radio not enabled");

        addEmp.addemp_cld_password_field.sendKeys("andy_j123");
        addEmp.addemp_cld_confirm_password_field.sendKeys("andy_j123");
        addEmp.addemp_cld_save_btn.click();

        // ====== Verify Success Toast ======
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOf(toast.toast_msg));
        System.out.println("Toast Message: " + toast.toast_msg.getText());

        // ====== Navigate to Employee List ======
        empList.emp_list_menu.click();

        assertEquals(empList.emp_information_label.getText(), "Employee Information",
                "Employee Information screen not visible");

        // ====== Search Newly Added Employee ======
        empList.emplist_empname.sendKeys("Andy");
        empList.emplist_empid.sendKeys(empID);
        empList.emplist_search_btn.click();

        assertEquals(empList.emplist_record_table_label.getText(), "(1) Record Found", "Record not found");

        System.out.println(
                "Employee_Id: " + empList.emplist_record_table_empid.getText() +
                        " FirstName: " + empList.emplist_record_tabel_empname.getText() +
                        " LastName: " + empList.emplist_record_tabel_emplastname.getText()
        );

        // ====== Logout ======
        dashboard.user_account_menu.click();
        dashboard.user_logout_dd.click();

        assertTrue(login.login_button.isDisplayed(), "Logout failed");
    }
}
