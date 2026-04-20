# Урок 1: Быстрое освежение Java

## 🎯 Цель урока
Вспомнить ключевые элементы Java — типы, объекты, циклы, методы. Коротко и по делу.

---

## 📚 1. Типы данных

### Примитивы
```java
int age = 25;               // целое число (32 бита)
long bigNumber = 10_000_000L; // большое целое (64 бита)
double price = 99.99;       // число с плавающей точкой
boolean isActive = true;    // булево
char letter = 'A';          // символ
```

### Строки (String — это объект!)
```java
String name = "Alex";
String greeting = "Hello, " + name + "!";              // конкатенация
String formatted = String.format("Hello, %s!", name);  // форматирование
String modern = "Hello, %s!".formatted(name);          // Java 15+

// Полезные методы
name.length();          // 4
name.toUpperCase();     // "ALEX"
name.contains("le");   // true
name.replace("A", "a"); // "alex"
name.trim();            // убрать пробелы по краям
name.split(",");        // разбить в массив
```

### Var (Java 10+) — вывод типов
```java
var list = new ArrayList<String>();  // компилятор сам знает тип
var name = "Alex";                   // String
var count = 42;                      // int
// Работает только для локальных переменных!
```

---

## 📚 2. Массивы и коллекции

```java
// Массив — фиксированный размер
int[] numbers = {1, 2, 3, 4, 5};
String[] names = new String[3];
names[0] = "Alex";

// List — динамический
List<String> list = new ArrayList<>();
list.add("Alex");
list.add("Bob");
list.remove("Alex");
list.size();        // 1
list.get(0);        // "Bob"
list.contains("Bob"); // true

// Map — ключ-значение
Map<String, Integer> scores = new HashMap<>();
scores.put("Alex", 95);
scores.put("Bob", 87);
scores.get("Alex");         // 95
scores.containsKey("Bob");  // true
scores.getOrDefault("Sam", 0); // 0

// Set — уникальные значения
Set<String> unique = new HashSet<>();
unique.add("apple");
unique.add("apple"); // дубликат - не добавится
unique.size();       // 1
```

---

## 📚 3. Управление потоком

```java
// If-else
if (age >= 18) {
    System.out.println("Взрослый");
} else if (age >= 12) {
    System.out.println("Подросток");
} else {
    System.out.println("Ребёнок");
}

// Тернарный оператор
String label = age >= 18 ? "Взрослый" : "Ребёнок";

// Switch Expression (Java 14+) — гораздо лучше старого!
String day = "MONDAY";
String type = switch (day) {
    case "MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY" -> "Будний";
    case "SATURDAY", "SUNDAY" -> "Выходной";
    default -> "Неизвестно";
};
```

### Циклы
```java
// For
for (int i = 0; i < 5; i++) {
    System.out.println(i);
}

// For-each
List<String> names = List.of("Alex", "Bob", "Sam");
for (String name : names) {
    System.out.println(name);
}

// While
int count = 0;
while (count < 5) {
    count++;
}

// Современный способ — forEach (лямбда)
names.forEach(name -> System.out.println(name));
names.forEach(System.out::println); // ещё короче — method reference
```

---

## 📚 4. Методы

```java
// Обычный метод
public static int add(int a, int b) {
    return a + b;
}

// Перегрузка (overloading) — одно имя, разные параметры
public static int add(int a, int b, int c) {
    return a + b + c;
}

// Varargs — переменное число аргументов
public static int sum(int... numbers) {
    int total = 0;
    for (int n : numbers) {
        total += n;
    }
    return total;
}
sum(1, 2, 3, 4, 5); // можно передать сколько угодно

// Generic метод
public static <T> List<T> repeat(T item, int times) {
    List<T> result = new ArrayList<>();
    for (int i = 0; i < times; i++) {
        result.add(item);
    }
    return result;
}
```

---

## 📚 5. Исключения

```java
// Checked исключения — обязательно обрабатывать
try {
    String text = Files.readString(Path.of("file.txt"));
} catch (IOException e) {
    System.err.println("Файл не найден: " + e.getMessage());
} finally {
    System.out.println("Это выполнится всегда");
}

// Unchecked (RuntimeException) — не обязательно ловить
int[] arr = {1, 2, 3};
arr[10]; // ArrayIndexOutOfBoundsException — программист виноват

// Собственное исключение
class InsufficientFundsException extends RuntimeException {
    public InsufficientFundsException(String message) {
        super(message);
    }
}

// Try-with-resources — автоматически закрывает ресурсы
try (BufferedReader reader = new BufferedReader(new FileReader("file.txt"))) {
    String line = reader.readLine();
} catch (IOException e) {
    e.printStackTrace();
}
```

---

## ✅ Чек-лист

- [ ] Знаю все примитивные типы и их размеры
- [ ] Умею работать с String — основные методы
- [ ] Использую `var` для локальных переменных
- [ ] Знаю List, Map, Set — основные операции
- [ ] Умею писать switch expression (Java 14+)
- [ ] Понимаю разницу между checked и unchecked exceptions
- [ ] Знаю varargs и перегрузку методов

---

**Следующий урок:** ООП в Java — интересные фишки 🚀

