# Урок 4: Extension Functions, Lambdas и Scope Functions

## 🎯 Цель урока
Освоить три главные суперсилы Kotlin: расширяющие функции, лямбды и scope functions. Именно они делают Kotlin-код выразительным.

---

## 📚 1. Extension Functions — добавить метод в любой класс

```kotlin
// Хочешь добавить метод в String? В Java — утилитный класс StringUtils.capitalize()
// В Kotlin — extension function:

fun String.capitalize(): String =
    if (isEmpty()) this else this[0].uppercase() + substring(1)

// Используешь как обычный метод String!
val result = "hello world".capitalize()  // "Hello world"

// Важно: это НЕ изменяет класс String, это синтаксический сахар
// Компилятор превращает это в: StringKt.capitalize(str)

// Extension на nullable типе
fun String?.orEmpty(): String = this ?: ""
val name: String? = null
println(name.orEmpty())  // ""

// Extension на своих классах — идеально для форматирования, валидации
data class User(val name: String, val age: Int)

fun User.isAdult() = age >= 18
fun User.toDisplayString() = "$name (${if (isAdult()) "adult" else "minor"})"

val user = User("Alex", 17)
println(user.isAdult())         // false
println(user.toDisplayString()) // "Alex (minor)"
```

---

## 📚 2. Лямбды и функции высшего порядка

```kotlin
// Лямбда — это функциональный тип (Function<T, R> как в Java, но красивее)
val square: (Int) -> Int = { n -> n * n }
val greet: (String) -> Unit = { name -> println("Hello, $name!") }

// Краткая форма: it — если один параметр
val double: (Int) -> Int = { it * 2 }

square(5)   // 25
greet("Alex")  // Hello, Alex!

// Функции высшего порядка — принимают/возвращают функции
fun transform(list: List<Int>, operation: (Int) -> Int): List<Int> =
    list.map(operation)

val numbers = listOf(1, 2, 3, 4, 5)
transform(numbers, { it * 2 })   // [2, 4, 6, 8, 10]
transform(numbers) { it * 2 }    // trailing lambda — можно вынести за скобки!

// Возвращать функцию из функции
fun multiplier(factor: Int): (Int) -> Int = { it * factor }
val triple = multiplier(3)
println(triple(7))  // 21
```

---

## 📚 3. Scope Functions — let, run, apply, also, with

Scope functions позволяют выполнить блок кода в контексте объекта. Это одна из самых используемых фич Kotlin.

```kotlin
// Шпаргалка: что возвращает и как называется объект внутри
// let   — возвращает результат блока, объект доступен как it
// run   — возвращает результат блока, объект доступен как this
// apply — возвращает САМОГО СЕБЯ,     объект доступен как this
// also  — возвращает САМОГО СЕБЯ,     объект доступен как it
// with  — возвращает результат блока, объект передаётся параметром
```

### let — трансформация + null-safety
```kotlin
val name: String? = getName()

// Главный usecase: выполнить блок если не null
val length = name?.let {
    println("Processing: $it")
    it.length  // последнее выражение — результат
}

// Трансформация
val result = "hello".let { it.uppercase() }.let { "[$it]" }
println(result)  // [HELLO]
```

### apply — конфигурация объекта (строительный паттерн)
```kotlin
// apply возвращает сам объект — идеально для настройки
val user = User("", 0).apply {
    name = "Alex"   // this.name = "Alex" — this опускается
    age  = 30
}

// Часто используется для билдеров, конфигурации
val request = HttpRequest().apply {
    url     = "https://api.example.com"
    timeout = 5000
    headers["Authorization"] = "Bearer $token"
}
```

### also — побочные эффекты (логирование, валидация)
```kotlin
// also возвращает объект, удобно для логирования в цепочке
val user = createUser("Alex")
    .also { println("Created user: $it") }   // логируем
    .also { validateUser(it) }               // валидируем
    // user — это результат createUser, also не меняет его

// Пример в цепочке
fun processOrder(id: Long) =
    findOrder(id)
        ?.also { log.info("Found order: ${it.id}") }
        ?.also { require(it.isValid) { "Invalid order" } }
        ?: throw NotFoundException("Order $id not found")
```

### run — блок с результатом, трансформация объекта
```kotlin
val greeting = user.run {
    "Hello, $name! You are $age years old."  // this = user
}

// run без объекта — просто блок кода с результатом
val config = run {
    val host = System.getenv("HOST") ?: "localhost"
    val port = System.getenv("PORT")?.toInt() ?: 8080
    Config(host, port)
}
```

### with — работа с объектом в блоке (не extension)
```kotlin
// with(obj) { } — obj доступен как this
val description = with(user) {
    "User: $name, Age: $age, Adult: ${age >= 18}"
}

// Удобно когда много операций над одним объектом
with(graphics) {
    color = Color.RED
    drawRect(0, 0, 100, 100)
    drawLine(0, 0, 100, 100)
}
```

---

## 📚 4. inline functions — оптимизация лямбд

```kotlin
// Лямбды в JVM создают объекты. inline убирает эту стоимость:
inline fun measure(block: () -> Unit): Long {
    val start = System.currentTimeMillis()
    block()  // код лямбды вставляется прямо сюда (inline)
    return System.currentTimeMillis() - start
}

val time = measure {
    // этот код вставляется прямо в место вызова measure
    expensiveOperation()
}

// Использование: для утилитных функций с лямбдами (measure, retry, withLock и т.д.)
// Стандартная библиотека Kotlin: let, run, apply, also, with — все inline
```

---

## 📚 5. Справочник — когда что использовать

| Функция | Возвращает | Объект внутри | Когда использовать |
|---------|-----------|---------------|--------------------|
| `let`   | Результат блока | `it` | Null-check + трансформация |
| `run`   | Результат блока | `this` | Вычисление с объектом |
| `apply` | Сам объект | `this` | Конфигурация / builder |
| `also`  | Сам объект | `it` | Побочные эффекты (лог, валидация) |
| `with`  | Результат блока | `this` | Много действий над объектом |

---

## 🎯 Практика

Открой файл `exercises/Exercise04Functions.kt` и выполни задания!

---

## ✅ Чек-лист

- [ ] Умею писать extension functions для любого класса
- [ ] Понимаю что extension не изменяет класс — это синтаксический сахар
- [ ] Умею писать функции высшего порядка и передавать лямбды
- [ ] Знаю trailing lambda синтаксис (лямбда после скобок)
- [ ] Знаю все 5 scope functions и их отличия
- [ ] Умею применять `apply` для конфигурации объектов
- [ ] Умею `?.let { }` для null-safe блоков
- [ ] Понимаю зачем `inline` и когда это важно

---

**Следующий урок:** Collections и стандартная библиотека 📦

