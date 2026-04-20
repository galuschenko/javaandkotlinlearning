# Урок 7: Optional — никаких NullPointerException

## 🎯 Цель урока
Научиться правильно использовать Optional — не как "обёртку от null", а как инструмент для построения безопасных пайплайнов.

---

## 📚 1. Зачем Optional?

```java
// Классическая проблема:
public String getUserEmail(long id) {
    User user = database.findUser(id); // может вернуть null!
    return user.getEmail();            // NullPointerException если user == null
}

// "Защитное" программирование — null-checks везде (ужас):
public String getUserEmail(long id) {
    User user = database.findUser(id);
    if (user == null) return null;
    String email = user.getEmail();
    if (email == null) return null;
    return email.toLowerCase();
}

// С Optional — элегантно:
public Optional<String> getUserEmail(long id) {
    return database.findUser(id)         // Optional<User>
        .map(User::getEmail)             // Optional<String>
        .map(String::toLowerCase);       // Optional<String>
}
```

---

## 📚 2. Создание Optional

```java
// Из значения (не null — иначе NPE)
Optional<String> name = Optional.of("Alex");

// Из null (безопасно)
Optional<String> maybe = Optional.ofNullable(null); // Optional.empty()
Optional<String> maybe2 = Optional.ofNullable("hello"); // Optional.of("hello")

// Пустой
Optional<String> empty = Optional.empty();
```

> ⚠️ **Правило:** Никогда не возвращай `null` из метода, который возвращает `Optional`. Это противоречит самой идее.

---

## 📚 3. Проверка и извлечение значения

```java
Optional<String> opt = Optional.of("Hello");

// Проверка
opt.isPresent(); // true
opt.isEmpty();   // false (Java 11+)

// Получение значения
opt.get();                  // "Hello" ⚠️ бросает NoSuchElementException если пусто!
opt.orElse("default");      // "Hello" (или "default" если пусто)
opt.orElseGet(() -> computeDefault()); // ленивое вычисление fallback
opt.orElseThrow();                     // бросает NoSuchElementException
opt.orElseThrow(() -> new UserNotFoundException("User not found")); // своё исключение

// Выполнить действие если есть
opt.ifPresent(value -> System.out.println("Found: " + value));

// ifPresent или else (Java 9+)
opt.ifPresentOrElse(
    value -> System.out.println("Found: " + value),
    ()    -> System.out.println("Not found")
);
```

---

## 📚 4. Трансформация (map / flatMap / filter)

```java
Optional<User> userOpt = findUser(id);

// map — трансформируем значение внутри Optional
Optional<String> emailOpt = userOpt.map(User::getEmail);
Optional<String> upperEmail = userOpt
    .map(User::getEmail)
    .map(String::toUpperCase);

// filter — условие на значение
Optional<String> longEmail = emailOpt
    .filter(e -> e.length() > 10);

// flatMap — когда трансформация сама возвращает Optional
// (иначе получим Optional<Optional<String>>!)
Optional<String> address = userOpt
    .flatMap(user -> user.getAddress())  // getAddress() -> Optional<String>
    .map(String::trim);
```

---

## 📚 5. or() — альтернативный Optional (Java 9+)

```java
// Если первый пустой — попробуем второй
Optional<User> user = findInCache(id)
    .or(() -> findInDatabase(id))   // ленивый резервный вариант
    .or(() -> Optional.of(User.guest())); // дефолтный гость

// stream() — превратить Optional в Stream (Java 9+)
List<String> names = users.stream()
    .map(user -> user.getEmail())    // Stream<Optional<String>>
    .flatMap(Optional::stream)       // Stream<String> — только непустые!
    .collect(Collectors.toList());
```

---

## 📚 6. Антипаттерны — как НЕ надо использовать Optional

```java
// ❌ Плохо: используем как null-check — теряем всю пользу
Optional<String> opt = findName();
if (opt.isPresent()) {
    String name = opt.get(); // то же самое что if (name != null)!
}
// ✅ Хорошо:
findName().ifPresent(name -> process(name));

// ❌ Плохо: Optional в полях класса (сериализация, производительность)
class User {
    private Optional<String> middleName; // НЕТ!
}
// ✅ Хорошо: Optional только как возвращаемый тип метода
public Optional<String> getMiddleName() { ... }

// ❌ Плохо: Optional в параметрах метода
void process(Optional<String> name) { ... } // НЕТ!
// ✅ Хорошо: перегрузка или @Nullable
void process(String name) { ... }
void process() { ... }

// ❌ Плохо: Optional для примитивов (boxing overhead)
Optional<Integer> count = Optional.of(42);
// ✅ Хорошо: специализированные классы
OptionalInt count = OptionalInt.of(42);
OptionalLong bigNum = OptionalLong.of(100L);
OptionalDouble price = OptionalDouble.of(9.99);
```

---

## 📚 7. Реальный пример: безопасная цепочка

```java
// Задача: получить город пользователя или "Unknown"
// User -> Address -> City -> String

// Без Optional (классический null-hell):
String city = "Unknown";
User user = userRepository.findById(id);
if (user != null) {
    Address address = user.getAddress();
    if (address != null) {
        City cityObj = address.getCity();
        if (cityObj != null) {
            city = cityObj.getName();
        }
    }
}

// С Optional — элегантно и безопасно:
String city = userRepository.findById(id)    // Optional<User>
    .flatMap(User::getAddress)               // Optional<Address>
    .flatMap(Address::getCity)               // Optional<City>
    .map(City::getName)                      // Optional<String>
    .orElse("Unknown");                      // String
```

---

## 🎯 Практика

Открой файл `exercises/Exercise07Optional.java` и выполни задания!

---

## ✅ Чек-лист

- [ ] Знаю три способа создания Optional (of/ofNullable/empty)
- [ ] Использую orElseGet вместо orElse для дорогих вычислений
- [ ] Умею строить цепочки через map/flatMap/filter
- [ ] Использую ifPresentOrElse вместо isPresent() + get()
- [ ] Знаю Optional::stream для работы со списками
- [ ] Понимаю когда Optional использовать НЕЛЬЗЯ (поля, параметры, примитивы)

---

**Следующий урок:** Что такое Spring и зачем он нужен 🌱

