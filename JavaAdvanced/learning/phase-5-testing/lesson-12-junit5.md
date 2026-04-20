# Урок 12: JUnit 5 — современное тестирование в Java

## 🎯 Цель урока
Освоить JUnit 5 на уровне Senior: не просто "написать тест", а написать правильный тест.

---

## 📚 1. Архитектура JUnit 5

JUnit 5 состоит из трёх модулей:

```
JUnit Platform  — запускает тесты (интеграция с IDE, Maven, Gradle)
JUnit Jupiter   — новый API для написания тестов (@Test, @BeforeEach, ...)
JUnit Vintage   — поддержка JUnit 4 и 3
```

```xml
<!-- Maven -->
<dependency>
    <groupId>org.junit.jupiter</groupId>
    <artifactId>junit-jupiter</artifactId>
    <version>5.10.1</version>
    <scope>test</scope>
</dependency>
```

---

## 📚 2. Базовые аннотации

```java
class UserServiceTest {

    UserRepository mockRepo;
    UserService userService;

    @BeforeAll   // один раз перед ВСЕМИ тестами класса (static!)
    static void setUpClass() {
        System.out.println("Start test suite");
    }

    @AfterAll    // один раз после ВСЕХ тестов класса (static!)
    static void tearDownClass() {
        System.out.println("End test suite");
    }

    @BeforeEach  // перед КАЖДЫМ тестом
    void setUp() {
        mockRepo = mock(UserRepository.class);
        userService = new UserService(mockRepo);
    }

    @AfterEach   // после КАЖДОГО теста
    void tearDown() {
        // очистка, если нужна
    }

    @Test
    void shouldCreateUser_whenValidRequest() {
        // тест
    }

    @Test
    @Disabled("Пока не реализовано — TODO: починить в Sprint 5")
    void shouldDoSomething() { ... }

    @Test
    @Tag("integration")   // для запуска отдельных групп: mvn test -Dgroups=integration
    void integrationTest() { ... }
}
```

---

## 📚 3. Assertions — правильные проверки

```java
import static org.junit.jupiter.api.Assertions.*;

@Test
void assertionsShowcase() {
    // Базовые
    assertEquals(42, result);
    assertNotEquals(0, result);
    assertTrue(list.isEmpty());
    assertFalse(user.isBlocked());
    assertNull(optionalValue.orElse(null));
    assertNotNull(createdUser);

    // Объект целиком
    assertEquals(expectedUser, actualUser);  // нужен .equals()!

    // Коллекции
    assertIterableEquals(List.of(1, 2, 3), actualList);

    // Исключения
    UserNotFoundException ex = assertThrows(
        UserNotFoundException.class,
        () -> userService.findById(-1L)
    );
    assertEquals("User not found: -1", ex.getMessage());

    // Группировка — все проверки выполнятся, даже если первая упадёт
    assertAll("user fields",
        () -> assertEquals("Alice", user.getName()),
        () -> assertEquals("alice@example.com", user.getEmail()),
        () -> assertTrue(user.isActive())
    );

    // Таймаут
    assertTimeout(Duration.ofSeconds(1), () -> {
        someSlowOperation(); // должна выполниться за 1 сек
    });
}
```

---

## 📚 4. Параметризованные тесты

```java
// Один тест — много данных. Убирает копипасту!
@ParameterizedTest
@ValueSource(strings = {"alice@mail.com", "bob+tag@example.org", "test123@domain.co.uk"})
void shouldAcceptValidEmails(String email) {
    assertTrue(validator.isValidEmail(email));
}

@ParameterizedTest
@ValueSource(strings = {"not-an-email", "@missing-user.com", "missing-at-sign"})
void shouldRejectInvalidEmails(String email) {
    assertFalse(validator.isValidEmail(email));
}

// Несколько параметров через @CsvSource
@ParameterizedTest
@CsvSource({
    "Alice, 25, ACTIVE",
    "Bob, 17, BLOCKED",
    "Charlie, 0, BLOCKED"
})
void shouldDetermineUserStatus(String name, int age, UserStatus expectedStatus) {
    User user = new User(name, age);
    assertEquals(expectedStatus, user.computeStatus());
}

// Из файла CSV:
@ParameterizedTest
@CsvFileSource(resources = "/test-data/user-statuses.csv", numLinesToSkip = 1)
void shouldDetermineStatus(String name, int age, String status) { ... }

// Из enum:
@ParameterizedTest
@EnumSource(value = UserStatus.class, names = {"ACTIVE", "PENDING"})
void shouldBeEligibleForNotification(UserStatus status) {
    assertTrue(notificationService.isEligible(status));
}

// Из метода — самый мощный:
@ParameterizedTest
@MethodSource("provideInvalidRequests")
void shouldRejectInvalidRequests(CreateUserRequest request, String expectedError) {
    ValidationException ex = assertThrows(ValidationException.class,
        () -> userService.create(request));
    assertTrue(ex.getMessage().contains(expectedError));
}

static Stream<Arguments> provideInvalidRequests() {
    return Stream.of(
        Arguments.of(new CreateUserRequest(null, "mail@test.com"), "name"),
        Arguments.of(new CreateUserRequest("Alice", "not-email"), "email"),
        Arguments.of(new CreateUserRequest("", "mail@test.com"), "name")
    );
}
```

---

## 📚 5. Mockito — мокирование зависимостей

```java
// Подключение:
// testImplementation 'org.mockito:mockito-junit-jupiter:5.7.0'

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    OrderRepository orderRepo;

    @Mock
    EmailService emailService;

    @InjectMocks           // Spring сам заинжектирует моки через конструктор
    OrderService orderService;

    @Test
    void shouldCreateOrder_andSendEmail() {
        // Arrange — настраиваем поведение моков
        User user = new User(1L, "Alice");
        Product product = new Product(1L, "Laptop", BigDecimal.valueOf(999));
        when(userRepo.findById(1L)).thenReturn(Optional.of(user));
        when(productRepo.findById(1L)).thenReturn(Optional.of(product));
        when(orderRepo.save(any(Order.class))).thenAnswer(inv -> {
            Order o = inv.getArgument(0);
            o.setId(42L);
            return o;
        });

        // Act
        OrderDto result = orderService.createOrder(1L, 1L, 2);

        // Assert
        assertNotNull(result);
        assertEquals(42L, result.id());

        // Verify — проверяем что методы БЫЛИ вызваны
        verify(emailService, times(1)).sendOrderConfirmation(eq(user), any(Order.class));
        verify(orderRepo).save(any(Order.class));

        // Проверяем что метод НЕ был вызван
        verify(emailService, never()).sendCancellationEmail(any());
    }

    @Test
    void shouldThrowException_whenProductOutOfStock() {
        Product product = new Product(1L, "Laptop", BigDecimal.valueOf(999));
        product.setStock(1);
        when(productRepo.findById(1L)).thenReturn(Optional.of(product));

        assertThrows(InsufficientStockException.class,
            () -> orderService.createOrder(1L, 1L, 5));  // хотим 5, есть только 1

        verify(orderRepo, never()).save(any());  // заказ не должен был сохраниться!
    }
}
```

---

## 📚 6. @SpringBootTest — интеграционные тесты

```java
@SpringBootTest                          // поднимает весь контекст Spring
@AutoConfigureMockMvc                    // создаёт MockMvc для тестирования контроллеров
@TestPropertySource(locations = "classpath:application-test.properties")
class UserControllerIntegrationTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    UserRepository userRepo;

    @BeforeEach
    void setUp() {
        userRepo.deleteAll();  // чистая БД перед каждым тестом
    }

    @Test
    void shouldCreateUser_andReturn201() throws Exception {
        CreateUserRequest request = new CreateUserRequest("Alice", "alice@test.com", 25);

        mockMvc.perform(
            post("/api/v1/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.name").value("Alice"))
        .andExpect(jsonPath("$.email").value("alice@test.com"))
        .andExpect(jsonPath("$.id").isNumber());
    }

    @Test
    void shouldReturn400_whenEmailIsInvalid() throws Exception {
        CreateUserRequest request = new CreateUserRequest("Alice", "not-email", 25);

        mockMvc.perform(post("/api/v1/users")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }
}
```

---

## 📚 7. @DataJpaTest — тесты репозитория

```java
@DataJpaTest              // только JPA слой, H2 in-memory DB
@AutoConfigureTestDatabase(replace = NONE)  // использовать реальную БД из конфига
class UserRepositoryTest {

    @Autowired
    UserRepository userRepo;

    @Test
    void shouldFindUserByEmail() {
        // Arrange
        User user = new User("Alice", "alice@test.com", "hash");
        userRepo.save(user);

        // Act
        Optional<User> found = userRepo.findByEmail("alice@test.com");

        // Assert
        assertTrue(found.isPresent());
        assertEquals("Alice", found.get().getFirstName());
    }

    @Test
    void shouldReturnEmpty_whenEmailNotFound() {
        Optional<User> found = userRepo.findByEmail("nobody@test.com");
        assertTrue(found.isEmpty());
    }
}
```

---

## 📚 8. Best Practices и структура теста

```java
// ✅ Структура: Arrange — Act — Assert (AAA)
@Test
void shouldCalculateDiscount_forPremiumUser() {
    // Arrange (подготовка)
    User premiumUser = User.builder().status(PREMIUM).build();
    Order order = Order.builder().totalAmount(BigDecimal.valueOf(100)).build();

    // Act (действие)
    BigDecimal finalPrice = discountService.apply(premiumUser, order);

    // Assert (проверка)
    assertEquals(BigDecimal.valueOf(80), finalPrice); // 20% скидка
}

// ✅ Название теста — что тестируем и при каком условии
// shouldDo_WhenCondition  или  methodName_scenario_expectedResult
// НЕ: test1(), testUser(), checkSomething()
// ДА:  shouldReturnDiscount_whenUserIsPremium()

// ✅ Один тест = одна причина провала
// ❌ Плохо: testUser() проверяет создание, валидацию, удаление — всё в одном
// ✅ Хорошо: три отдельных теста

// ✅ Не используй бизнес-логику в тестах:
// ❌ assertEquals(price * 0.8, finalPrice)  — если алгоритм неверный, тест тоже неверный
// ✅ assertEquals(BigDecimal.valueOf(80), finalPrice)

// ✅ Изоляция: тесты не зависят от порядка выполнения и от других тестов
```

---

## ✅ Чек-лист

- [ ] Знаю аннотации жизненного цикла: @BeforeEach, @AfterEach, @BeforeAll, @AfterAll
- [ ] Умею использовать assertAll() для группировки проверок
- [ ] Умею писать параметризованные тесты (@ParameterizedTest + @MethodSource)
- [ ] Умею мокировать зависимости через Mockito: @Mock, @InjectMocks, when/thenReturn
- [ ] Умею проверять вызовы через verify()
- [ ] Знаю разницу между unit-тестами и @SpringBootTest интеграционными
- [ ] Следую AAA паттерну (Arrange-Act-Assert)

---

**Следующий урок:** TestNG — альтернатива JUnit 🧬

