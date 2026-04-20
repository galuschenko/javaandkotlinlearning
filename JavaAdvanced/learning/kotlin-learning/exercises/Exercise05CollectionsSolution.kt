/**
 * Решение: Exercise 05 — Collections и Stdlib
 */

data class Order(
    val id: Int,
    val customerId: Int,
    val product: String,
    val amount: Double,
    val status: String
)

val orders = listOf(
    Order(1, 101, "Laptop",   1200.0, "DELIVERED"),
    Order(2, 102, "Phone",     800.0, "SHIPPED"),
    Order(3, 101, "Mouse",      50.0, "DELIVERED"),
    Order(4, 103, "Keyboard",  120.0, "PENDING"),
    Order(5, 102, "Monitor",   400.0, "DELIVERED"),
    Order(6, 101, "Headset",   150.0, "CANCELLED"),
    Order(7, 103, "Webcam",     90.0, "SHIPPED"),
    Order(8, 104, "Desk",      350.0, "PENDING"),
)

fun main() {
    task1(); task2(); task3(); task4(); task5()
}

fun task1() {
    println("=== Task 1: filter / map / sort ===")

    val deliveredProducts = orders
        .filter  { it.status == "DELIVERED" }
        .map     { it.product }
        .sorted()
    println(deliveredProducts)  // [Laptop, Monitor, Mouse]

    val totalRevenue = orders
        .filter { it.status != "CANCELLED" }
        .sumOf  { it.amount }
    println("Total: $totalRevenue")  // 2960.0

    val top3 = orders
        .filter      { it.status != "CANCELLED" }
        .sortedByDescending { it.amount }
        .take(3)
    top3.forEach { println("${it.product}: ${it.amount}") }
}

fun task2() {
    println("\n=== Task 2: groupBy & aggregate ===")

    val revenueByCustomer = orders
        .groupBy   { it.customerId }
        .mapValues { (_, list) -> list.sumOf { it.amount } }
    revenueByCustomer.forEach { (id, total) -> println("Customer $id: $total") }

    val countByStatus = orders
        .groupBy { it.status }
        .mapValues { (_, list) -> list.size }
    countByStatus.forEach { (status, count) -> println("$status: $count") }

    val topCustomer = orders
        .groupBy   { it.customerId }
        .mapValues { (_, list) -> list.sumOf { it.amount } }
        .maxBy     { it.value }
        .key
    println("Top customer: $topCustomer")
}

fun task3() {
    println("\n=== Task 3: any / all / none / partition ===")

    println("Has pending: ${orders.any { it.status == "PENDING" }}")         // true
    println("All > 30: ${orders.all { it.amount > 30.0 }}")                  // true
    println("No expensive cancelled: ${orders.none { it.status == "CANCELLED" && it.amount > 500 }}")  // true

    val (delivered, notDelivered) = orders.partition { it.status == "DELIVERED" }
    println("Delivered: ${delivered.size}, Not: ${notDelivered.size}")
}

fun task4() {
    println("\n=== Task 4: zip / flatMap / chunked ===")

    val customerNames = mapOf(101 to "Alice", 102 to "Bob", 103 to "Charlie", 104 to "Diana")

    val customerOrders = orders
        .groupBy   { it.customerId }
        .map       { (id, list) ->
            val name = customerNames[id] ?: "Unknown"
            val products = list.joinToString(", ") { it.product }
            "$name: $products"
        }
    customerOrders.forEach { println(it) }

    val pages = orders.chunked(3)
    pages.forEachIndexed { index, page -> println("Page ${index + 1}: ${page.size} orders") }

    val orderStatuses = listOf(
        listOf("PENDING", "SHIPPED"),
        listOf("DELIVERED"),
        listOf("CANCELLED", "PENDING"),
        listOf("SHIPPED", "DELIVERED")
    )
    val uniqueStatuses = orderStatuses.flatMap { it }.distinct()
    println(uniqueStatuses)
}

fun task5() {
    println("\n=== Task 5: Sequence ===")

    // generateSequence — создаёт потенциально бесконечную последовательность
    val primes = generateSequence(100) { it + 1 }
        .filter { isPrime(it) }
        .take(5)
        .toList()
    println(primes)  // [101, 103, 107, 109, 113]

    // List — eager: создаёт промежуточные списки на каждом шаге
    val t1 = System.currentTimeMillis()
    val resultList = (1..1_000_000)
        .filter { it > 500_000 && it % 7 == 0 }
        .firstOrNull()
    val listTime = System.currentTimeMillis() - t1

    // Sequence — lazy: останавливается как только нашёл первый элемент
    val t2 = System.currentTimeMillis()
    val resultSeq = (1..1_000_000).asSequence()
        .filter { it > 500_000 && it % 7 == 0 }
        .firstOrNull()
    val seqTime = System.currentTimeMillis() - t2

    println("List result: $resultList, time: ${listTime}ms")
    println("Seq  result: $resultSeq,  time: ${seqTime}ms")
    // Sequence значительно быстрее — остановился на первом совпадении!
}

fun isPrime(n: Int): Boolean {
    if (n < 2) return false
    for (i in 2..Math.sqrt(n.toDouble()).toInt()) {
        if (n % i == 0) return false
    }
    return true
}

