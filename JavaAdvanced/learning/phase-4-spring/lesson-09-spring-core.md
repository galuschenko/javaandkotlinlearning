# Урок 9: Spring Core — IoC, DI, Beans

## 🎯 Цель урока
Глубоко понять как Spring управляет объектами: создание, настройка, внедрение зависимостей и жизненный цикл бинов.

---

## 📚 1. Dependency Injection — три способа

Spring умеет внедрять зависимости тремя способами. У каждого своя ниша.

### 1.1 Constructor Injection ✅ (рекомендуется)
```java
@Service
public class OrderService {
    private final OrderRepository repo;
    private final EmailService emailService;

    // Spring видит один конструктор — внедряет сам (без @Autowired!)
    public OrderService(OrderRepository repo, EmailService emailService) {
        this.repo = repo;
        this.emailService = emailService;
    }
}
```
**Плюсы:** final-поля, immutability, легко тестировать (просто передай mock в конструктор).

### 1.2 Field Injection ❌ (не рекомендуется)
```java
@Service
public class OrderService {
    @Autowired
    private OrderRepository repo; // плохо — нельзя сделать final, сложно тестировать
}
```
**Почему плохо:** поле private — нельзя подставить mock без рефлексии. Spring-зависимость "невидима" снаружи.

### 1.3 Setter Injection (опционально)
```java
@Service
public class OrderService {
    private NotificationService notificationService;

    @Autowired(required = false) // зависимость опциональна
    public void setNotificationService(NotificationService s) {
        this.notificationService = s;
    }
}
```
Используй только для **опциональных** зависимостей.

---

## 📚 2. @Bean — ручное создание бина

Когда класс не твой (библиотека) — нельзя добавить @Service. Используй @Bean:

```java
@Configuration
public class AppConfig {

    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        return mapper;
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean
    @Primary // если несколько бинов одного типа — этот используется по умолчанию
    public DataSource mainDataSource() {
        HikariDataSource ds = new HikariDataSource();
        ds.setJdbcUrl("jdbc:postgresql://localhost:5432/main");
        return ds;
    }

    @Bean
    @Qualifier("secondary")
    public DataSource secondaryDataSource() {
        HikariDataSource ds = new HikariDataSource();
        ds.setJdbcUrl("jdbc:postgresql://localhost:5432/secondary");
        return ds;
    }
}
```

### Использование @Qualifier:
```java
@Service
public class ReportService {
    private final DataSource dataSource;

    public ReportService(@Qualifier("secondary") DataSource dataSource) {
        this.dataSource = dataSource;
    }
}
```

---

## 📚 3. Scopes — область видимости бина

```java
@Component
@Scope("singleton")   // по умолчанию — один экземпляр на весь контекст
public class CacheService { ... }

@Component
@Scope("prototype")   // новый экземпляр при каждом запросе из контекста
public class EmailBuilder { ... }

@Component
@Scope("request")     // один экземпляр на HTTP-запрос (только в web-приложении)
public class RequestContext { ... }

@Component
@Scope("session")     // один экземпляр на HTTP-сессию пользователя
public class ShoppingCart { ... }
```

> ⚠️ **Ловушка:** если singleton-бин зависит от prototype-бина — prototype создастся **один раз**!
> Используй `ApplicationContext.getBean()` или `@Lookup` для получения нового prototype каждый раз.

---

## 📚 4. Жизненный цикл бина

```
1. Создание (конструктор)
2. Внедрение зависимостей
3. @PostConstruct — инициализация
4. Бин готов к использованию
...работает...
5. @PreDestroy — cleanup перед уничтожением
6. Уничтожение
```

```java
@Service
public class DatabaseConnectionService {
    private Connection connection;

    @PostConstruct
    public void init() {
        // Вызывается ПОСЛЕ внедрения зависимостей
        connection = openConnection();
        System.out.println("Connection opened");
    }

    @PreDestroy
    public void cleanup() {
        // Вызывается при остановке приложения (Ctrl+C, graceful shutdown)
        closeConnection(connection);
        System.out.println("Connection closed");
    }
}
```

---

## 📚 5. @Value и @ConfigurationProperties — конфигурация

```java
@Component
public class PaymentService {

    @Value("${payment.api.url}")           // из application.properties
    private String apiUrl;

    @Value("${payment.timeout:5000}")      // с дефолтным значением
    private int timeout;

    @Value("${payment.currencies:USD,EUR}") // список
    private List<String> currencies;
}
```

### @ConfigurationProperties — для группы настроек (лучший подход):
```java
@ConfigurationProperties(prefix = "payment")
@Component
public class PaymentProperties {
    private String apiUrl;
    private int timeout = 5000;
    private List<String> currencies = List.of("USD");
    // getters/setters или record-стиль (Boot 3+)
    // ...
}
```
```properties
# application.properties
payment.api-url=https://api.payment.com
payment.timeout=3000
payment.currencies=USD,EUR,GBP
```

---

## 📚 6. Profiles — разные бины для разных сред

```java
@Configuration
public class DataSourceConfig {

    @Bean
    @Profile("dev")           // только в dev
    public DataSource h2DataSource() {
        return new EmbeddedDatabaseBuilder()
            .setType(EmbeddedDatabaseType.H2).build();
    }

    @Bean
    @Profile("prod")          // только в prod
    public DataSource prodDataSource() {
        HikariDataSource ds = new HikariDataSource();
        ds.setJdbcUrl(System.getenv("DATABASE_URL"));
        return ds;
    }
}
```
```properties
# application.properties
spring.profiles.active=dev
```

---

## 📚 7. ApplicationContext — сам контейнер

```java
@Component
public class DynamicBeanLoader implements ApplicationContextAware {
    private ApplicationContext context;

    @Override
    public void setApplicationContext(ApplicationContext ctx) {
        this.context = ctx;
    }

    public void doSomething() {
        // Получить бин по типу
        OrderService orderService = context.getBean(OrderService.class);

        // Получить все бины интерфейса
        Map<String, PaymentProcessor> processors =
            context.getBeansOfType(PaymentProcessor.class);

        // Useful для strategy pattern!
        processors.values().forEach(p -> p.process());
    }
}
```

---

## 🎯 Практика

Открой файл `exercises/Exercise09SpringCore.java` и выполни задания!

---

## ✅ Чек-лист

- [ ] Знаю все 3 вида DI и могу объяснить почему constructor injection лучше
- [ ] Умею создавать бины через @Bean в @Configuration классе
- [ ] Понимаю scopes: singleton vs prototype vs request
- [ ] Знаю аннотации жизненного цикла: @PostConstruct / @PreDestroy
- [ ] Умею читать конфиг через @Value и @ConfigurationProperties
- [ ] Знаю как использовать @Profile для разных окружений

---

**Следующий урок:** Spring MVC — REST API, контроллеры, валидация 🌐

