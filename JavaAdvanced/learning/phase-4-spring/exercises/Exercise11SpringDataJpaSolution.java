/**
 * РЕШЕНИЕ: Упражнение 11 — Spring Data JPA
 */
public class Exercise11SpringDataJpaSolution {

    // ============================================
    // ЗАДАНИЕ 1: Entity Book
    // ============================================
    //
    // @Entity
    // @Table(name = "books")
    // public class Book {
    //
    //     @Id
    //     @GeneratedValue(strategy = GenerationType.IDENTITY)
    //     private Long id;
    //
    //     @Column(nullable = false, length = 500)
    //     private String title;
    //
    //     @Column(unique = true, nullable = false, length = 20)
    //     private String isbn;
    //
    //     @Column(nullable = false, precision = 10, scale = 2)
    //     private BigDecimal price;
    //
    //     private int publishedYear;
    //
    //     @Column(nullable = false)
    //     private boolean available = true;
    //
    //     @CreationTimestamp
    //     @Column(updatable = false)
    //     private LocalDateTime createdAt;
    //
    //     @ManyToOne(fetch = FetchType.LAZY)
    //     @JoinColumn(name = "author_id", nullable = false)
    //     private Author author;
    //
    //     @ManyToMany(fetch = FetchType.LAZY)
    //     @JoinTable(
    //         name = "book_genres",
    //         joinColumns = @JoinColumn(name = "book_id"),
    //         inverseJoinColumns = @JoinColumn(name = "genre_id")
    //     )
    //     private Set<Genre> genres = new HashSet<>();
    //
    //     protected Book() {}   // нужен JPA
    //     // constructors, getters, setters...
    // }


    // ============================================
    // ЗАДАНИЕ 2: BookRepository
    // ============================================
    //
    // public interface BookRepository extends JpaRepository<Book, Long> {
    //
    //     // 1. По ISBN
    //     Optional<Book> findByIsbn(String isbn);
    //
    //     // 2. По автору
    //     List<Book> findByAuthorId(Long authorId);
    //
    //     // 3. Диапазон цен
    //     List<Book> findByPriceBetween(BigDecimal min, BigDecimal max);
    //
    //     // 4. Поиск по названию
    //     List<Book> findByTitleContainingIgnoreCase(String title);
    //
    //     // 5. Существование по ISBN
    //     boolean existsByIsbn(String isbn);
    //
    //     // 6. Топ-5 свежих
    //     List<Book> findTop5ByOrderByPublishedYearDesc();
    //
    //     // 7. Доступные
    //     List<Book> findByAvailableTrue();
    // }


    // ============================================
    // ЗАДАНИЕ 3: @Query методы
    // ============================================
    //
    // В BookRepository добавить:
    //
    // // 1. Книги по жанру (JOIN)
    // @Query("SELECT DISTINCT b FROM Book b JOIN b.genres g WHERE g.name = :genreName")
    // List<Book> findByGenreName(@Param("genreName") String genreName);
    //
    // // 2. Средняя цена автора
    // @Query("SELECT AVG(b.price) FROM Book b WHERE b.author.id = :authorId")
    // Optional<BigDecimal> findAveragePriceByAuthor(@Param("authorId") Long authorId);
    //
    // // 3. Обновление цен
    // @Modifying
    // @Transactional
    // @Query("UPDATE Book b SET b.price = b.price * :factor WHERE b.author.id = :authorId")
    // int updatePricesByAuthor(@Param("authorId") Long authorId, @Param("factor") BigDecimal factor);
    //
    // // 4. Нативный SQL — книги после года
    // @Query(value = "SELECT * FROM books WHERE published_year > :year ORDER BY price ASC",
    //        nativeQuery = true)
    // List<Book> findAfterYearOrderedByPrice(@Param("year") int year);


    // ============================================
    // ЗАДАНИЕ 4: N+1 — исправление
    // ============================================
    // ПРОБЛЕМА: findAll() загружает заказы без User и Items (LAZY).
    // При обращении к order.getUser() и order.getItems() — отдельный SELECT на каждый!
    // 100 заказов = 201 SQL запрос.
    //
    // РЕШЕНИЕ 1: JOIN FETCH
    // @Query("SELECT DISTINCT o FROM Order o JOIN FETCH o.user JOIN FETCH o.items")
    // List<Order> findAllWithUserAndItems();
    //
    // РЕШЕНИЕ 2: @EntityGraph (более декларативный)
    // @EntityGraph(attributePaths = {"user", "items"})
    // List<Order> findAll();
    //
    // Исправленный сервис:
    // public List<String> getOrderSummaries() {
    //     // Теперь 1 запрос с JOIN вместо 2N+1!
    //     List<Order> orders = orderRepo.findAllWithUserAndItems();
    //     return orders.stream()
    //         .map(o -> o.getUser().getName() + ": " + o.getItems().size() + " items")
    //         .toList();
    // }


    // ============================================
    // ЗАДАНИЕ 5: @Transactional — баг
    // ============================================
    // ПРОБЛЕМА: updateSinglePrice() вызывается через this.updateSinglePrice(id, factor).
    // Spring создаёт транзакцию через прокси-объект.
    // Но this — не прокси, а реальный объект! → @Transactional(REQUIRES_NEW) не применяется.
    // Оба метода работают в ОДНОЙ транзакции от updateAllPrices().
    //
    // ИСПРАВЛЕНИЯ:
    //
    // Вариант 1: Вынести в отдельный Spring-бин:
    // @Service
    // class PriceUpdater {           // ← отдельный бин
    //     @Transactional(propagation = Propagation.REQUIRES_NEW)
    //     public void updateSinglePrice(Long id, BigDecimal factor) { ... }
    // }
    //
    // @Service
    // class BookService {
    //     private final PriceUpdater priceUpdater;  // инжектируем через конструктор
    //
    //     @Transactional
    //     public void updateAllPrices(List<Long> bookIds, BigDecimal factor) {
    //         for (Long id : bookIds) {
    //             priceUpdater.updateSinglePrice(id, factor);  // теперь через прокси!
    //         }
    //     }
    // }
    //
    // Вариант 2: ApplicationContext.getBean() или @Self-injection (не рекомендуется).


    // ============================================
    // ЗАДАНИЕ 6: Пагинация
    // ============================================
    //
    // // Контроллер:
    // @GetMapping("/api/books")
    // public Page<BookDto> getBooks(
    //     @RequestParam(defaultValue = "0") int page,
    //     @RequestParam(defaultValue = "10") int size,
    //     @RequestParam(defaultValue = "title") String sort,
    //     @RequestParam(defaultValue = "asc") String dir
    // ) {
    //     return bookService.findAll(page, size, sort, dir);
    // }
    //
    // // Сервис:
    // @Transactional(readOnly = true)
    // public Page<BookDto> findAll(int page, int size, String sort, String dir) {
    //     Sort sorting = Sort.by(Sort.Direction.fromString(dir), sort);
    //     Pageable pageable = PageRequest.of(page, size, sorting);
    //     return bookRepo.findAll(pageable).map(this::toDto);
    // }
    //
    // Ответ включает метаданные:
    // {
    //   "content": [...],
    //   "totalElements": 150,
    //   "totalPages": 15,
    //   "number": 0,
    //   "size": 10,
    //   "first": true,
    //   "last": false
    // }
}

