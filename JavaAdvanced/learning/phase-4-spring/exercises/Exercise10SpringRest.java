import java.util.*;

/**
 * Упражнение 10: Spring MVC / REST API
 *
 * Это концептуальное упражнение — пиши ответы в комментариях.
 * Для реальной проверки создай Spring Boot проект (start.spring.io)
 * с зависимостями: Spring Web, Validation
 */
public class Exercise10SpringRest {

    // ============================================
    // ЗАДАНИЕ 1: Маршрутизация
    // ============================================
    // Спроектируй REST API для сущности Product (товар в магазине).
    // Нужны эндпоинты:
    //   - Получить все продукты (с фильтром по category и price_max)
    //   - Получить продукт по id
    //   - Создать продукт (вернуть 201)
    //   - Обновить продукт
    //   - Удалить продукт (вернуть 204)

    // TODO: Напиши @RestController с @RequestMapping("/api/v1/products")
    // и все 5 методов. Используй правильные HTTP-методы, коды ответов и аннотации.

    // Скелет:
    // @RestController
    // @RequestMapping("/api/v1/products")
    // public class ProductController {
    //
    //     // GET /api/v1/products?category=electronics&price_max=500
    //     // TODO: getAllProducts(...)
    //
    //     // GET /api/v1/products/42
    //     // TODO: getProductById(...)
    //
    //     // POST /api/v1/products → 201 Created
    //     // TODO: createProduct(...)
    //
    //     // PUT /api/v1/products/42
    //     // TODO: updateProduct(...)
    //
    //     // DELETE /api/v1/products/42 → 204 No Content
    //     // TODO: deleteProduct(...)
    // }


    // ============================================
    // ЗАДАНИЕ 2: Валидация DTO
    // ============================================
    // Создай запись CreateProductRequest с валидацией:
    //   - name: обязательное, 3-200 символов
    //   - description: необязательное, максимум 2000 символов
    //   - price: обязательное, больше 0, не больше 999_999
    //   - category: обязательное, одно из: "ELECTRONICS", "CLOTHING", "FOOD"
    //   - stockQuantity: не отрицательное число

    // TODO: Напиши record CreateProductRequest с аннотациями валидации


    // ============================================
    // ЗАДАНИЕ 3: GlobalExceptionHandler
    // ============================================
    // Создай @RestControllerAdvice который обрабатывает:
    //   1. MethodArgumentNotValidException → 400 + список ошибок полей
    //   2. ProductNotFoundException (кастомное) → 404 + сообщение
    //   3. Exception (любое другое) → 500 + "Internal Server Error"
    //
    // Формат ответа:
    // {
    //   "status": 400,
    //   "code": "VALIDATION_ERROR",
    //   "errors": ["name: must not be blank", "price: must be greater than 0"]
    // }

    // TODO: Напиши @RestControllerAdvice


    // ============================================
    // ЗАДАНИЕ 4: ResponseEntity
    // ============================================
    // Перепиши следующие методы используя ResponseEntity:

    // Плохо (нет контроля над ответом):
    //   @GetMapping("/{id}")
    //   public ProductDto get(@PathVariable Long id) {
    //       return service.findById(id).orElseThrow();
    //   }
    //
    //   @PostMapping
    //   @ResponseStatus(HttpStatus.CREATED)
    //   public ProductDto create(@RequestBody CreateProductRequest req) {
    //       return service.create(req);
    //   }

    // TODO: Перепиши оба метода через ResponseEntity<ProductDto>
    // Для POST — добавь заголовок Location: /api/v1/products/{newId}


    // ============================================
    // ЗАДАНИЕ 5: Слоистая архитектура
    // ============================================
    // Дана следующая логика в контроллере (антипаттерн!). Вынеси её в сервис.

    // @PostMapping("/order")
    // public OrderDto createOrder(@RequestBody CreateOrderRequest req) {
    //     // ПЛОХО: бизнес-логика прямо в контроллере!
    //     Product product = productRepo.findById(req.productId())
    //         .orElseThrow(() -> new RuntimeException("Product not found"));
    //
    //     if (product.getStockQuantity() < req.quantity()) {
    //         throw new RuntimeException("Not enough stock");
    //     }
    //
    //     Order order = new Order();
    //     order.setProduct(product);
    //     order.setQuantity(req.quantity());
    //     order.setTotalPrice(product.getPrice().multiply(new BigDecimal(req.quantity())));
    //     order.setStatus(OrderStatus.PENDING);
    //     order.setCreatedAt(LocalDateTime.now());
    //
    //     product.setStockQuantity(product.getStockQuantity() - req.quantity());
    //     productRepo.save(product);
    //
    //     Order saved = orderRepo.save(order);
    //     return toDto(saved);
    // }

    // TODO: Создай OrderService с методом createOrder(CreateOrderRequest req).
    // Контроллер должен только вызывать сервис и возвращать результат.


    // ============================================
    // ЗАДАНИЕ 6: Фильтрация с @RequestParam
    // ============================================
    // Реализуй эндпоинт GET /api/v1/products/search с параметрами:
    //   - q (необязательный): поиск по имени
    //   - category (необязательный): фильтр по категории
    //   - minPrice (по умолчанию 0.0)
    //   - maxPrice (по умолчанию Double.MAX_VALUE)
    //   - page (по умолчанию 0)
    //   - size (по умолчанию 20)
    //
    // Метод должен возвращать List<ProductDto>

    // TODO: Напиши сигнатуру метода со всеми @RequestParam


    // Заглушки
    record ProductDto(Long id, String name, double price) {}
    record CreateProductRequest(String name, double price) {}
    record OrderDto(Long id) {}
    record CreateOrderRequest(Long productId, int quantity) {}
}

