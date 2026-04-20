# Урок 5: Collections и стандартная библиотека

## 🎯 Цель урока
В Kotlin collections API встроен прямо в язык — не надо Stream API. Операции такие же как в Java Streams, но лаконичнее и без `.stream()` / `.collect()`.

---

## 📚 1. Mutable vs Immutable — явное разделение

```kotlin
// Kotlin разделяет: изменяемые и неизменяемые коллекции — ЭТО ВАЖНО!

// Неизменяемые (read-only view — нельзя add/remove)
val list   = listOf("a", "b", "c")       // List<String>
val set    = setOf(1, 2, 3)              // Set<Int>
val map    = mapOf("a" to 1, "b" to 2)  // Map<String, Int>

// Изменяемые
val mList  = mutableListOf("a", "b")
val mSet   = mutableSetOf(1, 2)
val mMap   = mutableMapOf("a" to 1)

mList.add("c")
mMap["c"] = 3

// list — это не java.util.Collections.unmodifiableList
// Это просто List<T> интерфейс без mutating методов
// Под капотом всё равно ArrayList, просто скрыт мутирующий интерфейс

// Создание из диапазонов
val numbers = (1..10).toList()           // [1, 2, 3, ..., 10]
val evens   = (1..20).filter { it % 2 == 0 }  // [2, 4, 6, ..., 20]
```

---

## 📚 2. Kotlin Collections API vs Java Streams

```kotlin
data class Product(val name: String, val price: Double, val category: String)

val products = listOf(
    Product("Laptop", 1200.0, "Electronics"),
    Product("Phone",   800.0, "Electronics"),
    Product("Desk",    350.0, "Furniture"),
    Product("Chair",   250.0, "Furniture"),
    Product("Lamp",     50.0, "Furniture"),
)

// Java Streams                            Kotlin Collections
// ─────────────────────────────────────────────────────────
products.stream()                       // (не нужно)
  .filter(p -> p.getPrice() > 300)      // products
  .map(Product::getName)                //   .filter { it.price > 300 }
  .sorted()                             //   .map { it.name }
  .collect(toList())                    //   .sorted()
                                        // result готов — это уже List!

// Kotlin — без .stream() и .collect()!
val expensiveNames = products
    .filter  { it.price > 300 }
    .map     { it.name }
    .sorted()

// groupBy — Map<K, List<V>>
val byCategory: Map<String, List<Product>> = products.groupBy { it.category }
byCategory["Electronics"]?.forEach { println(it.name) }

// groupBy + transform значений
val avgPriceByCategory: Map<String, Double> = products
    .groupBy   { it.category }
    .mapValues { (_, items) -> items.map { it.price }.average() }
```

---

## 📚 3. Полезные функции stdlib

```kotlin
val numbers = listOf(3, 1, 4, 1, 5, 9, 2, 6, 5, 3)

// Стандартные агрегаты
numbers.sum()          // 39
numbers.average()      // 3.9
numbers.min()          // 1
numbers.max()          // 9
numbers.count { it > 4 }   // 3

// Поиск
numbers.find    { it > 4 }   // 5 (первый)  — или null
numbers.findLast{ it > 4 }   // 5 (последний) — или null
numbers.first   { it > 4 }   // 5 — или NoSuchElementException
numbers.any     { it > 10 }  // false
numbers.all     { it > 0 }   // true
numbers.none    { it < 0 }   // true

// Трансформации
numbers.distinct()          // [3, 1, 4, 5, 9, 2, 6]  — уникальные
numbers.sorted()            // [1, 1, 2, 3, 3, 4, 5, 5, 6, 9]
numbers.sortedDescending()  // [9, 6, 5, 5, 4, 3, 3, 2, 1, 1]
numbers.reversed()          // [3, 5, 6, 2, 9, 5, 1, 4, 1, 3]
numbers.take(3)             // [3, 1, 4]  — первые 3
numbers.drop(3)             // [1, 5, 9, 2, 6, 5, 3]  — без первых 3
numbers.chunked(3)          // [[3,1,4], [1,5,9], [2,6,5], [3]]

// flatMap — развернуть вложенные списки
val sentences = listOf("hello world", "foo bar baz")
val words = sentences.flatMap { it.split(" ") }
// ["hello", "world", "foo", "bar", "baz"]

// zip — объединить два списка попарно
val names  = listOf("Alice", "Bob", "Charlie")
val scores = listOf(95, 80, 72)
val pairs  = names.zip(scores)              // [(Alice, 95), (Bob, 80), (Charlie, 72)]
val zipped = names.zip(scores) { n, s -> "$n: $s" } // ["Alice: 95", ...]

// partition — разбить на два списка по условию
val (adults, minors) = users.partition { it.age >= 18 }
```

---

## 📚 4. Map операции

```kotlin
val scores = mapOf("Alice" to 95, "Bob" to 80, "Charlie" to 72)

// Доступ
scores["Alice"]             // 95 (Int?)
scores.getValue("Alice")    // 95 (Int) — или NoSuchElementException
scores.getOrDefault("Dave", 0)   // 0
scores.getOrElse("Dave") { 0 }   // 0 (лямбда — lazy)

// Трансформации Map
scores.mapValues { (_, v) -> v + 10 }  // добавить 10 к каждой оценке
scores.mapKeys   { (k, _) -> k.lowercase() }
scores.filter    { (_, v) -> v >= 80 }  // только хорошие оценки
scores.filterKeys { it.startsWith("A") }

// toList / fromList
val list = scores.toList()   // [(Alice, 95), (Bob, 80), ...]
val map  = list.toMap()

// Группировка + агрегация
val wordFrequency = "hello world hello kotlin world hello"
    .split(" ")
    .groupingBy { it }
    .eachCount()   // {hello=3, world=2, kotlin=1}
```

---

## 📚 5. Деструктуризация

```kotlin
// data class — автоматически поддерживает деструктуризацию
data class Point(val x: Int, val y: Int)
val (x, y) = Point(10, 20)

// Map.Entry
for ((key, value) in scores) {
    println("$key scored $value")
}

// Pair и Triple
val pair = Pair("Alex", 30)
val (name, age) = pair

// withIndex()
for ((index, item) in listOf("a", "b", "c").withIndex()) {
    println("$index: $item")
}

// Игнорирование компонентов: _
val (_, score) = Pair("Alice", 95)
```

---

## 📚 6. Sequences — ленивые вычисления (как Java Streams)

```kotlin
// List — все операции выполняются сразу (eager)
// Sequence — ленивые (lazy), как Java Stream — для больших данных

// Eager (List) — создаёт промежуточные списки на каждом шаге
val result = (1..1_000_000)
    .filter { it % 2 == 0 }   // создаёт список из 500_000 элементов
    .map    { it * it }        // ещё один список
    .take(5)                   // и ещё один

// Lazy (Sequence) — обрабатывает по одному элементу
val result2 = (1..1_000_000).asSequence()
    .filter { it % 2 == 0 }   // ленивый
    .map    { it * it }        // ленивый
    .take(5)                   // останавливается как только нашли 5
    .toList()                  // terminal — запускает обработку

// Правило: используй Sequence если:
// - коллекция большая (> 1000 элементов)
// - есть take/find/first — можно рано остановиться
// - длинная цепочка операций
```

---

## 🎯 Практика

Открой файл `exercises/Exercise05Collections.kt` и выполни задания!

---

## ✅ Чек-лист

- [ ] Понимаю разницу `listOf` vs `mutableListOf`, `mapOf` vs `mutableMapOf`
- [ ] Умею цепочки: `filter`, `map`, `groupBy`, `sortedBy`, `flatMap`
- [ ] Знаю агрегаты: `any`, `all`, `none`, `count`, `sumOf`, `maxByOrNull`
- [ ] Умею деструктуризацию `data class` и `Map.Entry`
- [ ] Знаю `zip`, `partition`, `chunked`, `windowed`
- [ ] Понимаю `Sequence` и когда он нужен вместо `List`

---

**Следующий урок:** Coroutines — асинхронность без боли ⚡

