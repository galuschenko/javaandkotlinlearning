/**
 * Решение: Exercise 06 — Coroutines
 */

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class User(val id: Int, val name: String)
data class Post(val userId: Int, val title: String)
data class UserWithPosts(val user: User, val posts: List<Post>)

suspend fun fetchUser(id: Int): User { delay(300); return User(id, "User_$id") }
suspend fun fetchPosts(userId: Int): List<Post> {
    delay(500)
    return listOf(Post(userId, "Post 1 by User $userId"), Post(userId, "Post 2 by User $userId"))
}
suspend fun fetchScore(userId: Int): Int { delay(200); return (50..100).random() }

fun main() = runBlocking {
    task1()
    task2()
    task3()
    task4()
}

suspend fun task1() {
    println("=== Task 1: Sequential vs Parallel ===")

    // Последовательно — 300 + 500 = ~800ms
    var start = System.currentTimeMillis()
    val user1  = fetchUser(1)
    val posts1 = fetchPosts(1)
    println("Sequential: ${System.currentTimeMillis() - start}ms")
    println("${user1.name}: ${posts1.size} posts")

    // Параллельно — max(300, 500) = ~500ms
    start = System.currentTimeMillis()
    val userD  = coroutineScope { async { fetchUser(2) } }
    val postsD = coroutineScope { async { fetchPosts(2) } }
    // На практике запускать так — оба async должны быть в одном coroutineScope:
    coroutineScope {
        val uD = async { fetchUser(3) }
        val pD = async { fetchPosts(3) }
        val u = uD.await()
        val p = pD.await()
        println("Parallel: ${System.currentTimeMillis() - start}ms")
        println("${u.name}: ${p.size} posts")
    }
}

suspend fun task2() = coroutineScope {
    println("\n=== Task 2: awaitAll ===")

    val userIds = listOf(1, 2, 3, 4, 5)

    val start = System.currentTimeMillis()
    val users = userIds.map { id -> async { fetchUser(id) } }.awaitAll()
    println("Loaded ${users.size} users in ${System.currentTimeMillis() - start}ms")

    val usersWithPosts = userIds.map { id ->
        async {
            val user  = fetchUser(id)
            val posts = fetchPosts(id)
            UserWithPosts(user, posts)
        }
    }.awaitAll()
    usersWithPosts.forEach { println("${it.user.name}: ${it.posts.size} posts") }
}

suspend fun task3() = coroutineScope {
    println("\n=== Task 3: launch & cancel ===")

    var count = 0
    val job = launch {
        while (isActive) {
            println("♥ heartbeat ${++count}")
            delay(200)
        }
    }
    delay(1000)
    job.cancel()
    job.join()
    println("Heartbeat stopped after $count ticks")

    val handler = CoroutineExceptionHandler { _, e ->
        println("Caught: ${e.message}")
    }
    val failingJob = launch(handler) {
        delay(100)
        throw RuntimeException("Something went wrong!")
    }
    failingJob.join()
}

suspend fun task4() {
    println("\n=== Task 4: Flow ===")

    // Flow с операторами
    val numbersFlow = flow {
        for (i in 1..10) {
            emit(i)
            delay(100)
        }
    }
    numbersFlow
        .filter { it % 2 == 0 }
        .map    { it * it }
        .take(3)
        .collect { println(it) }  // 4, 16, 36

    // tickerFlow с timeout
    println("--- Ticker ---")
    withTimeoutOrNull(500) {
        tickerFlow(1, 100, 100).collect { println("Tick: $it") }
    }
    println("Ticker done")

    // Flow + suspend map
    println("--- User scores ---")
    val userFlow = listOf(1, 2, 3).asFlow()
        .map { id -> fetchUser(id) }
        .map { user -> user to fetchScore(user.id) }
    userFlow.collect { (user, score) -> println("${user.name}: $score") }
}

fun tickerFlow(from: Int, to: Int, delayMs: Long): Flow<Int> = flow {
    for (i in from..to) {
        emit(i)
        delay(delayMs)
    }
}

