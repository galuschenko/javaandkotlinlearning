# Урок 8: Spring — что это и зачем?

## 🎯 Цель урока
Понять что такое Spring, почему он стал стандартом де-факто в Java-мире, и как выглядит его экосистема.

---

## 📚 1. Жизнь ДО Spring — почему он вообще появился

Посмотри на типичный Java HTTP-сервер без фреймворка. Хочешь обработать GET `/orders`?

```java
// Без Spring — ручной HTTP-сервер
public class OrderServlet extends HttpServlet {

    // Зависимости создаются вручную — жёсткая связанность
    private final OrderRepository repo     = new MySqlOrderRepository(
            "jdbc:mysql://localhost/db", "user", "pass"  // строки прямо в коде!
    );
    private final EmailService emailSvc    = new SmtpEmailService("smtp.gmail.com", 587);
    private final PaymentService paymentSvc = new StripePaymentService("sk_live_...");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        // Парсим параметры вручную
        String userIdStr = req.getParameter("userId");
        if (userIdStr == null || userIdStr.isBlank()) {
            resp.sendError(400, "userId required");
            return;
        }
        long userId = Long.parseLong(userIdStr); // NumberFormatException никто не поймает?

        List<Order> orders = repo.findByUserId(userId);

        // Сериализуем в JSON вручную — или тянем библиотеку Jackson отдельно
        String json = "[" + orders.stream()
            .map(o -> "{\"id\":" + o.getId() + ",\"total\":" + o.getTotal() + "}")
            .collect(Collectors.joining(",")) + "]";

        resp.setContentType("application/json");
        resp.getWriter().write(json);
    }
}
```

И это только ОДИН эндпоинт. Плюс нужно:
- Зарегистрировать сервлет в `web.xml` (100 строк XML)
- Настроить пул соединений к БД
- Развернуть на отдельном Tomcat
- Повторить это для каждого эндпоинта

**Результат:** тысячи строк инфраструктурного кода, который не связан с бизнес-логикой.

**Spring берёт всё это на себя.** Ты пишешь только бизнес-логику.

---

## 📚 2. Что такое Spring и IoC — по-настоящему

Spring — это **экосистема фреймворков** для Java. В основе лежит **IoC-контейнер** (Inversion of Control — инверсия управления).

### Ключевая идея: кто создаёт объекты?

**Без Spring** — ты сам:
```java
public class OrderService {
    // ❌ OrderService создаёт свои зависимости — он ЗНАЕТ о MySql и Smtp
    private OrderRepository repo  = new MySqlOrderRepository("jdbc:...", "user", "pass");
    private EmailService    email = new SmtpEmailService("smtp.gmail.com", 587);
}
```

**Проблема**: хочешь протестировать `OrderService`? Он запустит реальный MySQL.
Хочешь сменить хранилище? Меняй `OrderService`.

**Со Spring** — контейнер управляет объектами:
```java
@Service  // "Я бин Spring, создай меня пожалуйста"
public class OrderService {
    private final OrderRepository repo;  // Spring сам это создаст и передаст
    private final EmailService    email;

    // Spring вызывает этот конструктор и передаёт нужные объекты
    public OrderService(OrderRepository repo, EmailService email) {
        this.repo  = repo;
        this.email = email;
    }
}

@Repository  // Spring создаст это и предложит всем, кто нуждается в OrderRepository
public class MySqlOrderRepository implements OrderRepository { ... }
```

`OrderService` больше не знает, что именно он получает — MySQL или что-то другое.
Для теста Spring просто передаст `FakeOrderRepository`.

### Аналогия 🏭
Ты не знаешь, откуда берётся электричество в розетке. Ты просто втыкаешь вилку. Spring — это электросеть для объектов. Ты описываешь что тебе нужно (`@Autowired`, конструктор), сеть сама соединяет.

---

## 📚 3. Что происходит под капотом при запуске Spring Boot?

Когда ты вызываешь `SpringApplication.run(Application.class, args)`, происходит следующее:

```
1. SpringApplication создаёт ApplicationContext (контейнер)
       ↓
2. @ComponentScan сканирует все классы в пакете Application и ниже
       ↓
3. Находит все @Component / @Service / @Repository / @Controller / @Bean
       ↓
4. Строит граф зависимостей: кому что нужно?
   OrderService нужен OrderRepository
   OrderRepository нужен DataSource
   DataSource берётся из application.properties
       ↓
5. Создаёт объекты в правильном порядке (сначала зависимости):
   DataSource → OrderRepository → OrderService
       ↓
6. Внедряет зависимости (DI — Dependency Injection):
   передаёт OrderRepository в конструктор OrderService
       ↓
7. Auto-configuration: видит spring-boot-starter-web в classpath?
   → Запускает встроенный Tomcat на порту 8080
   → Регистрирует все @RequestMapping автоматически
       ↓
8. Приложение готово принимать запросы 🚀
```

Весь этот процесс занимает ~1-3 секунды. Без Spring ты писал бы это сам неделями.

---

## 📚 4. Жизнь С Spring — тот же эндпоинт

---

```java
// С Spring — тот же GET /orders
@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) { // Spring внедрит автоматически
        this.orderService = orderService;
    }

    @GetMapping
    public List<OrderDto> getOrders(@RequestParam long userId) {
        // @RequestParam — Spring сам распарсит параметр и вернёт 400 при ошибке
        return orderService.findByUser(userId);
        // List<OrderDto> → Spring сам сериализует в JSON через Jackson
    }
}

@Service
public class OrderService {
    private final OrderRepository repo;
    public OrderService(OrderRepository repo) { this.repo = repo; }

    public List<OrderDto> findByUser(long userId) {
        return repo.findByUserId(userId).stream()
            .map(OrderDto::fromEntity)
            .toList();
    }
}
```

**Итог**: 0 XML, 0 ручного парсинга, 0 JSON-сериализации вручную. Spring всё сделал.

---

## 📚 5. Экосистема Spring

```
Spring Boot          ← точка входа, автоконфигурация, запуск приложения
│
├── Spring Framework ← ядро: IoC/DI контейнер, AOP
│
├── Spring MVC       ← веб-слой, REST API, контроллеры
│
├── Spring Data      ← работа с БД (JPA, MongoDB, Redis, ...)
│
├── Spring Security  ← аутентификация, авторизация
│
├── Spring Cloud     ← микросервисы, service discovery, config server
│
└── Spring Batch     ← пакетная обработка данных
```

### Spring Boot — почему это важно отдельно?

До Spring Boot настройка Spring-приложения занимала дни: сотни строк XML-конфигурации, ручная настройка сервера, зависимостей, логирования...

Spring Boot сделал это **за 5 минут**:
- 🚀 **Auto-configuration** — видит MySQL в classpath → сам настраивает datasource
- 📦 **Starter-зависимости** — `spring-boot-starter-web` включает всё нужное для REST
- 🖥️ **Встроенный сервер** — Tomcat или Jetty внутри JAR-файла
- ⚡ **Convention over Configuration** — работает из коробки, настраиваешь только отличия

---

## 📚 6. Твоё первое Spring Boot приложение

### build.gradle (или pom.xml):
```groovy
// Gradle
plugins {
    id 'org.springframework.boot' version '3.2.0'
    id 'io.spring.dependency-management' version '1.1.4'
    id 'java'
}

dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-web'
    implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
    runtimeOnly 'com.h2database:h2'  // встроенная БД для разработки
    testImplementation 'org.springframework.boot:spring-boot-starter-test'
}
```

### Точка входа:
```java
@SpringBootApplication  // 3 аннотации в одной: @Configuration + @EnableAutoConfiguration + @ComponentScan
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
        // Запускает Tomcat на порту 8080. Всё!
    }
}
```

### REST-контроллер (буквально всё приложение):
```java
@RestController
@RequestMapping("/api/hello")
public class HelloController {

    @GetMapping
    public String hello() {
        return "Hello, Spring!";
    }

    @GetMapping("/{name}")
    public Map<String, String> greet(@PathVariable String name) {
        return Map.of("message", "Hello, " + name + "!");
    }
}
```

Запускаешь → `http://localhost:8080/api/hello` → `"Hello, Spring!"` 🎉

---

## 📚 7. application.properties — конфигурация

```properties
# src/main/resources/application.properties

# Сервер
server.port=8080
server.servlet.context-path=/api

# База данных
spring.datasource.url=jdbc:postgresql://localhost:5432/mydb
spring.datasource.username=postgres
spring.datasource.password=secret
spring.jpa.hibernate.ddl-auto=update

# Логирование
logging.level.com.myapp=DEBUG
logging.level.org.springframework=WARN

# Профили
spring.profiles.active=dev
```

### Профили — разные конфиги для разных сред:
```
application.properties          # общие настройки
application-dev.properties      # переопределения для разработки
application-prod.properties     # для продакшена
application-test.properties     # для тестов
```

---

## 📚 8. Как Spring находит твои классы? — Component Scanning

```java
// Аннотации, которые Spring подхватит автоматически:

@Component       // универсальный Spring-компонент
@Service         // сервисный слой (бизнес-логика) — то же что @Component, но семантически понятнее
@Repository      // слой данных (репозиторий) — добавляет обработку исключений БД
@Controller      // веб-контроллер (MVC)
@RestController  // REST API контроллер (@Controller + @ResponseBody)
@Configuration   // класс с настройками (@Bean методы)
```

Spring Boot сканирует все классы в пакете твоей точки входа (`Application.class`) и ниже. Всё что помечено этими аннотациями — становится **Spring Bean** и управляется контейнером.

---

## 📚 9. Что изучим дальше в Spring?

| Урок | Тема |
|------|------|
| Урок 9 | Spring Core: IoC, DI, жизненный цикл бинов |
| Урок 10 | Spring MVC: REST API, контроллеры, валидация |
| Урок 11 | Spring Data JPA: репозитории, запросы, транзакции |

---

## 🔗 Spring и SOLID — связь

Spring — это не магия. Это **прикладная реализация SOLID**:

| SOLID | Как Spring это реализует |
|-------|--------------------------|
| **S** — SRP | Каждый `@Service`, `@Repository`, `@Controller` делает одно |
| **O** — OCP | Новый `@Service` добавляется, не меняя существующего кода |
| **L** — LSP | Spring подставляет нужную реализацию интерфейса автоматически |
| **I** — ISP | Маленькие репозитории (`findByX`, `save`) вместо одного "толстого" |
| **D** — DIP | `@Autowired` / конструктор-инжекция — это DIP в действии |

Когда ты пишешь `@Service public class OrderService { ... }` и передаёшь `OrderRepository` через конструктор — **ты уже применяешь DIP**. Spring просто автоматизирует создание и связывание.

---

## ✅ Чек-лист

- [ ] Могу объяснить зачем Spring нужен (конкретно, с примером до/после)
- [ ] Понимаю что такое IoC и DI — в чём разница?
- [ ] Знаю что происходит при запуске `SpringApplication.run()` (8 шагов)
- [ ] Знаю разницу между Spring Framework и Spring Boot
- [ ] Понимаю что делает `@SpringBootApplication` (3 аннотации в одной)
- [ ] Знаю основные аннотации: @Service, @Repository, @Controller, @Configuration
- [ ] Понимаю зачем нужны профили (dev / prod / test)
- [ ] Вижу связь между DIP (SOLID) и `@Autowired`

---

**Следующий урок:** Spring Core — IoC, DI, Beans и жизненный цикл 🫘

