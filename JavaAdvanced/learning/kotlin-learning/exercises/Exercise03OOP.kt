/**
 * Упражнение 03: OOP в Kotlin
 * Тема: data class, sealed class, object, companion object, interfaces, delegation
 *
 * Задача: заполни TODO блоки.
 * Решение: Exercise03OOPSolution.kt
 */

fun main() {
    task1()
    task2()
    task3()
    task4()
}

// ─────────────────────────────────────────────────────────────────
// Задание 1: data class
// Перепиши Java-стиль класс в Kotlin data class
// ─────────────────────────────────────────────────────────────────
// В Java это ~50 строк (поля, конструктор, getters, equals, hashCode, toString)
// В Kotlin — одна строка!

// TODO: объяви data class Product с полями:
//   id: Int, name: String, price: Double, category: String = "General"

fun task1() {
    println("=== Task 1: data class ===")

    // TODO: создай продукт laptop с id=1, name="Laptop", price=1200.0, category="Electronics"
    // val laptop = Product(...)

    // TODO: создай копию laptop с ценой 999.0 через copy()
    // val discounted = laptop.copy(...)

    // TODO: выведи оба продукта (автоматический toString)
    // println(laptop)
    // println(discounted)

    // TODO: деструктуризация — получи name и price из laptop
    // val (id, name, price) = laptop
    // println("$name costs $price")
}

// ─────────────────────────────────────────────────────────────────
// Задание 2: sealed class — моделирование состояний
// ─────────────────────────────────────────────────────────────────

// TODO: объяви sealed class Result<T> с тремя вариантами:
//   Success(val data: T)
//   Error(val message: String, val code: Int = 500)
//   Loading

// TODO: объяви функцию fetchData(succeed: Boolean): Result<String>
//   если succeed -> возвращает Success("Data loaded!")
//   иначе -> возвращает Error("Network error", 503)

fun task2() {
    println("\n=== Task 2: sealed class ===")

    // TODO: вызови processResult для Success и Error случаев
    // processResult(fetchData(true))
    // processResult(fetchData(false))
    // processResult(Loading)  // если Loading — объект, а не класс
}

fun processResult(result: Any) {
    // TODO: используй when(result) с is для обработки каждого варианта:
    // Success -> "✓ Got data: <data>"
    // Error   -> "✗ Error <code>: <message>"
    // Loading -> "⏳ Loading..."
    println("TODO: handle $result")
}

// ─────────────────────────────────────────────────────────────────
// Задание 3: object и companion object
// ─────────────────────────────────────────────────────────────────

// TODO: создай object Logger (синглтон) с методом log(message: String)
//   который выводит "[LOG] <message>"

// TODO: создай class Counter с companion object содержащим:
//   поле instanceCount: Int
//   метод create(): Counter — инкрементирует счётчик и возвращает Counter()
//   метод getCount(): Int

fun task3() {
    println("\n=== Task 3: object & companion ===")

    // TODO: вызови Logger.log("App started")

    // TODO: создай 3 экземпляра Counter через Counter.create()
    //   и выведи Counter.getCount() // должно быть 3
}

// ─────────────────────────────────────────────────────────────────
// Задание 4: Interface + делегирование (by)
// ─────────────────────────────────────────────────────────────────

interface Printable {
    fun print()
    fun printUpperCase() = print()  // default implementation
}

interface Saveable {
    fun save(): Boolean
}

// TODO: реализуй class ConsolePrinter : Printable
//   print() выводит "Printing to console..."

// TODO: реализуй class DatabaseSaver : Saveable
//   save() выводит "Saving to DB..." и возвращает true

// TODO: реализуй class Document(val title: String)
//   который реализует Printable через делегирование (by ConsolePrinter())
//   и Saveable через делегирование (by DatabaseSaver())
//   + переопредели print() чтобы вывести: "Document: <title>"

fun task4() {
    println("\n=== Task 4: Interface delegation (by) ===")

    // TODO: создай Document("Kotlin Guide") и вызови:
    // doc.print()   // Document: Kotlin Guide
    // doc.save()    // Saving to DB... (через делегата)
}

