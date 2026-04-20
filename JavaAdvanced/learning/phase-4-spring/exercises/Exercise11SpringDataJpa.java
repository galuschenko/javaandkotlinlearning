/**
 * Упражнение 11: Spring Data JPA
 *
 * Это концептуальное упражнение. Ответы пиши в комментариях.
 * Для реального запуска: Spring Boot + Spring Web + Spring Data JPA + H2
 */
public class Exercise11SpringDataJpa {

    // ============================================
    // ЗАДАНИЕ 1: Создай Entity
    // ============================================
    // Создай сущность Book (книга) для таблицы "books" со следующими полями:
    //   - id: Long, автогенерация
    //   - title: String, обязательное, макс 500 символов
    //   - isbn: String, уникальное, обязательное
    //   - price: BigDecimal, обязательное
    //   - publishedYear: int
    //   - available: boolean, по умолчанию true
    //   - createdAt: LocalDateTime, автоматически при создании
    //   - author: связь @ManyToOne с Author (LAZY)
    //   - genres: связь @ManyToMany с Genre
    //
    // TODO: Напиши @Entity класс Book

    // Вспомогательные классы (не менять, просто для контекста):
    // @Entity class Author { @Id Long id; String name; }
    // @Entity class Genre  { @Id Long id; String name; }


    // ============================================
    // ЗАДАНИЕ 2: Репозиторий — методы по имени
    // ============================================
    // Создай BookRepository extends JpaRepository<Book, Long>
    // с методами для:
    //   1. Найти книгу по ISBN
    //   2. Найти все книги автора (по authorId)
    //   3. Найти книги с ценой в диапазоне [min, max]
    //   4. Найти книги с "поиском" в названии (ignore case)
    //   5. Проверить существует ли книга с таким ISBN
    //   6. Найти топ-5 самых свежих книг (по publishedYear desc)
    //   7. Найти все доступные книги (available = true)

    // TODO: Напиши interface BookRepository


    // ============================================
    // ЗАДАНИЕ 3: JPQL запросы
    // ============================================
    // Добавь в BookRepository следующие @Query методы:
    //
    // 1. Найти все книги с жанром по имени жанра (JOIN на genres)
    //    Подсказка: SELECT b FROM Book b JOIN b.genres g WHERE g.name = :genreName
    //
    // 2. Найти среднюю цену книг автора
    //    Подсказка: SELECT AVG(b.price) FROM Book b WHERE b.author.id = :authorId
    //
    // 3. Обновить цену всех книг автора (умножить на коэффициент)
    //    Подсказка: @Modifying + UPDATE Book b SET b.price = b.price * :factor WHERE ...
    //
    // 4. Найти книги опубликованные после года, отсортированные по цене
    //    Нативный SQL: SELECT * FROM books WHERE published_year > ? ORDER BY price ASC

    // TODO: Допиши @Query методы в BookRepository


    // ============================================
    // ЗАДАНИЕ 4: N+1 проблема — найди и исправь
    // ============================================
    // Этот код создаёт N+1 проблему. Найди её и исправь.

    // @Service
    // class OrderReportService {
    //     private final OrderRepository orderRepo;
    //
    //     // @OneToMany между Order и OrderItem — LAZY
    //     // @ManyToOne между Order и User — LAZY
    //
    //     public List<String> getOrderSummaries() {
    //         List<Order> orders = orderRepo.findAll();  // 1 запрос
    //
    //         return orders.stream()
    //             .map(order -> {
    //                 // ПРОБЛЕМА: каждый вызов → отдельный SQL запрос!
    //                 String userName = order.getUser().getName();        // +1 запрос на User
    //                 int itemCount = order.getItems().size();            // +1 запрос на Items
    //                 return userName + ": " + itemCount + " items";
    //             })
    //             .toList();
    //         // Итого: 1 + N + N = 2N+1 запросов!
    //     }
    // }

    // TODO: Как это исправить?
    // Вариант 1: JOIN FETCH в JPQL
    // Вариант 2: @EntityGraph
    // Вариант 3: batch fetching
    // Напиши исправленный @Query метод


    // ============================================
    // ЗАДАНИЕ 5: @Transactional — найди баг
    // ============================================
    // Что не так в этом коде?

    // @Service
    // class BookService {
    //
    //     @Transactional
    //     public void updateAllPrices(List<Long> bookIds, BigDecimal factor) {
    //         for (Long id : bookIds) {
    //             updateSinglePrice(id, factor);  // ← ловушка!
    //         }
    //     }
    //
    //     @Transactional(propagation = Propagation.REQUIRES_NEW)
    //     public void updateSinglePrice(Long id, BigDecimal factor) {
    //         Book book = bookRepo.findById(id).orElseThrow();
    //         book.setPrice(book.getPrice().multiply(factor));
    //         bookRepo.save(book);
    //     }
    // }

    // TODO: Опиши проблему и как её исправить


    // ============================================
    // ЗАДАНИЕ 6: Пагинация
    // ============================================
    // Напиши REST-эндпоинт GET /api/books который возвращает книги с пагинацией:
    // Параметры: page (default 0), size (default 10), sort (default "title"), dir (default "asc")
    // Возвращает: Page<BookDto> с метаданными (totalPages, totalElements, content)

    // TODO: Напиши метод контроллера и сервиса для пагинации
}

