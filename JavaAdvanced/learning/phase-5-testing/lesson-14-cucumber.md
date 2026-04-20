# Урок 14: Cucumber — BDD и тесты на человеческом языке

## 🎯 Цель урока
Понять BDD-подход и научиться писать тесты на Gherkin, которые читают и бизнес, и разработчики.

---

## 📚 1. Что такое BDD и зачем Cucumber?

**BDD (Behaviour-Driven Development)** — разработка через поведение. Идея: тесты пишутся на языке, понятном всем: бизнесу, тестировщикам, разработчикам.

**Проблема без BDD:**
- Разработчик написал код, QA написал тест, бизнес не понимает что тестируется
- Требования расходятся с реализацией незаметно
- "Живая документация" — только в голове

**Решение — Cucumber:**
```
Product Owner пишет сценарий на английском (или русском)
                    ↓
QA / Developer подключает шаги к реальному коду
                    ↓
Тест запускается автоматически и проверяет сценарий
```

---

## 📚 2. Gherkin — язык сценариев

```gherkin
# src/test/resources/features/user-login.feature

Feature: Авторизация пользователя
  Чтобы получить доступ к системе
  Как зарегистрированный пользователь
  Я хочу войти с помощью email и пароля

  Background:
    Given существует пользователь "alice@test.com" с паролем "secret123"

  Scenario: Успешный вход
    When я отправляю запрос на вход с email "alice@test.com" и паролем "secret123"
    Then я получаю статус 200
    And в ответе есть поле "token"
    And в ответе поле "name" равно "Alice"

  Scenario: Неверный пароль
    When я отправляю запрос на вход с email "alice@test.com" и паролем "wrongpass"
    Then я получаю статус 401
    And в ответе есть поле "error" со значением "Invalid credentials"

  Scenario Outline: Валидация входных данных
    When я отправляю запрос на вход с email "<email>" и паролем "<password>"
    Then я получаю статус <status>

    Examples:
      | email           | password  | status |
      | ""              | secret123 | 400    |
      | alice@test.com  | ""        | 400    |
      | not-email       | secret123 | 400    |
```

### Ключевые слова Gherkin:
| Слово | Значение |
|-------|----------|
| `Feature` | Описание фичи |
| `Scenario` | Один тестовый сценарий |
| `Background` | Общие шаги для всех сценариев |
| `Scenario Outline` | Шаблон + таблица данных |
| `Given` | Предусловие (состояние системы) |
| `When` | Действие пользователя |
| `Then` | Ожидаемый результат |
| `And` / `But` | Продолжение предыдущего шага |

---

## 📚 3. Подключение Cucumber

```xml
<!-- Maven -->
<dependencies>
    <dependency>
        <groupId>io.cucumber</groupId>
        <artifactId>cucumber-java</artifactId>
        <version>7.14.0</version>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>io.cucumber</groupId>
        <artifactId>cucumber-testng</artifactId>  <!-- или cucumber-junit-platform-engine -->
        <version>7.14.0</version>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>io.cucumber</groupId>
        <artifactId>cucumber-spring</artifactId>
        <version>7.14.0</version>
        <scope>test</scope>
    </dependency>
</dependencies>
```

---

## 📚 4. Step Definitions — реализация шагов

```java
// src/test/java/com/example/steps/UserLoginSteps.java

import io.cucumber.java.en.*;
import static org.assertj.core.api.Assertions.*;

public class UserLoginSteps {

    // Контекст запроса — шарится между шагами через Spring DI
    private final TestContext context;
    private final ApiClient apiClient;
    private final UserRepository userRepo;

    // Cucumber инжектирует зависимости через конструктор (Spring или PicoContainer)
    public UserLoginSteps(TestContext context, ApiClient apiClient, UserRepository userRepo) {
        this.context = context;
        this.apiClient = apiClient;
        this.userRepo = userRepo;
    }

    @Given("существует пользователь {string} с паролем {string}")
    public void createUser(String email, String password) {
        userRepo.save(new User(email, passwordEncoder.encode(password)));
    }

    @When("я отправляю запрос на вход с email {string} и паролем {string}")
    public void sendLoginRequest(String email, String password) {
        LoginRequest req = new LoginRequest(email, password);
        context.setResponse(apiClient.post("/auth/login", req));
    }

    @Then("я получаю статус {int}")
    public void assertStatus(int expectedStatus) {
        assertThat(context.getResponse().statusCode())
            .isEqualTo(expectedStatus);
    }

    @Then("в ответе есть поле {string}")
    public void assertFieldExists(String fieldName) {
        assertThat(context.getResponse().jsonPath().get(fieldName))
            .isNotNull();
    }

    @Then("в ответе поле {string} равно {string}")
    public void assertFieldValue(String fieldName, String expectedValue) {
        String actual = context.getResponse().jsonPath().getString(fieldName);
        assertThat(actual).isEqualTo(expectedValue);
    }

    @Then("в ответе есть поле {string} со значением {string}")
    public void assertFieldWithValue(String fieldName, String value) {
        assertThat(context.getResponse().jsonPath().getString(fieldName))
            .isEqualTo(value);
    }
}
```

---

## 📚 5. Runner — запуск тестов

```java
// src/test/java/com/example/CucumberRunner.java

// Вариант с TestNG:
@CucumberOptions(
    features = "src/test/resources/features",
    glue = "com.example.steps",                    // пакет с Step Definitions
    tags = "@smoke",                               // запускать только с тегом
    plugin = {
        "pretty",                                  // читаемый вывод в консоль
        "html:target/cucumber-reports/report.html",// HTML отчёт
        "json:target/cucumber-reports/report.json",// JSON для CI/CD
        "rerun:target/failed-tests.txt"            // список упавших для повтора
    },
    publish = true                                 // публикует отчёт на cucumber.io
)
public class CucumberRunner extends AbstractTestNGCucumberTests {

    @Override
    @DataProvider(parallel = true)    // параллельный запуск сценариев!
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
```

```java
// Вариант с JUnit 5:
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "com.example.steps")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, value = "pretty, html:target/report.html")
public class CucumberRunner {}
```

---

## 📚 6. Hooks — @Before/@After для Cucumber

```java
public class Hooks {

    private final TestContext context;
    private final DatabaseCleaner dbCleaner;
    private WebDriver driver;

    public Hooks(TestContext context, DatabaseCleaner dbCleaner) {
        this.context = context;
        this.dbCleaner = dbCleaner;
    }

    @Before                     // перед каждым сценарием
    public void setUp(Scenario scenario) {
        System.out.println("▶ Starting: " + scenario.getName());
        context.reset();
    }

    @Before("@ui")              // только для сценариев с тегом @ui
    public void setUpBrowser() {
        driver = new ChromeDriver();
        context.setDriver(driver);
    }

    @After                      // после каждого сценария
    public void tearDown(Scenario scenario) {
        if (scenario.isFailed()) {
            // прикрепить скриншот к отчёту при падении
            if (driver != null) {
                byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
                scenario.attach(screenshot, "image/png", "Failure screenshot");
            }
        }
    }

    @After("@ui")
    public void closeBrowser() {
        if (driver != null) driver.quit();
    }

    @AfterStep              // после каждого шага
    public void afterStep(Scenario scenario) {
        if (scenario.isFailed()) {
            System.err.println("❌ Step failed in: " + scenario.getName());
        }
    }
}
```

---

## 📚 7. Тэги — управление наборами тестов

```gherkin
@smoke @regression
Feature: Авторизация

  @positive
  Scenario: Успешный вход
    ...

  @negative @critical
  Scenario: Неверный пароль
    ...

  @wip @skip
  Scenario: Вход через Google OAuth
    # Ещё не реализовано
    ...
```

```java
// Запуск через Maven:
// mvn test -Dcucumber.filter.tags="@smoke"
// mvn test -Dcucumber.filter.tags="@regression and not @wip"
// mvn test -Dcucumber.filter.tags="@smoke or @critical"

// В @CucumberOptions:
@CucumberOptions(tags = "@smoke and not @wip")
```

---

## 📚 8. Data Tables — сложные данные

```gherkin
Scenario: Создание пользователей из таблицы
  Given следующие пользователи:
    | name    | email              | role  |
    | Alice   | alice@test.com     | ADMIN |
    | Bob     | bob@test.com       | USER  |
    | Charlie | charlie@test.com   | USER  |
  Then в системе должно быть 3 пользователя с ролью USER: 2, с ролью ADMIN: 1
```

```java
@Given("следующие пользователи:")
public void createUsers(DataTable dataTable) {
    // Как список Map:
    List<Map<String, String>> rows = dataTable.asMaps();
    for (Map<String, String> row : rows) {
        userService.create(row.get("name"), row.get("email"), row.get("role"));
    }

    // Как список объектов (автоматический маппинг):
    List<UserData> users = dataTable.asList(UserData.class);
    users.forEach(u -> userService.create(u.name(), u.email(), u.role()));
}
```

---

## 📚 9. Полный пример: E2E тест API

```gherkin
# features/shopping-cart.feature

@regression @api
Feature: Корзина покупок

  Background:
    Given я авторизован как пользователь "buyer@test.com"

  @smoke
  Scenario: Добавить товар в корзину
    Given товар "Laptop" с ценой 999.99 существует в каталоге
    When я добавляю товар "Laptop" в количестве 2 в корзину
    Then в корзине 1 позиция
    And итого к оплате равно 1999.98

  Scenario: Нельзя добавить больше чем есть на складе
    Given товар "Phone" с количеством 3 на складе
    When я пытаюсь добавить товар "Phone" в количестве 5 в корзину
    Then я получаю ошибку "Insufficient stock"
    And корзина пустая
```

---

## ✅ Чек-лист

- [ ] Понимаю BDD и зачем нужна "живая документация"
- [ ] Умею писать Feature/Scenario/Background/Scenario Outline на Gherkin
- [ ] Знаю ключевые слова: Given/When/Then/And/But
- [ ] Умею реализовывать Step Definitions с параметрами {string}, {int}
- [ ] Умею использовать @Before/@After Hooks, в том числе с тегами
- [ ] Знаю как тегировать сценарии и запускать группы через теги
- [ ] Умею работать с DataTable для табличных данных
- [ ] Знаю как настроить Runner (TestNG или JUnit 5)
- [ ] Понимаю как генерировать HTML-отчёты

---

## 🏁 Конец курса!

**Что дальше?**
- 🔐 Spring Security — аутентификация, JWT, OAuth2
- 🐳 Docker + контейнеризация Java-приложений
- 📊 Observability — Prometheus, Grafana, distributed tracing
- ⚡ Reactive programming — Spring WebFlux, Project Reactor
- 🧪 Allure Reports — профессиональные отчёты для Cucumber/TestNG
- 🔄 CI/CD — Jenkins/GitHub Actions + автозапуск тестов

