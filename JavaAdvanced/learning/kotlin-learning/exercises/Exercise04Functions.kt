/**
 * Упражнение 04: Extension Functions, Lambdas, Scope Functions
 * Тема: extension fun, higher-order fun, lambda, trailing lambda, scope functions
 *
 * Задача: заполни TODO блоки.
 * Решение: Exercise04FunctionsSolution.kt
 */

fun main() {
    task1()
    task2()
    task3()
    task4()
}

// ─────────────────────────────────────────────────────────────────
// Задание 1: Extension Functions
// ─────────────────────────────────────────────────────────────────

// TODO: напиши extension function для Int:
//   fun Int.isPrime(): Boolean — проверяет является ли число простым
//   Подсказка: число простое если нет делителей от 2 до sqrt(n)

// TODO: напиши extension function для String:
//   fun String.wordCount(): Int — считает количество слов в строке
//   Подсказка: split по пробелу, убери пустые строки

// TODO: напиши extension function для List<Int>:
//   fun List<Int>.secondMax(): Int? — возвращает второй максимальный или null

fun task1() {
    println("=== Task 1: Extension Functions ===")

    // TODO: раскомментируй после реализации
    // println(2.isPrime())    // true
    // println(4.isPrime())    // false
    // println(17.isPrime())   // true

    // println("Hello Kotlin World".wordCount())  // 3
    // println("  ".wordCount())                  // 0

    // println(listOf(3, 1, 4, 1, 5, 9, 2, 6).secondMax())  // 6
    // println(listOf(1).secondMax())                         // null
}

// ─────────────────────────────────────────────────────────────────
// Задание 2: Higher-Order Functions
// ─────────────────────────────────────────────────────────────────

// TODO: реализуй функцию retry(times: Int, block: () -> Unit)
//   которая выполняет block до times раз пока не выполнится без исключения
//   при каждой ошибке выводит "Attempt <n> failed: <message>"
//   если все попытки исчерпаны — бросает последнее исключение

// TODO: реализуй функцию measureTime(block: () -> Unit): Long
//   возвращает время выполнения block в миллисекундах

fun task2() {
    println("\n=== Task 2: Higher-Order Functions ===")

    // TODO: раскомментируй после реализации
    // val time = measureTime {
    //     Thread.sleep(100)
    // }
    // println("Took: ${time}ms")  // примерно 100ms

    // var attempts = 0
    // retry(3) {
    //     attempts++
    //     if (attempts < 3) throw RuntimeException("Not ready yet")
    //     println("Success on attempt $attempts!")
    // }
}

// ─────────────────────────────────────────────────────────────────
// Задание 3: Scope Functions
// Переделай Java-style код на идиоматичный Kotlin с scope functions
// ─────────────────────────────────────────────────────────────────

data class HttpRequest(
    var url: String = "",
    var method: String = "GET",
    var timeout: Int = 3000,
    val headers: MutableMap<String, String> = mutableMapOf()
)

data class Person(val name: String, val age: Int)

fun task3() {
    println("\n=== Task 3: Scope Functions ===")

    // Java-style (так не надо):
    val req1 = HttpRequest()
    req1.url = "https://api.example.com/users"
    req1.method = "POST"
    req1.timeout = 5000
    req1.headers["Authorization"] = "Bearer token123"
    req1.headers["Content-Type"] = "application/json"

    // TODO: перепиши через apply — создай req2 идентичный req1
    // val req2 = HttpRequest().apply { ... }

    // TODO: используй let для цепочки трансформаций:
    // "  hello world  " -> обрежь пробелы -> разбей по пробелу -> преобразуй каждое слово capitalize -> объедини через " "
    // val result = "  hello world  ".let { ... }.let { ... } ...
    // println(result)  // "Hello World"

    // TODO: используй also для логирования в цепочке:
    // создай Person("Alice", 25), выведи лог "Created: <person>", верни его
    // val person = Person("Alice", 25).also { ... }
}

// ─────────────────────────────────────────────────────────────────
// Задание 4: Комбинированное — Pipeline функций
// ─────────────────────────────────────────────────────────────────

data class Employee(val name: String, val department: String, val salary: Double)

val employees = listOf(
    Employee("Alice",   "Engineering", 95000.0),
    Employee("Bob",     "Marketing",   72000.0),
    Employee("Charlie", "Engineering", 88000.0),
    Employee("Diana",   "HR",          65000.0),
    Employee("Eve",     "Engineering", 102000.0),
    Employee("Frank",   "Marketing",   68000.0),
)

fun task4() {
    println("\n=== Task 4: Functions Pipeline ===")

    // TODO: используя extension function для List<Employee>
    // реализуй fun List<Employee>.topEarnersByDept(): Map<String, Employee>
    // возвращает Map<отдел, самый высокооплачиваемый сотрудник>

    // TODO: реализуй fun List<Employee>.averageSalaryReport(): String
    // возвращает строку вида:
    // "Engineering: avg $95000.00\nMarketing: avg $70000.00\nHR: avg $65000.00"
    // (отсортировано по зарплате по убыванию)

    // TODO: раскомментируй после реализации
    // val top = employees.topEarnersByDept()
    // top.forEach { (dept, emp) -> println("$dept: ${emp.name} (${emp.salary})") }

    // println(employees.averageSalaryReport())
}

