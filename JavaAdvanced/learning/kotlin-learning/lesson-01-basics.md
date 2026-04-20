# Урок 1: Kotlin для Java-разработчика — Синтаксис и основы

## 🎯 Цель урока
Быстро освоить синтаксис Kotlin через прямое сравнение с Java. Ты уже знаешь Java — большинство концепций те же, синтаксис другой.

---

## 📚 1. val / var — вместо final и обычных переменных

```kotlin
// Java
final String name = "Alex";  // неизменяемая
String city = "Moscow";      // изменяемая

// Kotlin — лаконичнее
val name = "Alex"    // val = final (неизменяемая ссылка)
var city = "Moscow"  // var = обычная переменная

city = "SPb"   // OK
name = "Bob"   // ❌ Ошибка компиляции

// Тип выводится автоматически (type inference)
val count = 42          // Int — вывелся автоматически
val price = 9.99        // Double
val flag  = true        // Boolean

// Или указывай явно если нужно
val count: Int = 42
val items: List<String> = listOf("a", "b")
```

> **Правило**: всегда начинай с `val`. Меняй на `var` только если переприсваивание действительно нужно.

---

## 📚 2. String Templates — никакого конкатенирования

```kotlin
val name = "Alex"
val age  = 30

// Java
String s = "Hello, " + name + "! Age: " + age;

// Kotlin
val s = "Hello, $name! Age: $age"              // простые переменные
val s2 = "Next year: ${age + 1}"               // произвольное выражение в ${}
val s3 = "Length: ${name.length}"              // вызов метода
val s4 = "Upper: ${name.uppercase()}"

// Многострочные строки
val json = """
    {
        "name": "$name",
        "age": $age
    }
""".trimIndent()
```

---

## 📚 3. Функции

```kotlin
// Java
public int add(int a, int b) { return a + b; }

// Kotlin — полная форма
fun add(a: Int, b: Int): Int {
    return a + b
}

// Kotlin — однострочная (expression body)
fun add(a: Int, b: Int): Int = a + b

// Kotlin — тип возврата выводится автоматически
fun add(a: Int, b: Int) = a + b   // Int выводится компилятором

// Функция без возврата — Unit (как void в Java)
fun greet(name: String): Unit {
    println("Hello, $name!")
}
fun greet(name: String) = println("Hello, $name!")  // Unit можно опустить
```

### Named arguments и default values — Java этого не умеет!
```kotlin
fun createUser(
    name: String,
    age: Int = 18,          // значение по умолчанию
    role: String = "USER",
    active: Boolean = true
) { /* ... */ }

// Вызов — можно передавать в любом порядке по имени
createUser("Alex")                              // age=18, role=USER, active=true
createUser("Bob", age = 25)                     // только age переопределяем
createUser("Sam", role = "ADMIN", age = 30)     // порядок не важен
createUser(name = "Eve", active = false)        // только нужные параметры
```

---

## 📚 4. when — замена switch (но гораздо мощнее)

```kotlin
// Java switch — только equals, примитивы и String
// Kotlin when — работает с любыми типами и условиями

val day = 3

val dayName = when (day) {
    1    -> "Понедельник"
    2    -> "Вторник"
    3, 4 -> "Среда или Четверг"   // несколько значений!
    in 5..7 -> "Выходные"         // диапазон!
    else -> "Неизвестный день"
}

// when с типами — замена instanceof + cast
fun describe(obj: Any): String = when (obj) {
    is Int    -> "Число: $obj"           // Smart Cast! obj уже Int внутри ветки
    is String -> "Строка длиной ${obj.length}"
    is List<*> -> "Список из ${obj.size} элементов"
    null      -> "null"
    else      -> "Что-то непонятное"
}

// when без аргумента — как цепочка if-else
val score = 75
val grade = when {
    score >= 90 -> "A"
    score >= 75 -> "B"
    score >= 60 -> "C"
    else        -> "F"
}
```

---

## 📚 5. Ranges и циклы

```kotlin
// Диапазоны
val range = 1..10        // [1, 10] включительно
val untilRange = 1 until 10  // [1, 10) — 10 не включается

for (i in 1..5) println(i)          // 1 2 3 4 5
for (i in 5 downTo 1) println(i)    // 5 4 3 2 1
for (i in 0 until 10 step 2) println(i)  // 0 2 4 6 8

// Итерация по коллекции с индексом
val items = listOf("a", "b", "c")
for ((index, value) in items.withIndex()) {
    println("$index: $value")
}
```

---

## 📚 6. Отличия от Java — шпаргалка

| Java | Kotlin | Что изменилось |
|------|--------|----------------|
| `String s = "x";` | `val s = "x"` | Нет типа слева, нет `;` |
| `final String` | `val` | val = final |
| `void` | `Unit` | Unit можно опустить |
| `"Hi " + name` | `"Hi $name"` | String templates |
| `switch` | `when` | when умеет всё |
| `instanceof` | `is` | + Smart Cast |
| `(String) obj` | `obj as String` | Safe cast: `obj as? String` |
| `null` check вручную | Встроено в тип систему | Следующий урок! |
| нет default params | `fun f(x: Int = 0)` | Named + default args |

---

## 🎯 Практика

Открой файл `exercises/Exercise01Basics.kt` и выполни задания!

---

## ✅ Чек-лист

- [ ] Понимаю разницу `val` и `var`, знаю когда что использовать
- [ ] Умею писать string templates с `$var` и `${expression}`
- [ ] Умею писать функции с expression body
- [ ] Знаю named arguments и default values
- [ ] Понимаю `when` — умею использовать с типами и диапазонами
- [ ] Знаю Smart Cast — что `is` одновременно проверяет и кастит

---

**Следующий урок:** Null Safety — никогда больше NullPointerException 🛡️

