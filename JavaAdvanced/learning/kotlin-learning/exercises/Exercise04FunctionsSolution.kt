/**
 * Решение: Exercise 04 — Extension Functions, Lambdas, Scope Functions
 */

import kotlin.math.sqrt

// ─── Задание 1: Extension Functions ───
fun Int.isPrime(): Boolean {
    if (this < 2) return false
    for (i in 2..sqrt(this.toDouble()).toInt()) {
        if (this % i == 0) return false
    }
    return true
}

fun String.wordCount(): Int =
    trim().split("\\s+".toRegex()).count { it.isNotEmpty() }

fun List<Int>.secondMax(): Int? {
    val distinct = distinct().sortedDescending()
    return if (distinct.size >= 2) distinct[1] else null
}

// ─── Задание 2: Higher-Order Functions ───
fun retry(times: Int, block: () -> Unit) {
    var lastException: Exception? = null
    repeat(times) { attempt ->
        try {
            block()
            return  // успех — выходим из retry
        } catch (e: Exception) {
            lastException = e
            println("Attempt ${attempt + 1} failed: ${e.message}")
        }
    }
    throw lastException!!
}

fun measureTime(block: () -> Unit): Long {
    val start = System.currentTimeMillis()
    block()
    return System.currentTimeMillis() - start
}

// ─── Задание 3 ───
data class HttpRequest(
    var url: String = "",
    var method: String = "GET",
    var timeout: Int = 3000,
    val headers: MutableMap<String, String> = mutableMapOf()
)

data class Person(val name: String, val age: Int)

// ─── Задание 4 ───
data class Employee(val name: String, val department: String, val salary: Double)

val employees = listOf(
    Employee("Alice",   "Engineering", 95000.0),
    Employee("Bob",     "Marketing",   72000.0),
    Employee("Charlie", "Engineering", 88000.0),
    Employee("Diana",   "HR",          65000.0),
    Employee("Eve",     "Engineering", 102000.0),
    Employee("Frank",   "Marketing",   68000.0),
)

fun List<Employee>.topEarnersByDept(): Map<String, Employee> =
    groupBy { it.department }
        .mapValues { (_, emps) -> emps.maxBy { it.salary } }

fun List<Employee>.averageSalaryReport(): String =
    groupBy { it.department }
        .mapValues { (_, emps) -> emps.map { it.salary }.average() }
        .entries
        .sortedByDescending { it.value }
        .joinToString("\n") { (dept, avg) -> "$dept: avg $${"%.2f".format(avg)}" }

// ─── main ───
fun main() {
    task1()
    task2()
    task3()
    task4()
}

fun task1() {
    println("=== Task 1: Extension Functions ===")

    println(2.isPrime())    // true
    println(4.isPrime())    // false
    println(17.isPrime())   // true

    println("Hello Kotlin World".wordCount())  // 3
    println("  ".wordCount())                  // 0

    println(listOf(3, 1, 4, 1, 5, 9, 2, 6).secondMax())  // 6
    println(listOf(1).secondMax())                         // null
}

fun task2() {
    println("\n=== Task 2: Higher-Order Functions ===")

    val time = measureTime { Thread.sleep(100) }
    println("Took: ${time}ms")

    var attempts = 0
    retry(3) {
        attempts++
        if (attempts < 3) throw RuntimeException("Not ready yet")
        println("Success on attempt $attempts!")
    }
}

fun task3() {
    println("\n=== Task 3: Scope Functions ===")

    // apply — конфигурация объекта, возвращает себя
    val req2 = HttpRequest().apply {
        url     = "https://api.example.com/users"
        method  = "POST"
        timeout = 5000
        headers["Authorization"] = "Bearer token123"
        headers["Content-Type"]  = "application/json"
    }
    println(req2.url)

    // let-цепочка трансформаций
    val result = "  hello world  "
        .let { it.trim() }
        .let { it.split(" ") }
        .let { words -> words.joinToString(" ") { it.replaceFirstChar(Char::uppercase) } }
    println(result)  // Hello World

    // also — side effect, возвращает объект
    val person = Person("Alice", 25)
        .also { println("Created: $it") }
    println(person.name)
}

fun task4() {
    println("\n=== Task 4: Functions Pipeline ===")

    val top = employees.topEarnersByDept()
    top.forEach { (dept, emp) -> println("$dept: ${emp.name} (${emp.salary})") }

    println()
    println(employees.averageSalaryReport())
}

