import java.util.*;
import java.util.function.*;
import java.util.stream.*;

/**
 * Упражнение 5: Functional Interfaces, Predicate, Function, Consumer, Supplier
 */
public class Exercise05Functional {

    record User(String name, String email, int age, boolean active) {}

    static List<User> users = List.of(
        new User("Alice",   "alice@gmail.com",   28, true),
        new User("Bob",     "bob@yahoo.com",     17, true),
        new User("Charlie", "charlie@gmail.com", 35, false),
        new User("Diana",   "diana@gmail.com",   22, true),
        new User("Eve",     "",                  30, true)
    );

    public static void main(String[] args) {

        // ============================================
        // ЗАДАНИЕ 1: Predicate — базовый
        // ============================================
        // TODO: Создай предикаты:
        //   - isAdult: age >= 18
        //   - isActive: active == true
        //   - hasValidEmail: email не пустой И содержит "@"
        // Выведи пользователей, которые одновременно взрослые, активны и с валидным email

        Predicate<User> isAdult       = null; // заполни
        Predicate<User> isActiveUser  = null; // заполни
        Predicate<User> hasValidEmail = null; // заполни

        List<User> validUsers = users.stream()
            .filter(null) // используй составной предикат
            .collect(Collectors.toList());
        System.out.println("1. Valid users: " + validUsers.stream().map(User::name).toList());
        // Ожидаемый результат: [Alice, Diana]


        // ============================================
        // ЗАДАНИЕ 2: Function — трансформация
        // ============================================
        // TODO: Создай Function<User, String> которая возвращает строку
        //       формата "Name (age) - email"
        //       Пример: "Alice (28) - alice@gmail.com"

        Function<User, String> userToString = null; // заполни

        users.stream()
            .map(userToString)
            .forEach(System.out::println);


        // ============================================
        // ЗАДАНИЕ 3: Method References
        // ============================================
        // TODO: Перепиши лямбды используя method references там где это возможно

        // a) s -> s.toUpperCase()
        Function<String, String> toUpper = s -> s.toUpperCase(); // перепиши

        // b) s -> System.out.println(s)
        Consumer<String> printer = s -> System.out.println(s); // перепиши

        // c) () -> new ArrayList<String>()
        Supplier<List<String>> listMaker = () -> new ArrayList<String>(); // перепиши

        // d) s -> Integer.parseInt(s)
        Function<String, Integer> parser = s -> Integer.parseInt(s); // перепиши

        System.out.println("3. " + toUpper.apply("hello"));
        printer.accept("3. Printer works!");
        System.out.println("3. List: " + listMaker.get());
        System.out.println("3. Parsed: " + parser.apply("42"));


        // ============================================
        // ЗАДАНИЕ 4: andThen / compose
        // ============================================
        // TODO: Создай pipeline из функций:
        //   trim -> toLowerCase -> добавь "user_" в начало

        Function<String, String> trim      = null; // заполни
        Function<String, String> toLower   = null; // заполни
        Function<String, String> addPrefix = null; // заполни

        Function<String, String> normalize = null; // compose trim + toLower + addPrefix

        System.out.println("4. " + normalize.apply("  ALEX  "));   // "user_alex"
        System.out.println("4. " + normalize.apply("  CHARLIE ")); // "user_charlie"


        // ============================================
        // ЗАДАНИЕ 5: Consumer — цепочка
        // ============================================
        // TODO: Создай два Consumer<User>:
        //   - printName: выводит "Name: {name}"
        //   - printEmail: выводит "Email: {email}"
        // Объедини их через andThen и примени к каждому пользователю из validUsers

        Consumer<User> printName  = null; // заполни
        Consumer<User> printEmail = null; // заполни

        System.out.println("5. --- User details ---");
        validUsers.forEach(null); // объедини и используй


        // ============================================
        // ЗАДАНИЕ 6: Supplier — ленивое вычисление
        // ============================================
        // TODO: Напиши метод getOrCompute:
        //   - принимает Optional<String> и Supplier<String>
        //   - возвращает значение из Optional если есть,
        //     иначе вызывает supplier

        Optional<String> present = Optional.of("cached_value");
        Optional<String> empty   = Optional.empty();

        String r1 = getOrCompute(present, () -> "computed_value");
        String r2 = getOrCompute(empty,   () -> "computed_value");
        System.out.println("6. r1=" + r1); // "cached_value"
        System.out.println("6. r2=" + r2); // "computed_value"


        // ============================================
        // ЗАДАНИЕ 7: Собственный Validator
        // ============================================
        // TODO: Создай класс Validator<T> с методами:
        //   - addRule(Predicate<T> rule, String message): добавляет правило
        //   - validate(T value): возвращает List<String> с сообщениями НАРУШЕННЫХ правил
        //
        // Создай валидатор паролей с правилами:
        //   - длина >= 8 символов: "Password too short"
        //   - содержит цифру: "Password must contain a digit"
        //   - содержит заглавную букву: "Must have uppercase letter"

        // Validator<String> validator = new Validator<String>()
        //     .addRule(...)
        //     .addRule(...)
        //     .addRule(...);
        //
        // System.out.println("7a. " + validator.validate("weak"));       // [все три ошибки]
        // System.out.println("7b. " + validator.validate("Str0ngPass!")); // []
    }


    // Метод для задания 6 — реализуй его
    static String getOrCompute(Optional<String> opt, Supplier<String> supplier) {
        return null; // TODO
    }
}

