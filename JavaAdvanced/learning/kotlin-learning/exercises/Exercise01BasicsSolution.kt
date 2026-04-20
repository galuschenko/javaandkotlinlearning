/**
 * Решение: Exercise 01 — Kotlin Basics
 */

fun main() {
    task1()
    task2()
    task3()
    task4()
    task5()
}

fun task1() {
    println("=== Task 1: val vs var ===")

    val name = "Kotlin"         // val — неизменяемое
    var count = 0               // var — изменяемое
    count = 5

    println("Hello, $name! Count: $count")  // Hello, Kotlin! Count: 5
}

fun task2() {
    println("\n=== Task 2: String Templates ===")

    val firstName = "Alex"
    val lastName = "Smith"
    val age = 28

    println("Full name: $firstName $lastName, Age: $age, Adult: ${age >= 18}")
}

fun task3() {
    println("\n=== Task 3: when expression ===")

    val score = 85

    // when как выражение — присваиваем результат
    val grade = when {
        score >= 90 -> "A"
        score >= 80 -> "B"
        score >= 70 -> "C"
        else        -> "F"
    }

    println("Score: $score, Grade: $grade")

    println("Day 6: ${getDayType(6)}")
    println("Day 3: ${getDayType(3)}")
}

fun getDayType(day: Int): String = when (day) {
    6, 7 -> "Weekend"      // можно перечислять через запятую
    in 1..5 -> "Weekday"   // диапазон
    else -> "Invalid"
}

fun task4() {
    println("\n=== Task 4: Named & Default Arguments ===")

    createUser("Alice")                             // default age=18, role="USER"
    createUser("Bob", age = 30, role = "ADMIN")     // все параметры
    createUser("Charlie", role = "MODERATOR")        // named arg — пропускаем age
}

fun createUser(name: String, age: Int = 18, role: String = "USER") {
    println("Created: $name ($age) [$role]")
}

fun task5() {
    println("\n=== Task 5: Single-expression functions ===")

    println(square(5))
    println(isEven(4))
    println(greeting("World"))
}

// Single-expression functions: компилятор сам выводит тип возврата
fun square(n: Int): Int = n * n

fun isEven(n: Int): Boolean = n % 2 == 0

fun greeting(name: String): String = "Hello, $name!"

