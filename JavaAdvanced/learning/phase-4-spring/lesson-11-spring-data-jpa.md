# Урок 11: Spring Data JPA — работа с базой данных

## 🎯 Цель урока
Научиться работать с базой данных через JPA: сущности, репозитории, запросы, транзакции.

---

## 📚 1. JPA — что это такое?

**JPA (Jakarta Persistence API)** — стандарт для ORM (Object-Relational Mapping) в Java.  
**Hibernate** — самая популярная реализация JPA.  
**Spring Data JPA** — Spring-обёртка над JPA, убирает 90% boilerplate-кода.

```
Твой Java-объект (Entity)  ←→  JPA/Hibernate  ←→  SQL  ←→  Database
```

---

## 📚 2. Entity — Java-класс ↔ таблица в БД

```java
@Entity
@Table(name = "users")           // имя таблицы (по умолчанию = имя класса)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)  // AUTO_INCREMENT
    private Long id;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)   // хранить как "ACTIVE", не 0/1
    private UserStatus status;

    @CreationTimestamp             // автоматически при INSERT
    private LocalDateTime createdAt;

    @UpdateTimestamp               // автоматически при UPDATE
    private LocalDateTime updatedAt;

    // JPA требует конструктор без аргументов
    protected User() {}

    public User(String firstName, String email, String passwordHash) {
        this.firstName = firstName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.status = UserStatus.ACTIVE;
    }

    // getters...
}

enum UserStatus { ACTIVE, BLOCKED, DELETED }
```

---

## 📚 3. Связи между сущностями

```java
// Один ко многим: Пользователь → Заказы
@Entity
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Order> orders = new ArrayList<>();
}

@Entity
@Table(name = "orders")
public class Order {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)   // LAZY — не загружать User сразу!
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false)
    private BigDecimal totalAmount;
}

// Многие ко многим: Продукт ↔ Тег
@Entity
public class Product {
    @ManyToMany
    @JoinTable(
        name = "product_tags",
        joinColumns = @JoinColumn(name = "product_id"),
        inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private Set<Tag> tags = new HashSet<>();
}
```

> ⚠️ **N+1 проблема:** LAZY-загрузка + цикл = N дополнительных запросов!
> Решение: JOIN FETCH в JPQL или `@EntityGraph`.

---

## 📚 4. Repository — магия Spring Data

```java
// Просто объяви интерфейс — Spring генерирует реализацию сам!
public interface UserRepository extends JpaRepository<User, Long> {

    // Spring создаёт запрос по имени метода:
    Optional<User> findByEmail(String email);
    List<User> findByStatus(UserStatus status);
    List<User> findByFirstNameContainingIgnoreCase(String name);
    boolean existsByEmail(String email);
    long countByStatus(UserStatus status);
    List<User> findByCreatedAtAfter(LocalDateTime date);

    // Сортировка и лимит:
    List<User> findTop10ByStatusOrderByCreatedAtDesc(UserStatus status);

    // JPQL-запрос:
    @Query("SELECT u FROM User u WHERE u.email LIKE %:domain%")
    List<User> findByEmailDomain(@Param("domain") String domain);

    // Нативный SQL:
    @Query(value = "SELECT * FROM users WHERE YEAR(created_at) = :year",
           nativeQuery = true)
    List<User> findByYear(@Param("year") int year);

    // Удаление:
    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.status = :status WHERE u.id = :id")
    int updateStatus(@Param("id") Long id, @Param("status") UserStatus status);
}
```

### JpaRepository из коробки:
```java
// Всё это уже есть без дополнительного кода:
userRepo.save(user);              // INSERT или UPDATE
userRepo.findById(42L);           // SELECT ... WHERE id = 42
userRepo.findAll();               // SELECT *
userRepo.findAll(pageable);       // SELECT * LIMIT ... OFFSET ...
userRepo.deleteById(42L);         // DELETE WHERE id = 42
userRepo.count();                 // SELECT COUNT(*)
userRepo.existsById(42L);         // SELECT EXISTS(...)
```

---

## 📚 5. Транзакции — @Transactional

```java
@Service
public class OrderService {

    @Transactional  // весь метод — одна транзакция. Упала ошибка — откат всего!
    public OrderDto createOrder(Long userId, Long productId, int quantity) {
        User user = userRepo.findById(userId).orElseThrow();
        Product product = productRepo.findById(productId).orElseThrow();

        if (product.getStock() < quantity) {
            throw new InsufficientStockException(); // ← откат транзакции!
        }

        product.setStock(product.getStock() - quantity);
        productRepo.save(product);

        Order order = new Order(user, product, quantity);
        return toDto(orderRepo.save(order));
        // Если всё OK — COMMIT. Исключение — ROLLBACK.
    }

    @Transactional(readOnly = true)  // оптимизация для read-only
    public List<OrderDto> getUserOrders(Long userId) {
        return orderRepo.findByUserId(userId)
            .stream().map(this::toDto).toList();
    }
}
```

> ⚠️ **Ловушка:** `@Transactional` работает только при вызове **извне** класса!  
> Вызов `this.someMethod()` внутри класса = транзакция НЕ применится.

---

## 📚 6. Пагинация

```java
// Пагинация и сортировка:
@GetMapping
public Page<UserDto> getUsers(
    @RequestParam(defaultValue = "0") int page,
    @RequestParam(defaultValue = "20") int size,
    @RequestParam(defaultValue = "createdAt") String sortBy,
    @RequestParam(defaultValue = "desc") String direction
) {
    Sort sort = Sort.by(Sort.Direction.fromString(direction), sortBy);
    Pageable pageable = PageRequest.of(page, size, sort);
    return userRepo.findAll(pageable).map(this::toDto);
}
```

---

## 📚 7. Specifications — динамические запросы

```java
// Когда параметров фильтрации много — используй Specification:
public interface UserRepository extends JpaRepository<User, Long>,
                                        JpaSpecificationExecutor<User> {}

// Спецификации (как строительные блоки запроса):
public class UserSpec {
    public static Specification<User> hasStatus(UserStatus status) {
        return (root, query, cb) ->
            status == null ? null : cb.equal(root.get("status"), status);
    }

    public static Specification<User> nameContains(String name) {
        return (root, query, cb) ->
            name == null ? null : cb.like(cb.lower(root.get("firstName")),
                                         "%" + name.toLowerCase() + "%");
    }
}

// Использование:
Specification<User> spec = Specification
    .where(UserSpec.hasStatus(UserStatus.ACTIVE))
    .and(UserSpec.nameContains("alice"));

List<User> users = userRepo.findAll(spec);
```

---

## 🎯 Практика

Открой `exercises/Exercise11SpringDataJpa.java` и выполни задания!

---

## ✅ Чек-лист

- [ ] Умею создавать @Entity с правильными аннотациями
- [ ] Знаю @OneToMany / @ManyToOne / @ManyToMany и fetch types
- [ ] Умею создавать репозиторий по имени метода (findBy...)
- [ ] Умею писать @Query с JPQL
- [ ] Понимаю @Transactional и его ловушки
- [ ] Умею использовать Page и Pageable для пагинации

---

**Следующий урок:** Тестирование — JUnit 5 🧪

