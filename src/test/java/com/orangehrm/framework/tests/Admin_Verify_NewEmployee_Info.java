package com.orangehrm.framework.tests;

import static org.testng.Assert.*;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.*;

import org.testng.annotations.Test;

import com.orangehrm.framework.base.BaseTest;

import webpage_ui_locators.WebPage_UI_Element_Locators.*;

public class Admin_Verify_NewEmployee_Info extends BaseTest {

    WebDriverWait wait;

    // ---------------- REUSABLE METHODS ---------------- //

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

    // ------------------ MAIN TEST --------------------- //

    @Test
    public void verifyNewEmployeePersonalInfo() throws InterruptedException {

        wait = new WebDriverWait(driver, Duration.ofSeconds(12));

        // ------------ Test Data --------------
        final String adminU = "Admin";
        final String adminP = "admin123";

        final String fn = "Kalyan";
        final String ln = "Krishnamurthy";
        final String empU = "kalyan_krisu";
        final String empP = "kalyan_krish123";

        LoginPage loginPage = new LoginPage(driver);
        DashboardPage dash = new DashboardPage(driver);
        Sidemenu_Modules menu = new Sidemenu_Modules(driver);
        AddEmployee_Menu add = new AddEmployee_Menu(driver);
        EmployeeList_Menu list = new EmployeeList_Menu(driver);
        ToastMessage toast = new ToastMessage(driver);

        // ============================================================
        // 1) ADMIN → ADD EMPLOYEE
        // ============================================================

        login(adminU, adminP);
        assertEquals(dash.dashboard_label.getText(), "Dashboard");

        menu.pim_module.click();
        add.add_employee_menu.click();

        assertEquals(add.addemp_namelabel.getText(), "Add Employee");

        add.addemp_first_name.sendKeys(fn);
        add.addemp_last_name.sendKeys(ln);

        String empID = add.addemp_emp_id.getAttribute("value");

        waitForLoader();

        add.addemp_cld_toggle_btn.click();
        add.addemp_cld_unamefield.sendKeys(empU);
        add.addemp_cld_password_field.sendKeys(empP);
        add.addemp_cld_confirm_password_field.sendKeys(empP);

        add.addemp_cld_save_btn.click();

        wait.until(ExpectedConditions.visibilityOf(toast.toast_msg));

        list.emp_list_menu.click();
        assertEquals(list.emp_information_label.getText(), "Employee Information");

        list.emplist_empname.sendKeys(fn);
        list.emplist_empid.sendKeys(empID);
        list.emplist_search_btn.click();
        assertEquals(list.emplist_record_table_label.getText(), "(1) Record Found");

        // click record
        list.emplist_tabel_record.click();

        // Capture BEFORE personal info
        String beforeNation = list.emplis_personal_national_dd.getText();
        String beforeMarital = list.emplist_personal_marital_dd.getText();
        String beforeBlood = list.emplist_personal_bloodtype_dd.getText();

        boolean beforeMale = list.emplist_personal_gender_male_btn.isSelected();
        boolean beforeFemale = list.emplist_personal_gender_female_btn.isSelected();

        // logout admin
        logout();
        assertTrue(loginPage.login_button.isDisplayed());

        // ============================================================
        // 2) EMPLOYEE → UPDATE PERSONAL INFO
        // ============================================================

        login(empU, empP);
        assertEquals(dash.dashboard_label.getText(), "Dashboard");

        menu.my_info_module.click();

        // update nationality
        list.emplis_personal_national_dd.click();
        for (WebElement e : list.emplist_personal_national_dd_lists) {
            if (e.getText().equals("Indian")) {
                e.click(); break;
            }
        }

        // update marital
        list.emplist_personal_marital_dd.click();
        for (WebElement e : list.emplist_personal_marital_dd_list) {
            if (e.getText().equals("Single")) {
                e.click(); break;
            }
        }

        // update gender
        list.emplist_personal_gender_male.click();

        // save
        list.emplist_personal_savebtn.click();

        // update blood type
        list.emplist_personal_bloodtype_dd.click();
        for (WebElement e : list.emplist_Personal_bloodtype_dd_list) {
            if (e.getText().equals("B+")) {
                e.click(); break;
            }
        }

        list.emplist_personal_customfield_savebtn.click();

        logout();

        // ============================================================
        // 3) ADMIN → VERIFY UPDATED PERSONAL INFO
        // ============================================================

        login(adminU, adminP);
        assertEquals(dash.dashboard_label.getText(), "Dashboard");

        menu.pim_module.click();

        list.emplist_empname.sendKeys(fn);
        list.emplist_empid.sendKeys(empID);
        list.emplist_search_btn.click();
        list.emplist_tabel_record.click();

        // AFTER
        String afterNation = list.emplis_personal_national_dd.getText();
        String afterMarital = list.emplist_personal_marital_dd.getText();
        String afterBlood = list.emplist_personal_bloodtype_dd.getText();

        boolean afterMale = list.emplist_personal_gender_male_btn.isSelected();
        boolean afterFemale = list.emplist_personal_gender_female_btn.isSelected();

        // Validation Print
        System.out.println("\n--- BEFORE UPDATE ---");
        System.out.println("Nation: " + beforeNation);
        System.out.println("Marital: " + beforeMarital);
        System.out.println("Blood: " + beforeBlood);
        System.out.println("Male: " + beforeMale + " Female: " + beforeFemale);

        System.out.println("\n--- AFTER UPDATE ---");
        System.out.println("Nation: " + afterNation);
        System.out.println("Marital: " + afterMarital);
        System.out.println("Blood: " + afterBlood);
        System.out.println("Male: " + afterMale + " Female: " + afterFemale);

        // Assertions
        assertEquals(afterNation, "Indian");
        assertEquals(afterMarital, "Single");
        assertEquals(afterBlood, "B+");
        assertTrue(afterMale);

        logout();
    }
}
