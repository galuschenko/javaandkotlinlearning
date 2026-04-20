/**
 * Решение: Exercise 03 — OOP в Kotlin
 */

// ─── Задание 1 ───
data class Product(
    val id: Int,
    val name: String,
    val price: Double,
    val category: String = "General"
)

// ─── Задание 2 ───
sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String, val code: Int = 500) : Result<Nothing>()
    object Loading : Result<Nothing>()
}

fun fetchData(succeed: Boolean): Result<String> =
    if (succeed) Result.Success("Data loaded!")
    else Result.Error("Network error", 503)

// ─── Задание 3 ───
object Logger {
    fun log(message: String) = println("[LOG] $message")
}

class Counter private constructor() {
    companion object {
        private var instanceCount = 0

        fun create(): Counter {
            instanceCount++
            return Counter()
        }

        fun getCount(): Int = instanceCount
    }
}

// ─── Задание 4 ───
interface Printable {
    fun print()
    fun printUpperCase() = print()
}

interface Saveable {
    fun save(): Boolean
}

class ConsolePrinter : Printable {
    override fun print() = println("Printing to console...")
}

class DatabaseSaver : Saveable {
    override fun save(): Boolean {
        println("Saving to DB...")
        return true
    }
}

// Делегирование через by — Document не пишет boilerplate!
class Document(val title: String) : Printable by ConsolePrinter(), Saveable by DatabaseSaver() {
    // Переопределяем только то, что нужно кастомизировать
    override fun print() = println("Document: $title")
}

// ─── main ───
fun main() {
    task1()
    task2()
    task3()
    task4()
}

fun task1() {
    println("=== Task 1: data class ===")

    val laptop = Product(1, "Laptop", 1200.0, "Electronics")
    val discounted = laptop.copy(price = 999.0)

    println(laptop)       // Product(id=1, name=Laptop, price=1200.0, category=Electronics)
    println(discounted)   // Product(id=1, name=Laptop, price=999.0, category=Electronics)

    val (id, name, price) = laptop
    println("$name costs $price")   // Laptop costs 1200.0
}

fun task2() {
    println("\n=== Task 2: sealed class ===")

    processResult(fetchData(true))
    processResult(fetchData(false))
    processResult(Result.Loading)
}

fun processResult(result: Result<*>) {
    // when с sealed class — компилятор ГАРАНТИРУЕТ все ветки (exhaustive)
    val message = when (result) {
        is Result.Success -> "✓ Got data: ${result.data}"
        is Result.Error   -> "✗ Error ${result.code}: ${result.message}"
        Result.Loading    -> "⏳ Loading..."
    }
    println(message)
}

fun task3() {
    println("\n=== Task 3: object & companion ===")

    Logger.log("App started")     // [LOG] App started

    Counter.create()
    Counter.create()
    Counter.create()
    println("Instances: ${Counter.getCount()}")  // Instances: 3
}

fun task4() {
    println("\n=== Task 4: Interface delegation (by) ===")

    val doc = Document("Kotlin Guide")
    doc.print()   // Document: Kotlin Guide   (наша реализация)
    doc.save()    // Saving to DB...           (делегат DatabaseSaver)
}

