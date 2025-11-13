# OrangeHRM Selenium Automation Project

![Java](https://img.shields.io/badge/Java-17-blue.svg)
![Selenium](https://img.shields.io/badge/Selenium-Automation-green)
![TestNG](https://img.shields.io/badge/TestNG-Framework-orange)
![Maven](https://img.shields.io/badge/Maven-Build-red)

## 🔗 Demo Application URL
This Selenium TestNG automation framework tests the OrangeHRM **demo site**:  
https://opensource-demo.orangehrmlive.com/

## 📘 Project Description
This is a Selenium WebDriver automation framework for the OrangeHRM application using the Page Object Model (POM) in Java with TestNG and Maven.

## 🔧 Project Structure
```
OrangeHRMAutomationFramework/
│
├── screenshots/
│ └── newUserLeaveApplyFlow_20251113_220404.png
│
├── src/
│ ├── main/
│ │ ├── java/
│ │ │ └── com.orangehrm.framework/
│ │ │ ├── base/
│ │ │ │ └── BaseTest.java
│ │ │ └── utils/
│ │ │ └── ConfigReader.java
│ │ └── resources/
│ │ └── config.properties
│ │
│ ├── test/
│ │ ├── java/
│ │ │ ├── com.orangehrm.framework.tests/
│ │ │ │ ├── AdminTest.java
│ │ │ │ ├── LoginTest.java
│ │ │ │ ├── Login_AdminUser.java
│ │ │ │ ├── Admin_ChangePasswordTest.java
│ │ │ │ ├── Admin_Verify_NewEmployee_Info.java
│ │ │ │ ├── LeaveEntitlementTest.java
│ │ │ │ ├── LeaveApprovalTest.java
│ │ │ │ ├── Enable_Disable_Modules.java
│ │ │ │ └── NewUser_Leave_Apply.java
│ │ │ │
│ │ │ └── webpage_ui_locators/
│ │ │ └── All Page Objects
│ │ │
│ │ └── testng.xml
│ │
│ └── target/
│
└── README.md        └── webpage_ui_locators/
```

## 🧪 Features Covered
- Admin adds new employees and assigns leave entitlements.
- Admin approves leaves and changes passwords.
- New users apply for leave and verify info.
- TestNG framework with Page Object Model.
- Screenshot On Every Failure

## 🛠 Tools Used
- Java
- Selenium WebDriver
- TestNG
- Maven
- Common IO

## ▶️ How to Run
```bash
mvn clean test
```

## 📄 Sample Test Cases
Test cases are available in the `com.orangehrm.framework.tests` directory, and UI element locators are defined in `webpage_ui_locators/`.

## 👤 Author
Vishnu Kant
