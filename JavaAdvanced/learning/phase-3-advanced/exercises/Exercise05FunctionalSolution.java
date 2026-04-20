import java.util.*;
import java.util.function.*;
import java.util.stream.*;

/**
 * РЕШЕНИЕ: Упражнение 5 — Functional Interfaces
 */
public class Exercise05FunctionalSolution {

    record User(String name, String email, int age, boolean active) {}

    static List<User> users = List.of(
        new User("Alice",   "alice@gmail.com",   28, true),
        new User("Bob",     "bob@yahoo.com",     17, true),
        new User("Charlie", "charlie@gmail.com", 35, false),
        new User("Diana",   "diana@gmail.com",   22, true),
        new User("Eve",     "",                  30, true)
    );

    public static void main(String[] args) {

        // 1. Predicate — составной
        Predicate<User> isAdult       = u -> u.age() >= 18;
        Predicate<User> isActiveUser  = User::active;
        Predicate<User> hasValidEmail = u -> !u.email().isEmpty() && u.email().contains("@");

        List<User> validUsers = users.stream()
            .filter(isAdult.and(isActiveUser).and(hasValidEmail))
            .collect(Collectors.toList());
        System.out.println("1. Valid users: " + validUsers.stream().map(User::name).toList());

        // 2. Function — User -> String
        Function<User, String> userToString =
            u -> "%s (%d) - %s".formatted(u.name(), u.age(), u.email());
        users.stream().map(userToString).forEach(System.out::println);

        // 3. Method References
        Function<String, String> toUpper  = String::toUpperCase;
        Consumer<String>         printer  = System.out::println;
        Supplier<List<String>>   listMaker = ArrayList::new;
        Function<String, Integer> parser  = Integer::parseInt;

        System.out.println("3. " + toUpper.apply("hello"));
        printer.accept("3. Printer works!");
        System.out.println("3. List: " + listMaker.get());
        System.out.println("3. Parsed: " + parser.apply("42"));

        // 4. andThen pipeline
        Function<String, String> trim      = String::trim;
        Function<String, String> toLower   = String::toLowerCase;
        Function<String, String> addPrefix = s -> "user_" + s;

        Function<String, String> normalize = trim.andThen(toLower).andThen(addPrefix);

        System.out.println("4. " + normalize.apply("  ALEX  "));
        System.out.println("4. " + normalize.apply("  CHARLIE "));

        // 5. Consumer — цепочка
        Consumer<User> printName  = u -> System.out.println("Name: "  + u.name());
        Consumer<User> printEmail = u -> System.out.println("Email: " + u.email());

        System.out.println("5. --- User details ---");
        validUsers.forEach(printName.andThen(printEmail));

        // 6. Supplier — ленивое вычисление
        Optional<String> present = Optional.of("cached_value");
        Optional<String> empty   = Optional.empty();

        System.out.println("6. r1=" + getOrCompute(present, () -> "computed_value"));
        System.out.println("6. r2=" + getOrCompute(empty,   () -> "computed_value"));

        // 7. Validator
        Validator<String> validator = new Validator<String>()
            .addRule(s -> s.length() >= 8,           "Password too short")
            .addRule(s -> s.matches(".*[0-9].*"),    "Password must contain a digit")
            .addRule(s -> s.matches(".*[A-Z].*"),    "Must have uppercase letter");

        System.out.println("7a. " + validator.validate("weak"));
        System.out.println("7b. " + validator.validate("Str0ngPass!"));
    }

    static String getOrCompute(Optional<String> opt, Supplier<String> supplier) {
        return opt.orElseGet(supplier);
    }

    // Задание 7: Validator
    static class Validator<T> {
        private final List<Map.Entry<Predicate<T>, String>> rules = new ArrayList<>();

        public Validator<T> addRule(Predicate<T> rule, String message) {
            rules.add(Map.entry(rule, message));
            return this;
        }

        public List<String> validate(T value) {
            return rules.stream()
                .filter(entry -> !entry.getKey().test(value))
                .map(Map.Entry::getValue)
                .collect(Collectors.toList());
        }
    }
}

