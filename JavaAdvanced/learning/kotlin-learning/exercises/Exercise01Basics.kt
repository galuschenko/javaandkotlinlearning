/**
 * Упражнение 01: Kotlin Basics
 * Тема: Синтаксис, val/var, when, функции, string templates, named/default args
 *
 * Задача: заполни // TODO блоки корректным Kotlin кодом.
 * Решение: Exercise01BasicsSolution.kt
 */

fun main() {
    task1()
    task2()
    task3()
    task4()
    task5()
}

// ─────────────────────────────────────────────────────────────────
// Задание 1: val vs var
// Объяви переменные согласно комментариям
// ─────────────────────────────────────────────────────────────────
fun task1() {
    println("=== Task 1: val vs var ===")

    // TODO: объяви неизменяемую переменную с именем "name" и значением "Kotlin"
    // val name = ...

    // TODO: объяви изменяемую переменную count = 0, затем увеличь её до 5
    // var count = ...

    // TODO: выведи: "Hello, Kotlin! Count: 5"
    // println(...)
}

// ─────────────────────────────────────────────────────────────────
// Задание 2: String Templates
// ─────────────────────────────────────────────────────────────────
fun task2() {
    println("\n=== Task 2: String Templates ===")

    val firstName = "Alex"
    val lastName = "Smith"
    val age = 28

    // TODO: используя string templates (не конкатенацию +), выведи:
    // "Full name: Alex Smith, Age: 28, Adult: true"
    // Подсказка: ${firstName} ${lastName}, ${age >= 18}
    // println(...)
}

// ─────────────────────────────────────────────────────────────────
// Задание 3: when expression
// Перепиши этот Java-style код на идиоматичный Kotlin с when
// ─────────────────────────────────────────────────────────────────
fun task3() {
    println("\n=== Task 3: when expression ===")

    val score = 85

    // Java-style (так не нужно писать в Kotlin):
    // if (score >= 90) "A"
    // else if (score >= 80) "B"
    // else if (score >= 70) "C"
    // else "F"

    // TODO: перепиши через when-expression и присвой результат val grade
    // val grade = when { ... }

    // TODO: выведи "Score: 85, Grade: B"
    // println(...)

    // TODO: напиши функцию getDayType(day: Int): String
    // которая возвращает "Weekend" для 6,7 и "Weekday" для остальных
    // используй when с диапазоном/списком
    println("Day 6: ${getDayType(6)}")   // Weekend
    println("Day 3: ${getDayType(3)}")   // Weekday
}

// TODO: реализуй функцию
fun getDayType(day: Int): String {
    // TODO: используй when
    return "TODO"
}

// ─────────────────────────────────────────────────────────────────
// Задание 4: Named и Default arguments
// ─────────────────────────────────────────────────────────────────
fun task4() {
    println("\n=== Task 4: Named & Default Arguments ===")

    // TODO: вызови функцию createUser с:
    // 1) Только именем "Alice" (остальные — default)
    // 2) Именем "Bob", возрастом 30, ролью "ADMIN"
    // 3) Именем "Charlie" и ролью "MODERATOR" (пропустив age через named arg)

    // createUser(...)
    // createUser(...)
    // createUser(...)
}

// TODO: объяви функцию createUser с параметрами:
// name: String, age: Int = 18, role: String = "USER"
// Выводит: "Created: Alice (18) [USER]"
fun createUser(/* TODO */) {
    // TODO
}

// ─────────────────────────────────────────────────────────────────
// Задание 5: Single-expression functions
// ─────────────────────────────────────────────────────────────────
fun task5() {
    println("\n=== Task 5: Single-expression functions ===")

    // TODO: перепиши функции ниже как single-expression (одна строка, без фигурных скобок)
    println(square(5))      // 25
    println(isEven(4))      // true
    println(greeting("World")) // Hello, World!
}

// TODO: перепиши как fun square(n: Int): Int = ...
fun square(n: Int): Int {
    return n * n
}

// TODO: перепиши как fun isEven(n: Int): Boolean = ...
fun isEven(n: Int): Boolean {
    return n % 2 == 0
}

// TODO: перепиши как fun greeting(name: String): String = ...
fun greeting(name: String): String {
    return "Hello, $name!"
}

