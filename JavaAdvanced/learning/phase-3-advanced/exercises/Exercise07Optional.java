import java.util.*;
import java.util.stream.*;

/**
 * Упражнение 7: Optional
 */
public class Exercise07Optional {

    record City(String name, String country) {}
    record Address(String street, Optional<City> city) {}
    record User(String name, String email, Optional<Address> address, Optional<String> phone) {}

    static Map<Long, User> database = Map.of(
        1L, new User("Alice", "alice@example.com",
                Optional.of(new Address("Main St 1", Optional.of(new City("Berlin", "Germany")))),
                Optional.of("+49123456")),
        2L, new User("Bob", "bob@example.com",
                Optional.of(new Address("Oak Ave 5", Optional.empty())),
                Optional.empty()),
        3L, new User("Charlie", "charlie@example.com",
                Optional.empty(),
                Optional.empty())
    );

    static Optional<User> findUser(long id) {
        return Optional.ofNullable(database.get(id));
    }

    public static void main(String[] args) {

        // ============================================
        // ЗАДАНИЕ 1: Базовое создание и извлечение
        // ============================================
        // TODO: Найди пользователя с id=1 и выведи его email заглавными буквами.
        //       Если не найден — выведи "User not found"

        String email = null; // TODO: findUser(1)...
        System.out.println("1. " + email); // ALICE@EXAMPLE.COM


        // ============================================
        // ЗАДАНИЕ 2: orElseGet vs orElse
        // ============================================
        // TODO: Найди телефон пользователя id=2.
        //       Если нет — верни результат метода generateDefaultPhone()
        //       Используй orElseGet (не orElse!) — метод не должен вызываться зря

        String phone = null; // TODO
        System.out.println("2. " + phone); // "+000000000"


        // ============================================
        // ЗАДАНИЕ 3: Цепочка flatMap — получи город пользователя
        // ============================================
        // TODO: Для каждого id (1, 2, 3) — получи название города или "Unknown"
        //       User -> Address -> City -> name

        for (long id = 1; id <= 3; id++) {
            String city = null; // TODO: findUser(id)...
            System.out.println("3. User " + id + " city: " + city);
        }
        // User 1 city: Berlin
        // User 2 city: Unknown
        // User 3 city: Unknown


        // ============================================
        // ЗАДАНИЕ 4: filter
        // ============================================
        // TODO: Найди пользователя id=1. Верни его email ТОЛЬКО если он из домена "example.com"
        //       Иначе — Optional.empty()
        //       Выведи через ifPresentOrElse

        findUser(1)
            .map(User::email)
            .filter(null) // TODO: условие
            .ifPresentOrElse(
                e -> System.out.println("4. Valid email: " + e),
                () -> System.out.println("4. Email not from example.com")
            );


        // ============================================
        // ЗАДАНИЕ 5: Optional::stream — фильтрация списка
        // ============================================
        // TODO: Из списка id [1L, 2L, 99L, 3L] найди всех существующих пользователей.
        //       Собери их имена в список (без несуществующих!)

        List<Long> ids = List.of(1L, 2L, 99L, 3L);
        List<String> existingNames = ids.stream()
            .map(null)             // TODO: id -> findUser(id) — Stream<Optional<User>>
            .flatMap(null)         // TODO: Optional::stream — только существующие
            .map(null)             // TODO: User::name
            .collect(Collectors.toList());
        System.out.println("5. " + existingNames); // [Alice, Bob, Charlie]


        // ============================================
        // ЗАДАНИЕ 6: or() — цепочка резервных вариантов
        // ============================================
        // TODO: Реализуй поиск пользователя с резервными вариантами:
        //   1. Поищи в базе данных (findUser)
        //   2. Если нет — поищи в кэше (findInCache — всегда возвращает Optional.empty())
        //   3. Если нет — создай гостевого пользователя через createGuestUser()

        Optional<User> result = findUser(99L) // не существует
            .or(null)  // TODO: () -> findInCache(99L)
            .or(null); // TODO: () -> Optional.of(createGuestUser())

        result.ifPresent(u -> System.out.println("6. Found: " + u.name())); // Guest User


        // ============================================
        // ЗАДАНИЕ 7: Рефакторинг — убери null-hell
        // ============================================
        // TODO: Перепиши этот метод используя Optional

        // БЫЛО:
        String badResult = getCountryOld(1L);
        System.out.println("7. Country (old): " + badResult);

        // НАДО: написать метод getCountryNew(long id) ниже и вызвать его
        String goodResult = getCountryNew(1L);
        System.out.println("7. Country (new): " + goodResult);
    }

    // Вспомогательные методы
    static String generateDefaultPhone() {
        System.out.println("   [generateDefaultPhone вызван]");
        return "+000000000";
    }

    static Optional<User> findInCache(long id) {
        return Optional.empty(); // кэш пустой
    }

    static User createGuestUser() {
        return new User("Guest User", "guest@example.com", Optional.empty(), Optional.empty());
    }

    // Старый метод с null-hell — НЕ ТРОГАЙ
    static String getCountryOld(long id) {
        User user = database.get(id);
        if (user != null) {
            Optional<Address> addrOpt = user.address();
            if (addrOpt.isPresent()) {
                Address addr = addrOpt.get();
                Optional<City> cityOpt = addr.city();
                if (cityOpt.isPresent()) {
                    return cityOpt.get().country();
                }
            }
        }
        return "Unknown";
    }

    // TODO: Реализуй с Optional — должна вернуть то же самое
    static String getCountryNew(long id) {
        return null; // TODO
    }
}

