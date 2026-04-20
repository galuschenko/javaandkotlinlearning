/**
 * Решение: Exercise 02 — Null Safety
 */

data class Address(val city: String, val street: String?)
data class User(val name: String, val email: String?, val address: Address?)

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

fun task1() {
    println("=== Task 1: Safe Call & Elvis ===")

    val user1 = findUser(1)
    val user99 = findUser(99)

    println(user1?.email ?: "no email")                    // alice@mail.com
    println(user99?.address?.city ?: "unknown city")       // unknown city

    val emailLength = user1?.email?.length ?: 0
    println("Email length: $emailLength")                  // Email length: 13
}

fun task2() {
    println("\n=== Task 2: let ===")

    val user = findUser(2)

    // ?.let выполняется только если email != null
    user?.email?.let { email ->
        println("Sending email to: $email")
    }
    // Для user 2 email == null — ничего не выведется

    user?.address?.let { addr ->
        println("City: ${addr.city}, Street: ${addr.street ?: "unknown"}")
    }
}

fun task3() {
    println("\n=== Task 3: Smart Cast ===")

    val value: Any = "Hello, Kotlin!"

    if (value is String) {
        // Kotlin знает: здесь value — это String, cast не нужен
        println(value.length)  // 14
    }

    println(describe(42))
    println(describe("Kotlin"))
    println(describe(listOf(1, 2, 3)))
    println(describe(3.14))
}

fun describe(obj: Any): String = when (obj) {
    is Int     -> "Number: $obj, squared: ${obj * obj}"
    is String  -> "Text: $obj, length: ${obj.length}"
    is List<*> -> "List of ${obj.size} elements"
    else       -> "Unknown: $obj"
}

fun task4() {
    println("\n=== Task 4: !! — осторожно! ===")

    val config = mapOf("host" to "localhost", "port" to "8080")

    val host = config["host"]!!   // оправдано — ключ гарантированно есть
    println("Host: $host")

    try {
        val missing = config["missing"]!!  // NullPointerException!
    } catch (e: NullPointerException) {
        println("Got NPE: ${e.message}")
    }
}

fun task5() {
    println("\n=== Task 5: Real scenario ===")

    for (id in listOf(1, 2, 3, 99)) {
        println(getUserSummary(id))
    }
}

fun getUserSummary(id: Int): String {
    val user = findUser(id) ?: return "User $id: not found"

    val email = user.email ?: "no email"
    val address = user.address
        ?.let { "${it.street ?: "unknown street"}, ${it.city}" }
        ?: "no address"

    return "User $id: $email @ $address"
}

