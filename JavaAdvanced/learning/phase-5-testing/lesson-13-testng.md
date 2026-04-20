# Урок 13: TestNG — тестирование для реального мира

## 🎯 Цель урока
Понять TestNG изнутри: что делает его незаменимым в enterprise и QA-автоматизации, где JUnit5 не справляется.

---

## 📚 1. Зачем TestNG если есть JUnit 5?

TestNG создан **Седриком Ростом** в 2004 году как ответ на ограничения JUnit 3.  
Оба фреймворка сейчас очень мощные, но у TestNG есть уникальные возможности:

| Фича | JUnit 5 | TestNG |
|------|---------|--------|
| Параметризованные тесты | ✅ | ✅ |
| Группировка тестов | ✅ (tags) | ✅ (groups) — более гибко |
| Зависимости между тестами | ❌ | ✅ (dependsOnMethods) |
| Data Providers | ✅ | ✅ — более мощно |
| Параллельное выполнение | ✅ | ✅ — из коробки, детально |
| Повторный запуск упавших | ❌ | ✅ (IRetryAnalyzer) |
| Отчёты HTML из коробки | ❌ | ✅ |
| testng.xml (оркестрация) | ❌ | ✅ |

**Когда выбирать TestNG:**
- QA-автоматизация с Selenium/Playwright
- Много тестов с параллельным запуском
- Нужны зависимости между тестами
- Нужны красивые отчёты без дополнительных инструментов

---

## 📚 2. Зависимость и базовая структура

```xml
<!-- Maven -->
<dependency>
    <groupId>org.testng</groupId>
    <artifactId>testng</artifactId>
    <version>7.8.0</version>
    <scope>test</scope>
</dependency>
```

```java
import org.testng.annotations.*;
import static org.testng.Assert.*;

public class UserServiceTest {

    UserService userService;

    @BeforeSuite   // раз для всего suite (все классы)
    public void setUpSuite() { System.out.println("Suite started"); }

    @AfterSuite
    public void tearDownSuite() { System.out.println("Suite finished"); }

    @BeforeClass   // раз перед всеми тестами ЭТОГО класса
    public void setUpClass() { System.out.println("Class started"); }

    @AfterClass
    public void tearDownClass() { }

    @BeforeMethod  // перед каждым тестом (аналог @BeforeEach в JUnit)
    public void setUp() {
        userService = new UserService(new MockUserRepo());
    }

    @AfterMethod   // после каждого теста
    public void tearDown() { }

    @Test
    public void shouldCreateUser() {
        User user = userService.create("Alice", "alice@test.com");
        assertNotNull(user.getId());
        assertEquals(user.getName(), "Alice");
    }
}
```

> ⚠️ Порядок жизненного цикла: **Suite → Class → Method**

---

## 📚 3. Groups — умная группировка тестов

```java
public class ApiTest {

    @Test(groups = {"smoke", "regression"})
    public void testLogin() { ... }

    @Test(groups = {"regression"})
    public void testUserCreation() { ... }

    @Test(groups = {"slow", "regression"})
    public void testBulkImport() { ... }

    @Test(groups = {"smoke"})
    public void testHealthCheck() { ... }
}
```

```xml
<!-- testng.xml — запускаем только smoke тесты -->
<suite name="Smoke Suite">
    <test name="Smoke Tests">
        <groups>
            <run>
                <include name="smoke"/>
                <exclude name="slow"/>    <!-- медленные исключаем -->
            </run>
        </groups>
        <classes>
            <class name="com.example.ApiTest"/>
        </classes>
    </test>
</suite>
```

---

## 📚 4. @DataProvider — параметризованные тесты на максималках

```java
@DataProvider(name = "validEmails", parallel = true)  // parallel = параллельно!
public Object[][] provideValidEmails() {
    return new Object[][] {
        {"alice@example.com", true},
        {"bob+tag@mail.org",  true},
        {"bad-email",         false},
        {"@missing.com",      false},
        {"missing@",          false}
    };
}

@Test(dataProvider = "validEmails")
public void shouldValidateEmail(String email, boolean expected) {
    assertEquals(validator.isValid(email), expected);
}

// DataProvider из другого класса:
@Test(dataProvider = "users", dataProviderClass = TestData.class)
public void testWithExternalData(User user, String expectedStatus) { ... }

// DataProvider с Iterator — для больших наборов данных (ленивая загрузка):
@DataProvider(name = "bulkData")
public Iterator<Object[]> provideBulkData() {
    return csvReader.read("/test-data/users.csv")
        .map(row -> new Object[]{row.get("name"), row.get("email")})
        .iterator();
}
```

---

## 📚 5. dependsOnMethods — зависимости между тестами

```java
// Реальный сценарий: E2E тест на REST API
public class UserApiFlowTest {

    String createdUserId;
    String authToken;

    @Test(groups = "auth")
    public void shouldLogin() {
        authToken = apiClient.login("admin", "password");
        assertNotNull(authToken);
    }

    @Test(dependsOnMethods = "shouldLogin", groups = "crud")
    public void shouldCreateUser() {
        createdUserId = apiClient.createUser(authToken, new CreateUserRequest("Alice"));
        assertNotNull(createdUserId);
    }

    @Test(dependsOnMethods = "shouldCreateUser")
    public void shouldGetCreatedUser() {
        User user = apiClient.getUser(authToken, createdUserId);
        assertEquals(user.getName(), "Alice");
    }

    @Test(dependsOnMethods = "shouldGetCreatedUser")
    public void shouldUpdateUser() {
        apiClient.updateUser(authToken, createdUserId, new UpdateUserRequest("Alice Smith"));
        User updated = apiClient.getUser(authToken, createdUserId);
        assertEquals(updated.getName(), "Alice Smith");
    }

    @Test(dependsOnMethods = "shouldCreateUser", alwaysRun = true)  // запустить даже если предыдущий упал
    public void shouldCleanUp() {
        if (createdUserId != null) {
            apiClient.deleteUser(authToken, createdUserId);
        }
    }
}
```

> ⚠️ Используй зависимости осторожно — они создают порядок выполнения.  
> Для unit-тестов это антипаттерн. Хорошо для E2E/API-тестов.

---

## 📚 6. Параллельное выполнение

```xml
<!-- testng.xml — параллельный запуск -->
<suite name="Parallel Suite" parallel="methods" thread-count="5">
    <!-- parallel="methods"  — параллельно каждый @Test метод -->
    <!-- parallel="classes"  — параллельно каждый класс -->
    <!-- parallel="tests"    — параллельно каждый <test> блок -->

    <test name="API Tests">
        <classes>
            <class name="com.example.UserApiTest"/>
            <class name="com.example.ProductApiTest"/>
            <class name="com.example.OrderApiTest"/>
        </classes>
    </test>
</suite>
```

```java
// При параллельном запуске — ThreadLocal для изоляции данных:
public class BaseTest {
    private static final ThreadLocal<WebDriver> driverHolder = new ThreadLocal<>();

    @BeforeMethod
    public void setUp() {
        driverHolder.set(new ChromeDriver());
    }

    @AfterMethod
    public void tearDown() {
        driverHolder.get().quit();
        driverHolder.remove();
    }

    protected WebDriver getDriver() {
        return driverHolder.get();
    }
}
```

---

## 📚 7. IRetryAnalyzer — повтор упавших тестов

```java
// Реализация анализатора:
public class RetryAnalyzer implements IRetryAnalyzer {
    private int retryCount = 0;
    private static final int MAX_RETRIES = 2;

    @Override
    public boolean retry(ITestResult result) {
        if (retryCount < MAX_RETRIES) {
            retryCount++;
            System.out.println("Retrying test: " + result.getName() +
                               " (attempt " + retryCount + "/" + MAX_RETRIES + ")");
            return true;  // повторить тест
        }
        return false;  // не повторять — помечается как FAILED
    }
}

// Применение к тесту:
@Test(retryAnalyzer = RetryAnalyzer.class)
public void shouldLoadHomePage() {
    driver.get("https://example.com");
    assertTrue(driver.getTitle().contains("Example"));
}

// Применение ко всем тестам через Listener:
public class RetryListener implements IAnnotationTransformer {
    @Override
    public void transform(ITestAnnotation annotation, ...) {
        annotation.setRetryAnalyzer(RetryAnalyzer.class);
    }
}
```

---

## 📚 8. Listeners — расширение поведения

```java
// Кастомный Reporter:
public class CustomReporter implements ITestListener {

    @Override
    public void onTestStart(ITestResult result) {
        System.out.println("▶ " + result.getMethod().getMethodName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        System.out.println("✅ PASSED: " + result.getMethod().getMethodName()
            + " (" + (result.getEndMillis() - result.getStartMillis()) + "ms)");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        System.err.println("❌ FAILED: " + result.getMethod().getMethodName());
        System.err.println("   Error: " + result.getThrowable().getMessage());
        // здесь можно: сделать скриншот, залогировать в Jira, Slack-уведомление
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        System.out.println("⏭ SKIPPED: " + result.getMethod().getMethodName());
    }
}
```

```xml
<!-- Подключение listener в testng.xml -->
<suite name="My Suite">
    <listeners>
        <listener class-name="com.example.CustomReporter"/>
        <listener class-name="com.example.RetryListener"/>
    </listeners>
    ...
</suite>
```

---

## 📚 9. SoftAssertions — не останавливаться при первой ошибке

```java
@Test
public void shouldValidateUserProfile() {
    User user = userService.getProfile(1L);

    SoftAssert softAssert = new SoftAssert();

    softAssert.assertEquals(user.getName(), "Alice", "Name mismatch");
    softAssert.assertEquals(user.getEmail(), "alice@test.com", "Email mismatch");
    softAssert.assertTrue(user.isActive(), "User should be active");
    softAssert.assertNotNull(user.getCreatedAt(), "CreatedAt should not be null");

    softAssert.assertAll();  // ← ВСЕ ошибки выводятся разом!
    // Без SoftAssert: тест остановится на первой неудаче
    // С SoftAssert: выполнятся все проверки, потом покажет все ошибки
}
```

---

## ✅ Чек-лист

- [ ] Понимаю жизненный цикл: Suite → Class → Method
- [ ] Умею группировать тесты через groups и запускать через testng.xml
- [ ] Умею использовать @DataProvider для параметризации
- [ ] Понимаю dependsOnMethods и когда его применять (E2E да, unit нет)
- [ ] Умею настроить параллельное выполнение через testng.xml
- [ ] Знаю IRetryAnalyzer — когда и зачем повторять тесты
- [ ] Умею создавать Listeners для кастомной логики (скриншоты, логи)
- [ ] Знаю SoftAssert — когда нужно проверить всё и увидеть все ошибки

---

**Следующий урок:** Cucumber — BDD тестирование на человеческом языке 🥒

