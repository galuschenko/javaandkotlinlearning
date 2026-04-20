/**
 * Упражнение 02: Null Safety
 * Тема: ?, ?., ?:, !!, let, as?, smart cast, Elvis operator
 *
 * Задача: замени TODO на корректный null-safe Kotlin код.
 * Решение: Exercise02NullSafetySolution.kt
 */

data class Address(val city: String, val street: String?)
data class User(val name: String, val email: String?, val address: Address?)

// Имитация БД — может вернуть null
fun findUser(id: Int): User? = when (id) {
    1 -> User("Alice", "alice@mail.com", Address("Moscow", "Lenina 1"))
    2 -> User("Bob", null, Address("SPb", null))
    3 -> User("Charlie", null, null)
    else -> null
}

fun main() {
    task1()
    task2()
    task3()
    task4()
    task5()
}

// ─────────────────────────────────────────────────────────────────
// Задание 1: Safe call (?.) и Elvis (?:)
// ─────────────────────────────────────────────────────────────────
fun task1() {
    println("=== Task 1: Safe Call & Elvis ===")

    val user1 = findUser(1)
    val user99 = findUser(99)  // null

    // TODO: выведи email пользователя user1 или "no email" если null
    // Используй ?. и ?:
    // println(...)

    // TODO: выведи город пользователя user99 или "unknown city" если null
    // Используй цепочку ?. ?:
    // println(...)

    // TODO: получи длину email или 0 если email null
    // val emailLength = ...
    // println("Email length: $emailLength")
}

// ─────────────────────────────────────────────────────────────────
// Задание 2: let для null-safe блока
// ─────────────────────────────────────────────────────────────────
fun task2() {
    println("\n=== Task 2: let ===")

    val user = findUser(2)

    // TODO: если email не null — выведи "Sending email to: <email>"
    // Используй ?.let { } — НЕ if (user?.email != null)
    // user?.email?.let { ... }

    // TODO: если address не null — выведи "City: <city>, Street: <street или 'unknown'>"
    // user?.address?.let { ... }
}

// ─────────────────────────────────────────────────────────────────
// Задание 3: Smart Cast
// ─────────────────────────────────────────────────────────────────
fun task3() {
    println("\n=== Task 3: Smart Cast ===")

    val value: Any = "Hello, Kotlin!"

    // TODO: проверь что value — это String и выведи его длину
    // Используй is + smart cast (не нужен явный cast после is!)
    // if (value is String) { println(value.length) }

    // TODO: реализуй функцию describe(obj: Any): String
    // которая возвращает описание в зависимости от типа:
    // Int -> "Number: <value>, squared: <n*n>"
    // String -> "Text: <value>, length: <len>"
    // List<*> -> "List of <size> elements"
    // иначе -> "Unknown: <value>"
    println(describe(42))
    println(describe("Kotlin"))
    println(describe(listOf(1, 2, 3)))
    println(describe(3.14))
}

fun describe(obj: Any): String {
    // TODO: используй when(obj) с is
    return "TODO"
}

// ─────────────────────────────────────────────────────────────────
// Задание 4: Not-null assertion (!!) — когда оправдано
// ─────────────────────────────────────────────────────────────────
fun task4() {
    println("\n=== Task 4: !! — осторожно! ===")

    // !! допустим когда ты УВЕРЕН что значение не null
    // Пример: данные из конфигурации, которая гарантированно загружена

    val config = mapOf("host" to "localhost", "port" to "8080")

    // TODO: получи host из конфига через !! (мы знаем что он там есть)
    // val host = config["host"]!!

    // TODO: попробуй получить несуществующий ключ через !! и поймай NPE в try/catch
    // try {
    //     val missing = config["missing"]!!
    // } catch (e: NullPointerException) {
    //     println("Got NPE: ${e.message}")
    // }
}

// ─────────────────────────────────────────────────────────────────
// Задание 5: Реальный сценарий — цепочка вызовов
// ─────────────────────────────────────────────────────────────────
fun task5() {
    println("\n=== Task 5: Real scenario ===")

    // TODO: для каждого userId [1, 2, 3, 99] выведи строку вида:
    // "User 1: alice@mail.com @ Lenina 1, Moscow"
    // "User 2: no email @ unknown street, SPb"
    // "User 3: no email @ no address"
    // "User 99: not found"

    for (id in listOf(1, 2, 3, 99)) {
        val result = getUserSummary(id)
        println(result)
    }
}

fun getUserSummary(id: Int): String {
    // TODO: реализуй без if-else цепочек, только ?. и ?:
    val user = findUser(id) ?: return "User $id: not found"
    // ...
    return "TODO"
}

