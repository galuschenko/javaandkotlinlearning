# Урок 10: Spring MVC — REST API

## 🎯 Цель урока
Научиться строить полноценные REST API на Spring Boot: контроллеры, валидация, обработка ошибок, документация.

---

## 📚 1. Анатомия REST контроллера

```java
@RestController                    // @Controller + @ResponseBody на каждом методе
@RequestMapping("/api/v1/users")   // базовый путь
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping                    // GET /api/v1/users
    public List<UserDto> getAll() {
        return userService.findAll();
    }

    @GetMapping("/{id}")           // GET /api/v1/users/42
    public UserDto getById(@PathVariable Long id) {
        return userService.findById(id);
    }

    @PostMapping                   // POST /api/v1/users
    @ResponseStatus(HttpStatus.CREATED)  // 201 Created
    public UserDto create(@RequestBody @Valid CreateUserRequest request) {
        return userService.create(request);
    }

    @PutMapping("/{id}")           // PUT /api/v1/users/42
    public UserDto update(@PathVariable Long id,
                          @RequestBody @Valid UpdateUserRequest request) {
        return userService.update(id, request);
    }

    @DeleteMapping("/{id}")        // DELETE /api/v1/users/42
    @ResponseStatus(HttpStatus.NO_CONTENT)  // 204 No Content
    public void delete(@PathVariable Long id) {
        userService.delete(id);
    }
}
```

---

## 📚 2. Параметры запроса

```java
@GetMapping("/search")
public Page<UserDto> search(
    @RequestParam(required = false) String name,         // ?name=Alice
    @RequestParam(defaultValue = "0") int page,          // ?page=0
    @RequestParam(defaultValue = "20") int size,         // ?size=20
    @RequestParam(defaultValue = "id,asc") String sort   // ?sort=name,desc
) {
    return userService.search(name, PageRequest.of(page, size));
}

// Несколько path-переменных:
@GetMapping("/departments/{deptId}/employees/{empId}")
public EmployeeDto getEmployee(
    @PathVariable Long deptId,
    @PathVariable Long empId
) {
    return employeeService.find(deptId, empId);
}

// Заголовки:
@GetMapping("/secure")
public String secured(
    @RequestHeader("Authorization") String token,
    @RequestHeader(value = "X-Request-ID", required = false) String requestId
) {
    return "OK";
}
```

---

## 📚 3. Валидация — @Valid + Bean Validation

```java
// DTO с валидацией:
public record CreateUserRequest(
    @NotBlank(message = "Name cannot be blank")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    String name,

    @NotBlank
    @Email(message = "Invalid email format")
    String email,

    @NotNull
    @Min(value = 18, message = "User must be at least 18 years old")
    @Max(value = 120)
    Integer age,

    @NotNull
    @Pattern(regexp = "^(?=.*[A-Z])(?=.*\\d).{8,}$",
             message = "Password must be 8+ chars with uppercase and digit")
    String password
) {}
```

### Обработка ошибок валидации:
```java
// Без кастомного хендлера Spring вернёт 400 Bad Request с дефолтным телом.
// Лучше — свой @ExceptionHandler:

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleValidation(MethodArgumentNotValidException ex) {
        List<String> errors = ex.getBindingResult()
            .getFieldErrors()
            .stream()
            .map(e -> e.getField() + ": " + e.getDefaultMessage())
            .toList();

        return new ErrorResponse("VALIDATION_FAILED", errors);
    }

    @ExceptionHandler(UserNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleNotFound(UserNotFoundException ex) {
        return new ErrorResponse("NOT_FOUND", List.of(ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ErrorResponse handleGeneral(Exception ex) {
        return new ErrorResponse("INTERNAL_ERROR", List.of("Something went wrong"));
    }
}

record ErrorResponse(String code, List<String> messages) {}
```

---

## 📚 4. ResponseEntity — полный контроль над ответом

```java
@GetMapping("/{id}")
public ResponseEntity<UserDto> getById(@PathVariable Long id) {
    return userService.findById(id)
        .map(user -> ResponseEntity.ok(user))               // 200 OK + body
        .orElse(ResponseEntity.notFound().build());          // 404 No Body
}

@PostMapping
public ResponseEntity<UserDto> create(@RequestBody @Valid CreateUserRequest req) {
    UserDto created = userService.create(req);
    URI location = ServletUriComponentsBuilder
        .fromCurrentRequest()
        .path("/{id}")
        .buildAndExpand(created.id())
        .toUri();
    return ResponseEntity.created(location).body(created);  // 201 + Location header
}

// Кастомные заголовки:
@GetMapping("/export")
public ResponseEntity<byte[]> exportCsv() {
    byte[] csv = reportService.generateCsv();
    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=users.csv")
        .contentType(MediaType.TEXT_PLAIN)
        .body(csv);
}
```

---

## 📚 5. Слоистая архитектура — как правильно

```
HTTP Request
    ↓
@RestController (принимает запрос, DTO ↔ JSON)
    ↓
@Service (бизнес-логика, транзакции)
    ↓
@Repository (работа с БД)
    ↓
Database
```

```java
// Правило: каждый слой работает со своими объектами
// Controller   → принимает/отдаёт DTO (не Entity!)
// Service      → принимает DTO/примитивы, работает с Entity
// Repository   → только Entity

// Маппинг Entity ↔ DTO — в сервисе или через MapStruct
@Service
public class UserService {
    private final UserRepository repo;

    public UserDto findById(Long id) {
        User entity = repo.findById(id)
            .orElseThrow(() -> new UserNotFoundException("User not found: " + id));
        return toDto(entity);  // маппинг
    }

    private UserDto toDto(User user) {
        return new UserDto(user.getId(), user.getName(), user.getEmail());
    }
}
```

---

## 📚 6. Фильтрация и CORS

```java
// CORS — разрешить запросы с фронтенда
@CrossOrigin(origins = "http://localhost:3000")  // на контроллере
@RestController
public class UserController { ... }

// Или глобально:
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
            .allowedOrigins("http://localhost:3000", "https://myapp.com")
            .allowedMethods("GET", "POST", "PUT", "DELETE")
            .allowedHeaders("*");
    }
}
```

---

## 🎯 Практика

Открой `exercises/Exercise10SpringRest.java` и выполни задания!

---

## ✅ Чек-лист

- [ ] Знаю все @GetMapping / @PostMapping / @PutMapping / @DeleteMapping
- [ ] Умею использовать @PathVariable, @RequestParam, @RequestBody, @RequestHeader
- [ ] Знаю как работает @Valid и Bean Validation аннотации
- [ ] Умею создать @RestControllerAdvice для обработки ошибок
- [ ] Понимаю зачем ResponseEntity и когда его использовать
- [ ] Знаю слоистую архитектуру: Controller → Service → Repository

---

**Следующий урок:** Spring Data JPA — работа с базой данных 🗄️

