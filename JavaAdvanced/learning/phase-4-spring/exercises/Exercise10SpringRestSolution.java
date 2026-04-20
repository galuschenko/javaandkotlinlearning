import java.util.*;

/**
 * РЕШЕНИЕ: Упражнение 10 — Spring MVC / REST API
 */
public class Exercise10SpringRestSolution {

    // ============================================
    // ЗАДАНИЕ 1: ProductController
    // ============================================
    //
    // @RestController
    // @RequestMapping("/api/v1/products")
    // public class ProductController {
    //     private final ProductService productService;
    //
    //     public ProductController(ProductService productService) {
    //         this.productService = productService;
    //     }
    //
    //     @GetMapping
    //     public List<ProductDto> getAllProducts(
    //         @RequestParam(required = false) String category,
    //         @RequestParam(required = false) Double priceMax
    //     ) {
    //         return productService.findAll(category, priceMax);
    //     }
    //
    //     @GetMapping("/{id}")
    //     public ProductDto getProductById(@PathVariable Long id) {
    //         return productService.findById(id);
    //     }
    //
    //     @PostMapping
    //     @ResponseStatus(HttpStatus.CREATED)
    //     public ProductDto createProduct(@RequestBody @Valid CreateProductRequest req) {
    //         return productService.create(req);
    //     }
    //
    //     @PutMapping("/{id}")
    //     public ProductDto updateProduct(@PathVariable Long id,
    //                                     @RequestBody @Valid CreateProductRequest req) {
    //         return productService.update(id, req);
    //     }
    //
    //     @DeleteMapping("/{id}")
    //     @ResponseStatus(HttpStatus.NO_CONTENT)
    //     public void deleteProduct(@PathVariable Long id) {
    //         productService.delete(id);
    //     }
    // }


    // ============================================
    // ЗАДАНИЕ 2: CreateProductRequest с валидацией
    // ============================================
    //
    // public record CreateProductRequest(
    //     @NotBlank(message = "Name is required")
    //     @Size(min = 3, max = 200, message = "Name must be 3-200 characters")
    //     String name,
    //
    //     @Size(max = 2000, message = "Description too long")
    //     String description,
    //
    //     @NotNull(message = "Price is required")
    //     @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    //     @DecimalMax(value = "999999.00", message = "Price too high")
    //     BigDecimal price,
    //
    //     @NotBlank
    //     @Pattern(regexp = "ELECTRONICS|CLOTHING|FOOD",
    //              message = "Category must be ELECTRONICS, CLOTHING, or FOOD")
    //     String category,
    //
    //     @NotNull
    //     @Min(value = 0, message = "Stock quantity cannot be negative")
    //     Integer stockQuantity
    // ) {}


    // ============================================
    // ЗАДАНИЕ 3: GlobalExceptionHandler
    // ============================================
    //
    // @RestControllerAdvice
    // public class GlobalExceptionHandler {
    //
    //     @ExceptionHandler(MethodArgumentNotValidException.class)
    //     @ResponseStatus(HttpStatus.BAD_REQUEST)
    //     public ErrorResponse handleValidation(MethodArgumentNotValidException ex) {
    //         List<String> errors = ex.getBindingResult()
    //             .getFieldErrors()
    //             .stream()
    //             .map(e -> e.getField() + ": " + e.getDefaultMessage())
    //             .toList();
    //         return new ErrorResponse(400, "VALIDATION_ERROR", errors);
    //     }
    //
    //     @ExceptionHandler(ProductNotFoundException.class)
    //     @ResponseStatus(HttpStatus.NOT_FOUND)
    //     public ErrorResponse handleNotFound(ProductNotFoundException ex) {
    //         return new ErrorResponse(404, "NOT_FOUND", List.of(ex.getMessage()));
    //     }
    //
    //     @ExceptionHandler(Exception.class)
    //     @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    //     public ErrorResponse handleGeneral(Exception ex) {
    //         return new ErrorResponse(500, "INTERNAL_ERROR",
    //             List.of("Internal Server Error"));
    //     }
    // }
    //
    // record ErrorResponse(int status, String code, List<String> errors) {}


    // ============================================
    // ЗАДАНИЕ 4: ResponseEntity
    // ============================================
    //
    // @GetMapping("/{id}")
    // public ResponseEntity<ProductDto> get(@PathVariable Long id) {
    //     return service.findById(id)               // Optional<ProductDto>
    //         .map(ResponseEntity::ok)              // 200 + body
    //         .orElse(ResponseEntity.notFound().build()); // 404
    // }
    //
    // @PostMapping
    // public ResponseEntity<ProductDto> create(
    //         @RequestBody @Valid CreateProductRequest req) {
    //     ProductDto created = service.create(req);
    //     URI location = ServletUriComponentsBuilder
    //         .fromCurrentRequest()
    //         .path("/{id}")
    //         .buildAndExpand(created.id())
    //         .toUri();
    //     return ResponseEntity.created(location).body(created);
    //     // 201 Created + Location: /api/v1/products/42 + body
    // }


    // ============================================
    // ЗАДАНИЕ 5: OrderService — выносим логику из контроллера
    // ============================================
    //
    // @Service
    // public class OrderService {
    //     private final ProductRepository productRepo;
    //     private final OrderRepository orderRepo;
    //
    //     public OrderService(ProductRepository productRepo, OrderRepository orderRepo) {
    //         this.productRepo = productRepo;
    //         this.orderRepo = orderRepo;
    //     }
    //
    //     @Transactional
    //     public OrderDto createOrder(CreateOrderRequest req) {
    //         Product product = productRepo.findById(req.productId())
    //             .orElseThrow(() -> new ProductNotFoundException(req.productId()));
    //
    //         if (product.getStockQuantity() < req.quantity()) {
    //             throw new InsufficientStockException(
    //                 "Need " + req.quantity() + " but only " + product.getStockQuantity() + " in stock");
    //         }
    //
    //         Order order = new Order();
    //         order.setProduct(product);
    //         order.setQuantity(req.quantity());
    //         order.setTotalPrice(product.getPrice().multiply(BigDecimal.valueOf(req.quantity())));
    //         order.setStatus(OrderStatus.PENDING);
    //         order.setCreatedAt(LocalDateTime.now());
    //
    //         product.setStockQuantity(product.getStockQuantity() - req.quantity());
    //         productRepo.save(product);
    //
    //         return toDto(orderRepo.save(order));
    //     }
    //
    //     private OrderDto toDto(Order order) { ... }
    // }
    //
    // Контроллер становится тонким:
    // @PostMapping("/order")
    // public OrderDto createOrder(@RequestBody @Valid CreateOrderRequest req) {
    //     return orderService.createOrder(req);  // всё!
    // }


    // ============================================
    // ЗАДАНИЕ 6: Фильтрация с @RequestParam
    // ============================================
    //
    // @GetMapping("/search")
    // public List<ProductDto> search(
    //     @RequestParam(required = false) String q,
    //     @RequestParam(required = false) String category,
    //     @RequestParam(defaultValue = "0.0") Double minPrice,
    //     @RequestParam(defaultValue = "999999999.0") Double maxPrice,
    //     @RequestParam(defaultValue = "0") int page,
    //     @RequestParam(defaultValue = "20") int size
    // ) {
    //     return productService.search(q, category, minPrice, maxPrice,
    //         PageRequest.of(page, size));
    // }
    //
    // Пример запроса:
    // GET /api/v1/products/search?q=laptop&category=ELECTRONICS&minPrice=100&maxPrice=2000&page=0&size=10

    record ProductDto(Long id, String name, double price) {}
    record CreateProductRequest(String name, double price) {}
    record OrderDto(Long id) {}
    record CreateOrderRequest(Long productId, int quantity) {}
}

