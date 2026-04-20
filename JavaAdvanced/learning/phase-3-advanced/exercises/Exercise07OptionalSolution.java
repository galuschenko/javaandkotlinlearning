import java.util.*;
import java.util.stream.*;

/**
 * РЕШЕНИЕ: Упражнение 7 — Optional
 */
public class Exercise07OptionalSolution {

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

        // 1. Базовое извлечение
        String email = findUser(1L)
            .map(User::email)
            .map(String::toUpperCase)
            .orElse("User not found");
        System.out.println("1. " + email); // ALICE@EXAMPLE.COM

        // 2. orElseGet — ленивый fallback
        String phone = findUser(2L)
            .flatMap(User::phone)
            .orElseGet(Exercise07OptionalSolution::generateDefaultPhone);
        System.out.println("2. " + phone); // +000000000, и [generateDefaultPhone вызван]

        // 3. flatMap — цепочка
        for (long id = 1; id <= 3; id++) {
            String city = findUser(id)
                .flatMap(User::address)
                .flatMap(Address::city)
                .map(City::name)
                .orElse("Unknown");
            System.out.println("3. User " + id + " city: " + city);
        }

        // 4. filter
        findUser(1L)
            .map(User::email)
            .filter(e -> e.endsWith("@example.com"))
            .ifPresentOrElse(
                e -> System.out.println("4. Valid email: " + e),
                () -> System.out.println("4. Email not from example.com")
            );

        // 5. Optional::stream
        List<Long> ids = List.of(1L, 2L, 99L, 3L);
        List<String> existingNames = ids.stream()
            .map(id -> findUser(id))
            .flatMap(Optional::stream)
            .map(User::name)
            .collect(Collectors.toList());
        System.out.println("5. " + existingNames); // [Alice, Bob, Charlie]

        // 6. or() — цепочка резервных
        Optional<User> result = findUser(99L)
            .or(() -> findInCache(99L))
            .or(() -> Optional.of(createGuestUser()));
        result.ifPresent(u -> System.out.println("6. Found: " + u.name()));

        // 7. Рефакторинг
        System.out.println("7. Country (old): " + getCountryOld(1L));
        System.out.println("7. Country (new): " + getCountryNew(1L));
    }

    static String generateDefaultPhone() {
        System.out.println("   [generateDefaultPhone вызван]");
        return "+000000000";
    }

    static Optional<User> findInCache(long id) { return Optional.empty(); }

    static User createGuestUser() {
        return new User("Guest User", "guest@example.com", Optional.empty(), Optional.empty());
    }

    static String getCountryOld(long id) {
        User user = database.get(id);
        if (user != null) {
            Optional<Address> addrOpt = user.address();
            if (addrOpt.isPresent()) {
                Address addr = addrOpt.get();
                Optional<City> cityOpt = addr.city();
                if (cityOpt.isPresent()) return cityOpt.get().country();
            }
        }
        return "Unknown";
    }

    // Чистая версия с Optional
    static String getCountryNew(long id) {
        return findUser(id)
            .flatMap(User::address)
            .flatMap(Address::city)
            .map(City::country)
            .orElse("Unknown");
    }
}

