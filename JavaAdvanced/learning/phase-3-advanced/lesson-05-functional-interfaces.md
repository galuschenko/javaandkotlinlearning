# Урок 5: Functional Interfaces — Predicate, Function, Consumer, Supplier

## 🎯 Цель урока
Понять функциональные интерфейсы — строительные блоки для лямбд и Stream API. Научиться писать гибкий, переиспользуемый код без лишних классов.

---

## 📚 1. Что такое Functional Interface?

**Функциональный интерфейс** — интерфейс ровно с **одним абстрактным методом**. Его можно выразить лямбдой.

```java
@FunctionalInterface  // Аннотация опциональна, но помогает компилятору
public interface Greeting {
    String greet(String name); // единственный абстрактный метод
}

// Старый способ — анонимный класс (громоздко)
Greeting g1 = new Greeting() {
    @Override
    public String greet(String name) {
        return "Hello, " + name;
    }
};

// Лямбда (Java 8+) — то же самое, но красиво
Greeting g2 = name -> "Hello, " + name;

System.out.println(g2.greet("Alex")); // Hello, Alex
```

В `java.util.function` уже есть готовые функциональные интерфейсы для всех случаев жизни.

---

## 📚 2. Predicate\<T\> — «вопрос с ответом да/нет»

```java
// Контракт: T -> boolean
Predicate<String> isLong    = s -> s.length() > 5;
Predicate<Integer> isEven   = n -> n % 2 == 0;
Predicate<String> notEmpty  = s -> !s.isEmpty();

isLong.test("Hello");        // false
isLong.test("Alexander");    // true

// Комбинирование предикатов!
Predicate<String> isLongAndNotEmpty = isLong.and(notEmpty);
Predicate<String> isLongOrShort     = isLong.or(s -> s.length() < 2);
Predicate<String> isShort           = isLong.negate(); // противоположный

// Практический пример — фильтрация с составными условиями
List<String> names = List.of("Al", "Alexander", "Bob", "Christopher", "Eve");
Predicate<String> startsWithA = s -> s.startsWith("A");
Predicate<String> longName    = s -> s.length() > 5;

List<String> result = names.stream()
    .filter(startsWithA.and(longName))
    .collect(Collectors.toList()); // [Alexander]
```

### Predicate.not() — Java 11+
```java
List<String> nonEmpty = list.stream()
    .filter(Predicate.not(String::isEmpty)) // красивее, чем s -> !s.isEmpty()
    .collect(Collectors.toList());
```

---

## 📚 3. Function\<T, R\> — «трансформация»

```java
// Контракт: T -> R
Function<String, Integer> strLength  = String::length;
Function<String, String>  toUpper    = String::toUpperCase;
Function<Integer, String> intToStr   = Object::toString;

strLength.apply("Hello"); // 5
toUpper.apply("hello");   // "HELLO"

// Цепочка функций (compose / andThen)
Function<String, String> trim   = String::trim;
Function<String, String> upper  = String::toUpperCase;

// andThen: сначала trim, потом upper
Function<String, String> trimThenUpper = trim.andThen(upper);
trimThenUpper.apply("  hello  "); // "HELLO"

// compose: сначала upper, потом trim (обратный порядок)
Function<String, String> upperThenTrim = trim.compose(upper);
```

### UnaryOperator\<T\> — Function где T = R
```java
// Когда вход и выход одного типа
UnaryOperator<String> trim    = String::trim;
UnaryOperator<Integer> double_ = n -> n * 2;

UnaryOperator<String> normalize = trim.andThen(String::toLowerCase);
normalize.apply("  HELLO  "); // "hello"
```

### BiFunction\<T, U, R\> — два аргумента
```java
BiFunction<String, Integer, String> repeat = (s, n) -> s.repeat(n);
repeat.apply("ha", 3); // "hahaha"
```

---

## 📚 4. Consumer\<T\> — «делает что-то, ничего не возвращает»

```java
// Контракт: T -> void
Consumer<String> print    = System.out::println;
Consumer<String> logError = msg -> System.err.println("[ERROR] " + msg);

print.accept("Hello!");

// Цепочка consumer-ов
Consumer<String> printAndLog = print.andThen(logError);
printAndLog.accept("Something happened"); // выводит в stdout И в stderr

// В stream.forEach
List<String> names = List.of("Alice", "Bob");
names.forEach(print);        // Alice, Bob
names.forEach(System.out::println); // то же самое
```

### BiConsumer\<T, U\> — два аргумента
```java
BiConsumer<String, Integer> printWithIndex =
    (name, idx) -> System.out.println(idx + ": " + name);

Map<String, Integer> scores = Map.of("Alice", 95, "Bob", 87);
scores.forEach((name, score) ->
    System.out.println(name + " -> " + score)
);
```

---

## 📚 5. Supplier\<T\> — «фабрика без аргументов»

```java
// Контракт: () -> T
Supplier<String>   hello   = () -> "Hello!";
Supplier<List<String>> newList = ArrayList::new;
Supplier<LocalDate> today  = LocalDate::now;

hello.get();    // "Hello!"
newList.get();  // новый пустой ArrayList каждый раз
today.get();    // текущая дата

// Ленивое вычисление (не вычисляем если не нужно)
Optional<String> result = Optional.empty();
String value = result.orElseGet(() -> expensiveComputation()); // Supplier!
// expensiveComputation() вызовется ТОЛЬКО если result пустой
```

---

## 📚 6. Method References — лямбды ещё короче

Вместо `x -> x.method()` можно писать `Class::method`:

```java
// 4 вида method references:

// 1. Статический метод: ClassName::staticMethod
Function<String, Integer> parseInt = Integer::parseInt;
parseInt.apply("42"); // 42

// 2. Метод экземпляра (конкретного объекта): instance::method
String prefix = "Hello, ";
Function<String, String> addPrefix = prefix::concat;
addPrefix.apply("World"); // "Hello, World"

// 3. Метод экземпляра (произвольного объекта класса): ClassName::instanceMethod
Function<String, String> toUpper = String::toUpperCase; // s -> s.toUpperCase()
Predicate<String> isEmpty = String::isEmpty;             // s -> s.isEmpty()
Function<String, Integer> length = String::length;       // s -> s.length()

// 4. Конструктор: ClassName::new
Supplier<ArrayList<String>> listFactory = ArrayList::new; // () -> new ArrayList<>()
Function<String, StringBuilder> sbFactory = StringBuilder::new; // s -> new StringBuilder(s)
```

---

## 📚 7. Свои функциональные интерфейсы

Иногда стандартных не хватает:

```java
// Например, нужна функция которая может бросить исключение
@FunctionalInterface
public interface ThrowingFunction<T, R> {
    R apply(T t) throws Exception;

    // Оборачиваем в Function (без checked exception)
    static <T, R> Function<T, R> wrap(ThrowingFunction<T, R> f) {
        return t -> {
            try {
                return f.apply(t);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };
    }
}

// Использование — читаем файлы через stream без try-catch в лямбде!
List<String> contents = paths.stream()
    .map(ThrowingFunction.wrap(Files::readString))
    .collect(Collectors.toList());
```

---

## 📚 8. Реальный пример — цепочка валидации

```java
public class Validator<T> {
    private final List<Predicate<T>> rules = new ArrayList<>();

    public Validator<T> addRule(Predicate<T> rule) {
        rules.add(rule);
        return this; // цепочка!
    }

    public boolean validate(T value) {
        return rules.stream().allMatch(rule -> rule.test(value));
    }
}

// Использование
Validator<String> passwordValidator = new Validator<String>()
    .addRule(s -> s.length() >= 8)
    .addRule(s -> s.matches(".*[A-Z].*"))      // хотя бы одна заглавная
    .addRule(s -> s.matches(".*[0-9].*"))      // хотя бы одна цифра
    .addRule(s -> s.matches(".*[!@#$%].*"));   // хотя бы один спецсимвол

passwordValidator.validate("weak");        // false
passwordValidator.validate("Strong1!pass"); // true
```

---

## 🎯 Практика

Открой файл `exercises/Exercise05Functional.java` и выполни задания!

---

## ✅ Чек-лист

- [ ] Понимаю что такое Functional Interface
- [ ] Умею использовать Predicate и комбинировать через and/or/negate
- [ ] Умею использовать Function и составлять цепочки через andThen/compose
- [ ] Знаю Consumer, Supplier и их Bi-варианты
- [ ] Умею все 4 вида Method References
- [ ] Могу написать свой функциональный интерфейс

---

**Следующий урок:** Concurrency — Threads, Future, CompletableFuture 🧵

