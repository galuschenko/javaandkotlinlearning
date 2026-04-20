/**
 * Упражнение 05: Collections и Stdlib
 * Тема: filter/map/groupBy, aggregate functions, destructuring, Sequence
 *
 * Задача: реализуй функции используя Kotlin Collections API (без циклов!).
 * Решение: Exercise05CollectionsSolution.kt
 */

data class Order(
    val id: Int,
    val customerId: Int,
    val product: String,
    val amount: Double,
    val status: String  // "PENDING", "SHIPPED", "DELIVERED", "CANCELLED"
)

val orders = listOf(
    Order(1, 101, "Laptop",  1200.0, "DELIVERED"),
    Order(2, 102, "Phone",    800.0, "SHIPPED"),
    Order(3, 101, "Mouse",     50.0, "DELIVERED"),
    Order(4, 103, "Keyboard", 120.0, "PENDING"),
    Order(5, 102, "Monitor",  400.0, "DELIVERED"),
    Order(6, 101, "Headset",  150.0, "CANCELLED"),
    Order(7, 103, "Webcam",    90.0, "SHIPPED"),
    Order(8, 104, "Desk",     350.0, "PENDING"),
)

fun main() {
    task1()
    task2()
    task3()
    task4()
    task5()
}

// ─────────────────────────────────────────────────────────────────
// Задание 1: Базовые операции — filter, map, sort
// ─────────────────────────────────────────────────────────────────
fun task1() {
    println("=== Task 1: filter / map / sort ===")

    // TODO: получи список названий продуктов из доставленных заказов, отсортированный
    // val deliveredProducts: List<String> = ...
    // println(deliveredProducts)  // [Laptop, Monitor, Mouse]

    // TODO: получи сумму всех не отменённых заказов
    // val totalRevenue: Double = ...
    // println("Total: $totalRevenue")  // 2960.0

    // TODO: топ-3 самых дорогих заказа (только те что не CANCELLED) — список Order
    // val top3: List<Order> = ...
    // top3.forEach { println("${it.product}: ${it.amount}") }
}

// ─────────────────────────────────────────────────────────────────
// Задание 2: groupBy и агрегация
// ─────────────────────────────────────────────────────────────────
fun task2() {
    println("\n=== Task 2: groupBy & aggregate ===")

    // TODO: сгруппируй заказы по customerId и подсчитай сумму по каждому клиенту
    // val revenueByCustomer: Map<Int, Double> = ...
    // revenueByCustomer.forEach { (id, total) -> println("Customer $id: $total") }

    // TODO: сгруппируй заказы по статусу и подсчитай количество в каждом статусе
    // val countByStatus: Map<String, Int> = ...
    // countByStatus.forEach { (status, count) -> println("$status: $count") }

    // TODO: найди клиента с максимальной суммой заказов (customerId)
    // val topCustomer: Int = ...
    // println("Top customer: $topCustomer")
}

// ─────────────────────────────────────────────────────────────────
// Задание 3: Полезные агрегаты — any, all, none, count, partition
// ─────────────────────────────────────────────────────────────────
fun task3() {
    println("\n=== Task 3: any / all / none / partition ===")

    // TODO: есть ли заказы в статусе PENDING?
    // val hasPending: Boolean = ...
    // println("Has pending: $hasPending")  // true

    // TODO: все ли заказы стоят больше 30.0?
    // val allExpensive: Boolean = ...
    // println("All > 30: $allExpensive")   // true

    // TODO: нет ли отменённых заказов дороже 500?
    // val noExpensiveCancelled: Boolean = ...
    // println("No expensive cancelled: $noExpensiveCancelled")  // true

    // TODO: раздели заказы на (доставленные, недоставленные) через partition
    // val (delivered, notDelivered) = ...
    // println("Delivered: ${delivered.size}, Not: ${notDelivered.size}")
}

// ─────────────────────────────────────────────────────────────────
// Задание 4: zip, flatMap, chunked
// ─────────────────────────────────────────────────────────────────
fun task4() {
    println("\n=== Task 4: zip / flatMap / chunked ===")

    val customerNames = mapOf(101 to "Alice", 102 to "Bob", 103 to "Charlie", 104 to "Diana")

    // TODO: создай список строк "Alice: Laptop, Mouse, Headset" для каждого клиента
    // Используй groupBy + mapValues + joinToString
    // val customerOrders: List<String> = ...
    // customerOrders.forEach { println(it) }

    // TODO: разбей заказы на страницы по 3 элемента (chunked)
    // и выведи номер страницы и количество заказов на ней
    // val pages = orders.chunked(3)
    // pages.forEachIndexed { index, page -> println("Page ${index+1}: ${page.size} orders") }

    // TODO: получи список всех уникальных статусов через flatMap
    // (представь что у каждого Order может быть несколько статусов)
    val orderStatuses = listOf(
        listOf("PENDING", "SHIPPED"),
        listOf("DELIVERED"),
        listOf("CANCELLED", "PENDING"),
        listOf("SHIPPED", "DELIVERED")
    )
    // val uniqueStatuses: List<String> = orderStatuses.flatMap { ... }.distinct()
    // println(uniqueStatuses)
}

// ─────────────────────────────────────────────────────────────────
// Задание 5: Sequence — ленивые вычисления
// ─────────────────────────────────────────────────────────────────
fun task5() {
    println("\n=== Task 5: Sequence ===")

    // TODO: найди первые 5 простых чисел >= 100 используя generateSequence + Sequence
    // Подсказка: generateSequence(100) { it + 1 } создаёт бесконечную последовательность
    // val primes = generateSequence(100) { it + 1 }
    //     .filter { isPrime(it) }
    //     .take(5)
    //     .toList()
    // println(primes)  // [101, 103, 107, 109, 113]

    // TODO: сравни производительность List vs Sequence для большого набора данных
    // Создай (1..1_000_000) и найди первый элемент > 500_000 и кратный 7
    // Сделай это через .asSequence() и без него — заметь разницу (можно measureTime)
}

// Вспомогательная функция для задания 5
fun isPrime(n: Int): Boolean {
    if (n < 2) return false
    for (i in 2..Math.sqrt(n.toDouble()).toInt()) {
        if (n % i == 0) return false
    }
    return true
}

