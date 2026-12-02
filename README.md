# REST Assured API Automation Framework

## Overview

This project is a **Hybrid/Data-Driven REST Assured API Automation Framework** developed using **Java, REST Assured, TestNG, Maven, Apache POI, Extent Reports, and Log4j2**.

The framework is designed to achieve:

* **Reusability** – Common methods and utilities can be reused across multiple test cases.
* **Maintainability** – URLs, payloads, test data, and configurations are maintained separately.
* **Readability** – Organized project structure with modular design and meaningful logging.

---

# Framework Objectives

* Reusability
* Maintainability
* Readability

---

# Framework Development Phases

## Phase 1 – Understanding Requirements

Before automation starts, understand the API specifications.

* Functional Requirements
* Swagger/OpenAPI Documentation

---

## Phase 2 – Choose Automation Tool

Technology Stack:

* Java
* REST Assured Library
* Maven
* TestNG

---

## Phase 3 – Framework Design

Design a modular Hybrid/Data-Driven Framework.

Separate the project into:

* Endpoints
* Payloads
* Tests
* Utilities
* Reports
* Logs

---

## Phase 4 – Framework Development

Develop reusable components.

Implement:

* CRUD APIs
* Payload classes
* Utilities
* Reports
* Logging

---

## Phase 5 – Execution & Continuous Integration

Execute tests using:

* TestNG XML
* Maven
* Jenkins (CI)

---

# Framework Initialization

## Step 1 – Create Maven Project

Create a Maven project and configure the Java version.

---

## Step 2 – Update pom.xml

Add all required dependencies.

### Dependencies

1. REST Assured
2. Json Path
3. org.json
4. TestNG
5. Java Faker
6. Apache POI
7. Apache POI OOXML
8. Extent Reports
9. JavaFaker
10. JSON Schema Validator
11. Log4j2
<img width="1536" height="1024" alt="REST Assured Dependencies Infographic" src="https://github.com/user-attachments/assets/9fb32be6-b552-4418-87bb-156d2ef42137" />


### Maven Plugins

* maven-compiler-plugin
* maven-surefire-plugin

---

# Project Structure

```
Project
│
├── Reports
├── Logs
├── pom.xml
├── testng.xml
│
└── src
    └── test
        ├── java
        │   ├── api.endpoints
        │   ├── api.payload
        │   ├── api.tests
        │   └── api.utilities
        │
        └── resources
            ├── routes.properties
            └── log4j2.xml
```

---

# Step 3 – Create Project Folders

Project Root

```
Reports
Logs
```

Test Source

```
api.endpoints
api.payload
api.tests
api.utilities
```

---

# Step 4 – Routes Class

Create a **Routes** class.

Purpose:

* Store Base URL
* Store API Endpoints

Example

```
Base URL
https://petstore.swagger.io/v2

Create User URL

Get User URL

Update User URL

Delete User URL
```

Keeping URLs in one place makes maintenance easy.

---

# Step 5 – User Endpoint Implementation

Create:

* UserEndPoints.java
* User POJO Class

### User POJO

Contains

* Variables
* Getters
* Setters

The POJO object stores request payload data.

### UserEndPoints

Implement CRUD operations.

* Create User
* Read User
* Update User
* Delete User

Each method internally sends the REST Assured request.

---

# Step 6 – Create Test Classes

Create

```
UserTests.java
```

Responsibilities

* Create Payload
* Call Endpoint Methods
* Validate Response
* Assert Status Codes

---

# Step 7 – Data Driven Testing

Create an Excel file containing user data.

Example

```
UserID
Username
FirstName
LastName
Email
Password
Phone
```

Create utility classes

* ExcelUtility
* DataProviders

The Data Provider reads data from Excel and supplies it to TestNG test methods.

### Pet API Excel Data

The `PetData` worksheet in `TestData/API_Automation_TestData.xlsx` supplies rows to the `PetData` TestNG data provider. Its required headers are `CaseId`, `Category`, `Name`, `PhotoUrl`, `Tag`, and `Status`. `PetDataDrivenTests` creates and retrieves a petPayload for each valid row, asserts the response fields, and deletes the created petPayload after the test.

The petPayload ID is runtime data returned by the API, so it is not stored in Excel. The CRUD suite stores that ID in TestNG `ITestContext` for dependent tests and Store API workflows.

Benefits

* No hardcoded test data
* Easy maintenance
* Multiple data execution

---

# Step 8 – Generate Extent Reports

Create

```
ExtentReportUtility
```

Execute tests using

```
testng.xml
```

Generate rich HTML reports containing

* Passed Tests
* Failed Tests
* Skipped Tests
* Execution Time
* Screenshots (if implemented)

---

# Step 9 – Logging with Log4j2

## Dependencies

Add Log4j2 dependencies in pom.xml.

Create

```
src/test/resources/log4j2.xml
```

Example location

```
src/test/resources/log4j2.xml
```

Also create

```
Logs
```

folder in the project root.

### Configure Logger

Import

```java
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
```

Create Logger

```java
private static final Logger logger =
LogManager.getLogger(UserTests.class);
```

Use logging inside every test.

Example

```java
@Test(priority = 1)
public void testPostUser() {

    logger.info("******** Create User ********");

    Response response =
            UserEndPoints.createUser(userPayload);

    response.then().log().all();

    Assert.assertEquals(response.getStatusCode(), 200);

    logger.info("******** User Created Successfully ********");
}
```

Benefits

* Easy debugging
* Better execution tracking
* Professional execution logs

---

# Step 10 – Externalize URLs Using Properties File

Instead of hardcoding URLs inside the Routes class, move them to a properties file.

Create

```
routes.properties
```

inside

```
src/test/resources
```

Create

```
UserEndPoints2.java
```

Read URLs from

```
routes.properties
```

Create

```
UserTests2.java
```

Execute using

```
testng.xml
```

Benefits

* Environment independent
* Easy URL updates
* Better maintainability

---

# Execution Flow

```
TestNG XML
      │
      ▼
UserTests
      │
      ▼
Data Provider (Optional)
      │
      ▼
Excel Utility
      │
      ▼
Payload (POJO)
      │
      ▼
UserEndPoints
      │
      ▼
Routes / routes.properties
      │
      ▼
REST Assured API Request
      │
      ▼
Response Validation
      │
      ▼
Extent Report + Log4j2 Logs
```

---

# Run Tests in Jenkins

This repository includes a `Jenkinsfile` for a Windows Jenkins agent. The agent must have Java 21 and Maven available on `PATH`, plus the Jenkins Pipeline and Credentials plugins.

1. In Jenkins, add a **Secret text** credential with ID `petstore-api-key` and store the Petstore API key in it.
2. Create a Pipeline job that loads this repository's `Jenkinsfile` from SCM.
3. Run the job. Jenkins injects the credential as `API_KEY`; the Pet endpoint client reads it without printing it in the Maven command.
4. TestNG results and generated Surefire/Extent reports are published or archived after each build.

The pipeline intentionally fails when an assertion fails. Some negative tests currently check the published Swagger contract, and the live sample Petstore API has been observed to behave differently for certain invalid inputs; those failures surface that contract mismatch for review.

---

# Technologies Used

* Java
* Maven
* REST Assured
* TestNG
* Apache POI
* Java Faker
* Extent Reports
* Log4j2
* JSON Schema Validator
* org.json

---

# Features

* Hybrid Framework
* Data-Driven Testing
* Reusable CRUD Methods
* POJO Payload Design
* Externalized API URLs
* Excel Data Provider
* Extent HTML Reports
* Log4j2 Logging
* TestNG Execution
* Maven Build Support
* Easy Maintenance
* Scalable framework

---

# Future Enhancements

* Jenkins CI/CD Integration
* GitHub Actions
* Parallel Execution
* Environment Profiles (QA/UAT/Production)
* Retry Mechanism
* Request & Response Filters
* Allure Reports
* Docker Support
* API Chaining
* Authentication Modules (OAuth2, JWT, Basic Auth)

---

# Author

**Mohammed Sameer**

REST Assured API Automation Framework developed for learning and enterprise-level API automation using Java and REST Assured.
