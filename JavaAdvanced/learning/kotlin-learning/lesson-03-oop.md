# Урок 3: OOP в Kotlin — классы, data class, sealed class и object

## 🎯 Цель урока
Освоить OOP-инструменты Kotlin. Большинство — мощнее Java-аналогов. `data class` заменит 50 строк boilerplate одной.

---

## 📚 1. Классы — всё лаконичнее

```kotlin
// Java — класс с полями, конструктором, геттерами
public class User {
    private final String name;
    private final int age;
    public User(String name, int age) { this.name = name; this.age = age; }
    public String getName() { return name; }
    public int getAge() { return age; }
}

// Kotlin — то же самое в одну строку!
class User(val name: String, val age: Int)

// Параметры в конструкторе с val/var — автоматически поля + геттеры
val user = User("Alex", 30)
println(user.name)  // геттер вызывается как свойство, без getName()
println(user.age)

// Дополнительная логика в init-блоке
class User(val name: String, val age: Int) {
    val displayName: String  // вычисляемое свойство

    init {
        require(age >= 0) { "Age cannot be negative" }
        displayName = "${name.uppercase()} ($age)"
    }
}
```

---

## 📚 2. data class — убийца boilerplate

```kotlin
// Java POJO с equals/hashCode/toString/copy — 60+ строк или Lombok
// Kotlin — одна строка:
data class User(val name: String, val age: Int, val email: String)

// Автоматически генерируется:
// equals() — по всем полям в конструкторе
// hashCode()
// toString() — "User(name=Alex, age=30, email=alex@mail.com)"
// copy() — создать копию с изменёнными полями (иммутабельность!)
// componentN() — для деструктуризации

val user = User("Alex", 30, "alex@mail.com")
val older = user.copy(age = 31)              // новый объект, age изменён
val renamed = user.copy(name = "Alexander")  // остальные поля те же

// Деструктуризация
val (name, age, email) = user
println("$name is $age years old")

// Отлично для DTO, Value Objects, результатов методов
data class ApiResponse(val data: List<User>, val total: Int, val page: Int)
```

---

## 📚 3. sealed class — закрытая иерархия типов

```kotlin
// sealed class — все подтипы известны на этапе компиляции
// Идеально для: результатов операций, состояний UI, команд

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String, val code: Int = 0) : Result<Nothing>()
    object Loading : Result<Nothing>()  // singleton-состояние
}

// Главная сила: when с sealed class — компилятор требует ВСЕ ветки
fun handleResult(result: Result<User>) = when (result) {
    is Result.Success -> println("Got user: ${result.data.name}")
    is Result.Error   -> println("Error ${result.code}: ${result.message}")
    is Result.Loading -> println("Loading...")
    // else НЕ НУЖЕН — компилятор знает все варианты
    // Добавишь новый подтип — компилятор покажет ошибку во ВСЕХ when
}

// Сравни с Java: пришлось бы проверять instanceof или делать abstract метод
```

---

## 📚 4. object — singleton без getInstance()

```kotlin
// Java singleton — double-checked locking, boilerplate
// Kotlin — ключевое слово object:

object Logger {
    private val logs = mutableListOf<String>()

    fun log(message: String) {
        logs.add("[${System.currentTimeMillis()}] $message")
        println(message)
    }

    fun getLogs(): List<String> = logs.toList()
}

Logger.log("App started")   // Это singleton — один экземпляр на приложение
```

### companion object — статические методы в Kotlin
```kotlin
// В Kotlin нет static. Используй companion object:
class UserFactory {
    companion object {
        fun create(name: String) = User(name, 0, "")
        fun createAdmin() = User("admin", 0, "admin@mail.com")

        // Константы
        const val MAX_NAME_LENGTH = 50
    }
}

// Вызов — как статика в Java
val user  = UserFactory.create("Alex")
val admin = UserFactory.createAdmin()
val max   = UserFactory.MAX_NAME_LENGTH
```

---

## 📚 5. open / final — наследование по умолчанию закрыто

```kotlin
// В Java все классы открыты для наследования (если не final)
// В Kotlin всё ЗАКРЫТО по умолчанию — это лучше!

class Closed { }                   // нельзя наследоваться
open class Base { }                // открыт для наследования (явно)
open class Parent {
    open fun greet() = "Hello"     // метод тоже нужно открыть явно
    fun fixed() = "Can't override" // этот нельзя переопределить
}

class Child : Parent() {
    override fun greet() = "Hi!"   // override обязателен (не как в Java)
}

// abstract — как в Java
abstract class Shape {
    abstract fun area(): Double
    fun describe() = "Shape with area ${area()}"  // обычный метод тоже можно
}
```

---

## 📚 6. Интерфейсы — с реализацией по умолчанию

```kotlin
interface Printable {
    fun print()  // абстрактный

    fun printWithBorder() {  // реализация по умолчанию (как в Java 8+)
        println("=====")
        print()
        println("=====")
    }

    val prefix: String get() = "LOG"  // свойство в интерфейсе
}

interface Saveable {
    fun save(): Boolean
}

// Множественная реализация — как в Java
class Document(val text: String) : Printable, Saveable {
    override fun print() = println("$prefix: $text")
    override fun save() = true
}
```

---

## 📚 7. Делегирование — вместо наследования

```kotlin
// Kotlin поддерживает делегирование "из коробки" — by
// Вместо: class MyList extends ArrayList (хрупко) используй делегирование

interface Repository {
    fun findById(id: Long): User?
    fun save(user: User)
}

class CachingRepository(
    private val delegate: Repository  // реальный репозиторий
) : Repository by delegate {          // by = "делегируй все методы delegate"

    private val cache = mutableMapOf<Long, User>()

    // Переопределяем только findById — остальные методы идут в delegate
    override fun findById(id: Long): User? {
        return cache.getOrPut(id) { delegate.findById(id) ?: return null }
    }
}
```

---

## 🎯 Практика

Открой файл `exercises/Exercise03OOP.kt` и выполни задания!

---

## ✅ Чек-лист

- [ ] Умею объявлять классы с конструктором в одну строку
- [ ] Знаю `data class` и что он генерирует (equals/hashCode/toString/copy)
- [ ] Умею `copy()` для создания модифицированных копий (иммутабельность)
- [ ] Знаю `sealed class` и понимаю зачем exhaustive `when`
- [ ] Умею `object` для singleton и `companion object` для "статики"
- [ ] Понимаю что в Kotlin классы `final` по умолчанию — нужен `open`
- [ ] Знаю делегирование через `by`

---

**Следующий урок:** Extension Functions, Lambdas и Scope Functions 🔧

