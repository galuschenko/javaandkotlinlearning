# Урок 4: Generics — обобщённое программирование

## 🎯 Цель урока
Понять дженерики от основ до wildcards. Без этого невозможно грамотно работать с коллекциями, Stream API и писать переиспользуемый код.

---

## 📚 1. Зачем нужны Generics?

### Проблема без дженериков (Java 1.4 и раньше):
```java
// Без дженериков — список хранит Object
List list = new ArrayList();
list.add("Hello");
list.add(42);        // компилятор не против!

String s = (String) list.get(0); // нужен явный каст
String s2 = (String) list.get(1); // ClassCastException в рантайме! 💥
```
Ошибки находились только во время выполнения программы. Catastrophic.

### С дженериками — ошибки на этапе компиляции:
```java
List<String> list = new ArrayList<>();
list.add("Hello");
list.add(42);        // ❌ ОШИБКА КОМПИЛЯЦИИ — компилятор не пустит!

String s = list.get(0); // каст не нужен, тип известен компилятору
```
**Дженерики = типобезопасность + читаемость + переиспользование кода.**

---

## 📚 2. Generic класс — пишем сами

```java
// T — это параметр типа (Type Parameter). Имя может быть любым, но конвенции:
// T — Type (общий)
// E — Element (элемент коллекции)
// K, V — Key, Value (для Map)
// R — Result (возвращаемое значение)
// N — Number

public class Box<T> {
    private T value;

    public Box(T value) {
        this.value = value;
    }

    public T get() {
        return value;
    }

    public <R> Box<R> map(Function<T, R> mapper) {
        return new Box<>(mapper.apply(this.value));
    }

    @Override
    public String toString() {
        return "Box[" + value + "]";
    }
}

// Использование
Box<String>  strBox  = new Box<>("Hello");
Box<Integer> intBox  = new Box<>(42);
Box<List<String>> listBox = new Box<>(List.of("a", "b")); // вложенные дженерики!

String s = strBox.get();  // String — без кастов
int n    = intBox.get();  // Integer -> int (автоunboxing)

Box<Integer> lengthBox = strBox.map(String::length); // Box<Integer>
System.out.println(lengthBox); // Box[5]
```

### Generic с несколькими параметрами:
```java
public class Pair<A, B> {
    private final A first;
    private final B second;

    public Pair(A first, B second) {
        this.first = first;
        this.second = second;
    }

    public A getFirst()  { return first; }
    public B getSecond() { return second; }

    // Фабричный метод — удобнее конструктора
    public static <A, B> Pair<A, B> of(A first, B second) {
        return new Pair<>(first, second);
    }

    public Pair<B, A> swap() {
        return new Pair<>(second, first);
    }
}

Pair<String, Integer> p = Pair.of("Age", 30);
System.out.println(p.getFirst());   // "Age"
System.out.println(p.getSecond());  // 30
Pair<Integer, String> swapped = p.swap();
```

---

## 📚 3. Generic метод

Метод может быть обобщённым независимо от класса:

```java
public class Utils {

    // <T> перед возвращаемым типом — объявление параметра типа
    public static <T> List<T> repeat(T item, int times) {
        List<T> result = new ArrayList<>();
        for (int i = 0; i < times; i++) {
            result.add(item);
        }
        return result;
    }

    // Несколько параметров типа
    public static <K, V> Map<V, K> invertMap(Map<K, V> map) {
        Map<V, K> inverted = new HashMap<>();
        map.forEach((k, v) -> inverted.put(v, k));
        return inverted;
    }

    // Возвращает первый не-null элемент
    @SafeVarargs
    public static <T> T firstNonNull(T... values) {
        for (T value : values) {
            if (value != null) return value;
        }
        throw new NoSuchElementException("All values are null");
    }
}

// Компилятор выводит тип сам (type inference)
List<String> words  = Utils.repeat("Hello", 3);   // [Hello, Hello, Hello]
List<Integer> nums  = Utils.repeat(42, 5);         // [42, 42, 42, 42, 42]

Map<String, Integer> scores = Map.of("Alice", 95, "Bob", 87);
Map<Integer, String> inverted = Utils.invertMap(scores); // {95=Alice, 87=Bob}

String result = Utils.firstNonNull(null, null, "found!"); // "found!"
```

---

## 📚 4. Bounded Type Parameters — ограничения типа

Иногда нужно, чтобы тип был не любым, а только подтипом чего-то:

```java
// <T extends Number> — T должен быть Number или его наследником
// (Integer, Double, Long, BigDecimal — все подходят)
public static <T extends Number> double sum(List<T> numbers) {
    return numbers.stream()
        .mapToDouble(Number::doubleValue)
        .sum();
}

sum(List.of(1, 2, 3));        // 6.0 (List<Integer>)
sum(List.of(1.5, 2.5));       // 4.0 (List<Double>)
// sum(List.of("a", "b"));    // ❌ String не extends Number

// Множественные ограничения (первое может быть классом, остальные — только интерфейсы)
public <T extends Comparable<T> & Cloneable> T max(T a, T b) {
    return a.compareTo(b) >= 0 ? a : b;
}
```

---

## 📚 5. Wildcards — подстановочные знаки

Wildcards — это специальный вид параметра типа для ситуаций, когда тип неизвестен.

### `?` — неограниченный wildcard (любой тип)
```java
// Метод просто выводит список — не важно какого типа
public static void printAll(List<?> list) {
    for (Object item : list) {
        System.out.println(item);
    }
}

printAll(List.of(1, 2, 3));     // работает
printAll(List.of("a", "b"));   // тоже работает
```

### `? extends T` — верхняя граница (Producer)
```java
// "Список T или любого наследника T"
// Читай: я ПОЛУЧАЮ данные из этого списка

public static double sumNumbers(List<? extends Number> numbers) {
    return numbers.stream().mapToDouble(Number::doubleValue).sum();
}

sumNumbers(List.of(1, 2, 3));       // List<Integer> ✅
sumNumbers(List.of(1.5, 2.5));     // List<Double> ✅
sumNumbers(List.of(1L, 2L));       // List<Long> ✅

// ❌ НО: нельзя добавлять в такой список!
List<? extends Number> nums = new ArrayList<Integer>();
nums.add(1); // ❌ Ошибка компиляции — компилятор не знает ТОЧНЫЙ тип
```

### `? super T` — нижняя граница (Consumer)
```java
// "Список T или любого родителя T"
// Читай: я КЛАДУ данные в этот список

public static void addNumbers(List<? super Integer> list) {
    list.add(1);    // ✅ Integer подходит
    list.add(2);    // ✅
    list.add(3);    // ✅
}

List<Integer> ints   = new ArrayList<>();
List<Number>  nums   = new ArrayList<>();
List<Object>  objs   = new ArrayList<>();

addNumbers(ints);  // ✅
addNumbers(nums);  // ✅ Number - super Integer
addNumbers(objs);  // ✅ Object - super Integer

// List<Double> — НЕТ, Double не является super Integer
```

---

## 📚 6. PECS — запомни навсегда

**PECS = Producer Extends, Consumer Super**

```
Если список ПРОИЗВОДИТ данные (ты из него читаешь) → используй <? extends T>
Если список ПОТРЕБЛЯЕТ данные (ты в него пишешь)   → используй <? super T>
```

Классический пример — метод `Collections.copy`:
```java
// source производит (мы читаем) → extends
// dest потребляет (мы пишем)    → super
public static <T> void copy(List<? super T> dest, List<? extends T> source) {
    for (T item : source) {
        dest.add(item);
    }
}

List<Integer> source = List.of(1, 2, 3);
List<Number> dest = new ArrayList<>();
copy(dest, source); // Integer extends Number — работает!
```

---

## 📚 7. Type Erasure — что происходит в рантайме

Дженерики в Java реализованы через **стирание типов** (type erasure). В байт-коде параметр типа заменяется на `Object` (или на границу ограничения):

```java
// Исходный код:
Box<String> box = new Box<>("Hello");
String s = box.get();

// После компиляции (примерно):
Box box = new Box("Hello");       // T → Object
String s = (String) box.get();    // компилятор добавляет каст автоматически
```

### Последствия type erasure:
```java
// ❌ Нельзя проверить тип в рантайме:
if (list instanceof List<String>) { } // ошибка компиляции!
if (list instanceof List<?>)      { } // ✅ так можно

// ❌ Нельзя создать массив дженерика:
T[] arr = new T[10]; // ошибка компиляции

// ✅ Нужно так (через Object и каст):
@SuppressWarnings("unchecked")
T[] arr = (T[]) new Object[10];

// ❌ Нельзя использовать примитивы как параметр типа:
List<int> list; // ошибка! Только List<Integer>
```

---

## 📚 8. Generic интерфейс

```java
// Интерфейс с параметром типа — основа всей Collections Framework
public interface Repository<T, ID> {
    Optional<T> findById(ID id);
    List<T> findAll();
    T save(T entity);
    void delete(ID id);
}

// Реализация: конкретизируем параметры типа
public class UserRepository implements Repository<User, Long> {
    private Map<Long, User> storage = new HashMap<>();

    @Override
    public Optional<User> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<User> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public User save(User user) {
        storage.put(user.getId(), user);
        return user;
    }

    @Override
    public void delete(Long id) {
        storage.remove(id);
    }
}

// Или оставить параметр открытым (generic класс реализует generic интерфейс):
public class InMemoryRepository<T extends Identifiable<ID>, ID>
        implements Repository<T, ID> {
    private Map<ID, T> storage = new HashMap<>();
    // ... реализация
}
```

---

## 📚 9. Generics и Stream API

Весь Stream API построен на дженериках:
```java
// Stream<T> — стрим элементов типа T
// filter  принимает Predicate<? super T>
// map     принимает Function<? super T, ? extends R>, возвращает Stream<R>
// collect принимает Collector<? super T, A, R>

List<Integer> numbers = List.of(1, 2, 3, 4, 5, 6);

// Всё это работает благодаря дженерикам:
List<String> result = numbers.stream()       // Stream<Integer>
    .filter(n -> n % 2 == 0)                 // Stream<Integer>  (Predicate<Integer>)
    .map(n -> "Number: " + n)                // Stream<String>   (Function<Integer, String>)
    .collect(Collectors.toList());            // List<String>

// Компилятор знает тип на каждом шаге — безопасность на этапе компиляции!
```

---

## 🎯 Краткая шпаргалка

| Синтаксис | Читается как | Когда использовать |
|-----------|--------------|-------------------|
| `<T>` | "любой тип T" | Generic класс/метод |
| `<T extends Foo>` | "T — это Foo или наследник" | Нужны методы Foo |
| `<?>` | "неизвестный тип" | Только чтение, тип не важен |
| `<? extends Foo>` | "Foo или наследник" | Читаешь из коллекции (PRODUCER) |
| `<? super Foo>` | "Foo или родитель" | Пишешь в коллекцию (CONSUMER) |

---

## ✅ Чек-лист

- [ ] Понимаю зачем нужны дженерики (типобезопасность без кастов)
- [ ] Умею написать generic класс и generic метод
- [ ] Знаю конвенции именования: T, E, K, V, R, N
- [ ] Понимаю bounded type parameters (`<T extends Number>`)
- [ ] Знаю разницу `? extends T` и `? super T` (PECS)
- [ ] Понимаю type erasure и его ограничения
- [ ] Умею писать generic интерфейс с реализацией

---

**Следующий урок:** Stream API — декларативная обработка данных 🌊

