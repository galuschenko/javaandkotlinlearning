# Урок 2: Null Safety — никаких NullPointerException

## 🎯 Цель урока
Понять систему типов Kotlin, которая делает NullPointerException практически невозможным. Это **главная суперсила** Kotlin.

---

## 📚 1. Проблема — NullPointerException в Java

```java
// Java — null может быть везде, компилятор не предупреждает
String name = getName(); // Может вернуть null — ты не знаешь!
int length = name.length(); // 💥 NullPointerException в runtime

// Приходится писать везде
if (name != null) {
    System.out.println(name.length());
}
// Или Optional — но это неудобно и не всегда используется
```

**Kotlin решает это на уровне типов.** Nullable и non-nullable — это разные типы!

---

## 📚 2. Nullable типы: ? — спроси перед использованием

```kotlin
// Kotlin разделяет: может быть null? Скажи об этом ЯВНО
var name: String  = "Alex"   // Non-nullable — null НЕВОЗМОЖЕН
var city: String? = null     // Nullable — может быть null (знак вопроса!)

name = null   // ❌ Ошибка компиляции!
city = null   // ✅ OK

// Компилятор не даст использовать nullable без проверки:
println(name.length)   // ✅ OK — name точно не null
println(city.length)   // ❌ Ошибка компиляции! city может быть null
```

> Это **не runtime-проверка** — это **compile-time**. Ошибка появляется пока ты пишешь код, не в production.

---

## 📚 3. Safe call: ?. — цепочки без NPE

```kotlin
val city: String? = getCity()  // может быть null

// Вместо: if (city != null) city.length else null
val length: Int? = city?.length  // если city == null → результат null, не исключение

// Цепочки safe calls
val user: User? = findUser(id)
val street: String? = user?.address?.street?.uppercase()
// Если любой элемент null — всё выражение null. Никакого NPE.
```

---

## 📚 4. Elvis operator: ?: — значение по умолчанию

```kotlin
val city: String? = getCity()

// Java: city != null ? city : "Unknown"
val displayCity = city ?: "Unknown"   // если null — берём правую часть

// Часто используется с ранним возвратом (guard clause)
fun processUser(user: User?) {
    val id = user?.id ?: return  // если user или id == null — выходим из функции
    val name = user.name ?: throw IllegalArgumentException("Name required")

    // Здесь id и name точно не null — компилятор это знает (Smart Cast)
    println("Processing $id: $name")
}

// Комбо: safe call + elvis
val len = city?.length ?: 0   // Int (не Int?) — всегда есть значение
```

---

## 📚 5. Smart Cast — компилятор запоминает проверки

```kotlin
val value: String? = getValue()

// После обычной проверки — компилятор знает что value != null
if (value != null) {
    println(value.length)  // ✅ value уже String (не String?) — Smart Cast!
    println(value.uppercase())
}

// В when
when (value) {
    null -> println("Пусто")
    else -> println(value.length)  // Smart Cast — value точно String
}

// С is — проверка типа + каст
fun process(obj: Any) {
    if (obj is String) {
        println(obj.uppercase())  // Smart Cast: obj уже String, не Any
        println(obj.length)       // доступны все методы String
    }
}
```

---

## 📚 6. Оператор !! — "я знаю что не null, доверяй мне"

```kotlin
val city: String? = getCity()

val len = city!!.length  // Если city == null — выбрасывает NullPointerException

// !! — это красный флаг. Используй только когда:
// 1. Ты 100% уверен что значение не null
// 2. Логика гарантирует это, но тип системы не видит

// Лучше: явная проверка или ?:
val len2 = city?.length ?: throw IllegalStateException("City must not be null")
```

> **Правило**: `!!` в коде — запах. Если видишь — подумай, можно ли заменить на `?:` или `?.`.

---

## 📚 7. Safe cast: as? — кастинг без исключений

```kotlin
val obj: Any = "Hello"

// Java
String s = (obj instanceof String) ? (String) obj : null;

// Kotlin: as? — вернёт null если кастинг невозможен
val s: String? = obj as? String   // ✅ "Hello"
val n: Int?    = obj as? Int      // null (не исключение!)

// Обычный as — бросает ClassCastException если тип не совпадает
val s2: String = obj as String    // OK если obj это String
val n2: Int    = obj as Int       // 💥 ClassCastException если obj не Int
```

---

## 📚 8. Scope functions с nullable: let

```kotlin
val email: String? = getEmail()

// Выполнить блок только если значение не null
email?.let { e ->
    sendEmail(e)          // e — это String (не String?)
    println("Sent to $e")
}

// Краткая форма: it — имя по умолчанию
email?.let {
    println("Email length: ${it.length}")
}

// let + elvis — частый паттерн
val result = email?.let { validateEmail(it) } ?: "Invalid"
```

---

## 📚 9. Платформенные типы — осторожно с Java!

```kotlin
// Когда вызываешь Java-код из Kotlin — типы "платформенные" (T!)
// Kotlin не знает, может ли Java-метод вернуть null

val str: String = javaMethod()  // Kotlin доверяет тебе — но Java может дать null!

// Безопаснее: аннотации в Java-коде
@Nullable String javaMethod()    // → String?  в Kotlin
@NotNull String javaMethod()     // → String   в Kotlin

// Или всегда принимай как nullable при работе с Java API
val str: String? = javaMethod()  // безопасно
val result = str?.trim() ?: ""
```

---

## 📚 10. Сводная таблица — быстрый справочник

| Синтаксис | Что делает | Java-аналог |
|-----------|-----------|-------------|
| `String?` | Nullable тип | `@Nullable String` |
| `String` | Non-nullable | `@NotNull String` |
| `x?.method()` | Safe call — null если x == null | `x != null ? x.method() : null` |
| `x ?: default` | Elvis — default если x == null | `x != null ? x : default` |
| `x!!` | Assert non-null — NPE если null | Ручная проверка |
| `x as? Type` | Safe cast — null если не тот тип | `x instanceof Type ? (Type)x : null` |
| `x?.let { }` | Блок только если x != null | `if (x != null) { ... }` |
| Smart Cast | После `if (x != null)` x уже non-null | Explicit cast после проверки |

---

## 🎯 Практика

Открой файл `exercises/Exercise02NullSafety.kt` и выполни задания!

---

## ✅ Чек-лист

- [ ] Понимаю разницу `String` и `String?` на уровне типов
- [ ] Умею использовать `?.` для безопасных вызовов цепочкой
- [ ] Знаю Elvis `?:` и умею применять для default values и early return
- [ ] Понимаю Smart Cast — компилятор запоминает null-проверки
- [ ] Знаю когда `!!` допустим, а когда — красный флаг
- [ ] Умею использовать `as?` для безопасного кастинга
- [ ] Знаю `?.let { }` для выполнения блока только при non-null
- [ ] Понимаю опасность платформенных типов при вызове Java-кода

---

**Следующий урок:** OOP в Kotlin — data class, sealed class, object и companion 🏗️

