# REST Assured API Automation Framework

A Java-based API test automation framework for testing the Swagger Petstore User API with REST Assured and TestNG.

## What This Framework Does

This framework demonstrates an approach to API automation that separates:

- API endpoints and HTTP requests
- Test data and payload objects
- Test scenarios and assertions
- Configuration and URL management
- Reports and application logs

It supports reusable CRUD operations, generated test data, Excel-driven test data, Extent HTML reports, and Log4j2 logging.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| REST Assured 5.5.6 | HTTP request creation and response validation |
| TestNG 7.11.0 | Test management and execution |
| Maven | Dependency management and build execution |
| Apache POI | Reading Excel test data |
| Java Faker | Generating unique user data |
| Extent Reports 5.1.2 | HTML test reporting |
| Log4j2 2.24.3 | Console and file logging |
| Jackson/Gson/org.json | JSON support |

## API Under Test

The framework tests the Swagger Petstore User API:

- Swagger: `https://petstore.swagger.io`
- Base URL: `https://petstore.swagger.io/v2`

| Operation | Method | Endpoint |
|---|---|---|
| Create user | POST | `/v2/user` |
| Read user | GET | `/v2/user/{username}` |
| Update user | PUT | `/v2/user/{username}` |
| Delete user | DELETE | `/v2/user/{username}` |

> The Petstore API is a public demo service. Tests should be run responsibly and may depend on the availability of the external service.

## Project Structure

```text
2026_RestAssuredFramework/
├── pom.xml
├── testNg.xml
├── TestData/
│   └── API_Automation_TestData.xlsx
├── Reports/
├── Logs/
└── src/
    └── test/
        ├── java/api/
        │   ├── endPoints/
        │   │   ├── Routes.java
        │   │   ├── UserEndPoints.java
        │   │   └── UserEndPoints2.java
        │   ├── payload/
        │   │   └── User.java
        │   ├── test/
        │   │   ├── UserTests.java
        │   │   ├── UserTests2.java
        │   │   └── DDTests.java
        │   └── utilities/
        │       ├── DataProviders.java
        │       ├── ExcelUtility.java
        │       └── ExtentReportManager.java
        └── resources/
            ├── routes.properties
            └── log4j2.xml
```

## Framework Components

### Endpoint and Route Classes

- `Routes.java` stores URLs as Java constants.
- `UserEndPoints.java` sends CRUD requests using those constants.
- `UserEndPoints2.java` demonstrates configuration through `routes.properties`.
- `ResourceBundle` loads endpoint URLs from `src/test/resources/routes.properties`.

Using `UserEndPoints2` avoids changing Java code when an endpoint URL changes.

### Payload Class

`User.java` is a plain Java object (POJO) that represents the Petstore user payload.

It contains:

- `id`
- `username`
- `firstName`
- `lastName`
- `email`
- `password`
- `phone`
- `userStatus`

REST Assured serializes this object into the JSON request body.

### Test Classes

- `UserTests.java` creates, reads, updates, and deletes a user using Java Faker-generated data and hardcoded routes.
- `UserTests2.java` performs the same CRUD flow using URLs loaded from `routes.properties`. This is the class currently selected in `testNg.xml`.
- `DDTests.java` creates users and deletes them using values supplied by TestNG data providers.

Tests use TestNG priority to control order where dependent operations are required.

### Excel Data-Driven Testing

`ExcelUtility.java` reads `.xlsx` files with Apache POI.

`DataProviders.java` provides two TestNG data providers:

- `Data` — supplies complete user rows to `DDTests.testPostUser`.
- `UserNames` — supplies usernames to `DDTests.testDeleteUserByName`.

The default Excel file is:

```text
TestData/API_Automation_TestData.xlsx
```

It is read from the sheet named `Sheet1`. The first row is treated as a header, and data starts on the second row.

### Reporting

`ExtentReportManager.java` implements TestNG's `ITestListener` interface and:

- Creates a timestamped HTML report
- Records passed, failed, and skipped tests
- Adds environment details
- Saves the report under `Reports/`
- Attempts to open the report after execution

### Logging

`log4j2.xml` configures logging to:

- The IDE or terminal console
- `Logs/Automation.log`

Test classes use Log4j2 to record major actions and execution status.

## Prerequisites

Install:

1. Java JDK 21
2. Apache Maven 3.8 or later
3. An IDE such as IntelliJ IDEA or Eclipse (optional)
4. Internet access for the public Petstore API

Verify the installation:

```powershell
java -version
mvn -version
```

## Setup

Clone the repository and open it in an IDE as a Maven project:

```powershell
git clone https://github.com/Sameer-Programmer/2026_RestAssuredFramework.git
cd 2026_RestAssuredFramework
mvn clean test
```

Alternatively, open `pom.xml` in IntelliJ IDEA and allow Maven to download dependencies.

## Test Execution

### Run the TestNG Suite Through Maven

```powershell
mvn clean test
```

Maven Surefire is configured to use `testNg.xml`.

### Run a TestNG Suite Directly

```powershell
mvn test -Dsurefire.suiteXmlFiles=testNg.xml
```

Or run `testNg.xml` from IntelliJ IDEA or Eclipse using the TestNG runner.

### Run Individual Test Classes

Select and run one test class from:

- `src/test/java/api/test/UserTests.java`
- `src/test/java/api/test/UserTests2.java`
- `src/test/java/api/test/DDTests.java`

To enable or disable classes in the suite, edit `testNg.xml`:

```xml
<class name="api.test.UserTests2" />
```

## Test Execution Flow

```text
TestNG Suite
    |
    v
Test Class
    |
    +--> Java Faker or Excel data
    |
    v
User payload (POJO)
    |
    v
User endpoint class
    |
    +--> Routes.java OR routes.properties
    |
    v
REST Assured sends HTTP request
    |
    v
Petstore API returns HTTP response
    |
    v
TestNG assertions validate status/results
    |
    +--> Extent HTML report
    +--> Log4j2 console and file logs
```

## Changing the Environment or Endpoints

Update `src/test/resources/routes.properties`:

```properties
post_url=https://petstore.swagger.io/v2/user
get_url=https://petstore.swagger.io/v2/user/{username}
update_url=https://petstore.swagger.io/v2/user/{username}
delete_url=https://petstore.swagger.io/v2/user/{username}
```

After changing an URL, rerun the tests. No endpoint-code change is required when using `UserEndPoints2`.

## Generated Outputs

| Output | Location |
|---|---|
| HTML Extent report | `Reports/Test-Report-YYYY.MM.dd.HH.mm.ss.html` |
| Application log | `Logs/Automation.log` |
| Maven build files | `target/` |

## Framework Design Principles

- Separate test logic from endpoint definitions
- Reuse CRUD request methods
- Keep payload structure in a POJO
- Externalize URLs in a properties file
- Separate test data from test code
- Log every major test action
- Generate reusable and human-readable reports
- Use Maven and TestNG for repeatable execution

## Example Maintenance Scenario

For example, if the Petstore User endpoint changes:

1. Update `routes.properties`.
2. Keep the test methods unchanged.
3. Rerun the suite.
4. Review the Extent report and Log4j2 output.

## Known Limitations

- Public API behavior may change or be unavailable.
- CRUD tests depend on username creation and API state.
- The test suite is configured for sequential execution.
- Browser parameters in `testNg.xml` are metadata and do not control browser execution because this is an API framework.
- No authentication configuration is currently included.

## Future Enhancements

- Environment-specific configuration profiles
- Authentication support
- Parallel TestNG execution
- API response schema validation
- API chaining
- Retry and timeout configuration
- CI/CD integration with Jenkins or GitHub Actions
- Better data cleanup for test-created users
- Additional User, Store, and Pet modules

<img width="1536" height="1024" alt="REST Assured API Automation Framework Infographic" src="https://github.com/user-attachments/assets/bdae5a55-0965-4510-b8dc-ebbf4c3e1e46" />

<img width="1536" height="1024" alt="REST Assured Dependencies Infographic" src="https://github.com/user-attachments/assets/85e2d79a-3d9a-4136-85f4-ad94a5f37804" />


## Author

**Mohammed Sameer**
