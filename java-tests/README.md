# ShopMart SVT Java Test Suite

JUnit 5 + Maven test suite for verifying ShopMart business logic, boundary values, and SQLite database integrity.

## Prerequisites
- **JDK 21**
- **Apache Maven 3.9+**

## Running the Tests
```powershell
cd java-tests
mvn test
```

To run only Shahriyar's test suites:
```powershell
mvn "-Dtest=UnitBusinessLogicTest,BoundaryValueTest,DatabaseIntegrityTest" test
```

## Code Coverage
JaCoCo generates an HTML coverage report after `mvn test` at:
`java-tests/target/site/jacoco/index.html`
