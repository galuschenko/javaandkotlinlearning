# Урок 4: Stream API — декларативная обработка данных

## 🎯 Цель урока
Освоить Stream API — мощнейший инструмент Java 8+ для работы с коллекциями. Научиться писать чисто, лаконично и функционально.

---

## 📚 0. Stream API и функциональные интерфейсы — неразрывная связь

Прежде чем погружаться в стримы, важно понять: **каждый оператор стрима принимает функциональный интерфейс**. Это и есть лямбды!

```java
// filter  принимает Predicate<T>     — функция T → boolean
stream.filter(n -> n > 0)              // Predicate<Integer>
stream.filter(String::isEmpty)         // Predicate<String>

// map     принимает Function<T, R>   — функция T → R
stream.map(s -> s.toUpperCase())       // Function<String, String>
stream.map(String::length)             // Function<String, Integer>

// forEach принимает Consumer<T>      — функция T → void
stream.forEach(System.out::println)    // Consumer<String>

// Предикаты можно комбинировать ДО стрима — мощнее и читаемее!
Predicate<String> isLong     = s -> s.length() > 5;
Predicate<String> startsWithA = s -> s.startsWith("A");

stream.filter(isLong.and(startsWithA)) // AND — оба условия
stream.filter(isLong.or(startsWithA))  // OR  — хотя бы одно
stream.filter(isLong.negate())         // NOT — инверсия
```

> Подробно про все функциональные интерфейсы (Predicate, Function, Consumer, Supplier) — в следующем уроке.

---

## 📚 1. Что такое Stream?

Stream — это **конвейер обработки данных**. Не коллекция, не хранилище — это пайплайн операций над данными.

### Аналогия 🏭
Завод с конвейерной лентой:
- **Источник** (лента) → данные поступают
- **Промежуточные операции** (рабочие) → фильтруют, трансформируют
- **Терминальная операция** (финальный рабочий) → собирают результат

```java
List<String> names = List.of("Alice", "Bob", "Charlie", "David", "Eve");

// Императивный стиль (старый способ):
List<String> result = new ArrayList<>();
for (String name : names) {
    if (name.length() > 3) {
        result.add(name.toUpperCase());
    }
}
Collections.sort(result);

// Декларативный стиль (Stream):
List<String> result = names.stream()
    .filter(name -> name.length() > 3)
    .map(String::toUpperCase)
    .sorted()
    .collect(Collectors.toList());
```

Стрим читается **как предложение**: "Возьми имена, оставь длиннее 3 букв, переведи в верхний регистр, отсортируй, собери в список."

---

## 📚 2. Источники Stream

```java
// Из коллекции
List<Integer> list = List.of(1, 2, 3, 4, 5);
Stream<Integer> fromList = list.stream();

// Из массива
String[] arr = {"a", "b", "c"};
Stream<String> fromArray = Arrays.stream(arr);

// Из значений напрямую
Stream<String> direct = Stream.of("x", "y", "z");

// Бесконечный стрим (осторожно!)
Stream<Integer> infinite = Stream.iterate(0, n -> n + 2); // 0, 2, 4, 6, ...
Stream<Double> random = Stream.generate(Math::random);

// Числовые специализированные стримы (без boxing overhead!)
IntStream numbers = IntStream.range(1, 6);       // 1, 2, 3, 4, 5
IntStream rangeClosed = IntStream.rangeClosed(1, 5); // то же самое
LongStream longs = LongStream.of(100L, 200L, 300L);
```

---

## 📚 3. Промежуточные операции (lazy!)

> ⚡ Промежуточные операции **ленивые** — они не выполняются, пока не будет вызвана терминальная!

### filter — фильтрация
```java
List<Integer> evens = numbers.stream()
    .filter(n -> n % 2 == 0)  // только чётные
    .collect(Collectors.toList());
```

### map — трансформация
```java
List<String> names = users.stream()
    .map(User::getName)       // User -> String
    .collect(Collectors.toList());

// mapToInt — для числовых операций (без boxing)
int totalAge = users.stream()
    .mapToInt(User::getAge)
    .sum();
```

### flatMap — "разворачивает" вложенные коллекции
```java
// Есть список заказов, у каждого заказа список товаров
List<Order> orders = ...;
List<Product> allProducts = orders.stream()
    .flatMap(order -> order.getProducts().stream()) // List<List<Product>> -> List<Product>
    .collect(Collectors.toList());
```

### distinct, sorted, limit, skip
```java
List<Integer> processed = Stream.of(3, 1, 4, 1, 5, 9, 2, 6, 5)
    .distinct()      // убираем дубликаты: 3,1,4,5,9,2,6
    .sorted()        // сортируем: 1,2,3,4,5,6,9
    .skip(2)         // пропускаем первые 2: 3,4,5,6,9
    .limit(3)        // берём только 3: 3,4,5
    .collect(Collectors.toList()); // [3, 4, 5]
```

### peek — "подглядываем" (для дебага)
```java
List<String> result = names.stream()
    .peek(n -> System.out.println("Before filter: " + n))
    .filter(n -> n.length() > 3)
    .peek(n -> System.out.println("After filter: " + n))
    .collect(Collectors.toList());
// Отличный способ дебажить пайплайн!
```

---

## 📚 4. Терминальные операции (запускают выполнение)

### collect — собираем результат
```java
// В список
List<String> list = stream.collect(Collectors.toList());
// Java 16+ короче:
List<String> list = stream.toList(); // immutable

// В Set
Set<String> set = stream.collect(Collectors.toSet());

// В Map
Map<String, Integer> nameToAge = users.stream()
    .collect(Collectors.toMap(
        User::getName,  // ключ
        User::getAge    // значение
    ));

// Группировка!
Map<String, List<User>> byDepartment = users.stream()
    .collect(Collectors.groupingBy(User::getDepartment));

// Группировка с подсчётом
Map<String, Long> countByDepartment = users.stream()
    .collect(Collectors.groupingBy(User::getDepartment, Collectors.counting()));

// В строку через joining
String joined = names.stream()
    .collect(Collectors.joining(", ", "[", "]")); // "[Alice, Bob, Charlie]"
```

### forEach, count, anyMatch, allMatch, noneMatch
```java
stream.forEach(System.out::println);

long count = stream.filter(n -> n > 5).count();

boolean anyAdults = users.stream().anyMatch(u -> u.getAge() >= 18);   // хоть один?
boolean allAdults = users.stream().allMatch(u -> u.getAge() >= 18);   // все?
boolean noneMinors = users.stream().noneMatch(u -> u.getAge() < 18);  // никого?
```

### reduce — свёртка
```java
// Сумма всех элементов
Optional<Integer> sum = Stream.of(1, 2, 3, 4, 5)
    .reduce((a, b) -> a + b); // 15

// С начальным значением
int sum = Stream.of(1, 2, 3, 4, 5)
    .reduce(0, Integer::sum); // 15

// Произведение
int product = Stream.of(1, 2, 3, 4, 5)
    .reduce(1, (a, b) -> a * b); // 120
```

### findFirst, findAny, min, max
```java
Optional<String> first = names.stream()
    .filter(n -> n.startsWith("A"))
    .findFirst();

Optional<Integer> max = numbers.stream().max(Integer::compareTo);
Optional<Integer> min = numbers.stream().min(Comparator.naturalOrder());
```

---

## 📚 5. Optional — антидот от NullPointerException

```java
Optional<String> name = Optional.of("Alex");
Optional<String> empty = Optional.empty();
Optional<String> nullable = Optional.ofNullable(null); // не бросит NPE

// Использование
name.isPresent();          // true
name.get();                // "Alex" (опасно без isPresent!)
name.orElse("Default");    // "Alex" (или default если пусто)
name.orElseGet(() -> computeDefault()); // ленивое вычисление
name.orElseThrow(() -> new RuntimeException("Not found"));

// Трансформация
name.map(String::toUpperCase)   // Optional<String> "ALEX"
    .filter(n -> n.length() > 2) // Optional<String> (не пусто)
    .ifPresent(System.out::println); // выводит "ALEX"
```

---

## 📚 6. Параллельные стримы

```java
// Просто добавь .parallel()!
long count = largeList.parallelStream()
    .filter(n -> n % 2 == 0)
    .count();

// Или конвертируй обычный стрим
stream.parallel().map(...).collect(...);
```
⚠️ Параллельные стримы не всегда быстрее — они эффективны только для **большого объёма данных** и **CPU-bound операций**. Для IO-bound — лучше CompletableFuture.

---

## 🎯 Практика

Открой файл `exercises/Exercise04Streams.java` и выполни задания!

---

## ✅ Чек-лист

- [ ] Понимаю разницу между промежуточными и терминальными операциями
- [ ] Умею использовать filter, map, flatMap
- [ ] Знаю collect с groupingBy, toMap, joining
- [ ] Понимаю Optional и использую его вместо null
- [ ] Умею использовать reduce для агрегации
- [ ] Знаю когда (и когда НЕ) использовать parallel streams

---

**Следующий урок:** Functional Interfaces — Predicate, Function, Consumer и Method References 🧩

