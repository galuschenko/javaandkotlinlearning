/**
 * Упражнение 06: Coroutines
 * Тема: suspend, launch, async/await, Flow, Dispatcher
 *
 * Зависимость (build.gradle.kts):
 *   implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
 *
 * Задача: реализуй TODO блоки.
 * Решение: Exercise06CoroutinesSolution.kt
 */

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

// ─── Модели ───
data class User(val id: Int, val name: String)
data class Post(val userId: Int, val title: String)
data class UserWithPosts(val user: User, val posts: List<Post>)

// ─── Имитация API (с задержками как реальные сетевые вызовы) ───
suspend fun fetchUser(id: Int): User {
    delay(300)
    return User(id, "User_$id")
}

suspend fun fetchPosts(userId: Int): List<Post> {
    delay(500)
    return listOf(
        Post(userId, "Post 1 by User $userId"),
        Post(userId, "Post 2 by User $userId"),
    )
}

suspend fun fetchScore(userId: Int): Int {
    delay(200)
    return (50..100).random()
}

fun main() = runBlocking {
    task1()
    task2()
    task3()
    task4()
}

// ─────────────────────────────────────────────────────────────────
// Задание 1: Последовательный vs Параллельный запрос
// ─────────────────────────────────────────────────────────────────
suspend fun task1() {
    println("=== Task 1: Sequential vs Parallel ===")

    // TODO: сделай ПОСЛЕДОВАТЕЛЬНЫЙ запрос user + posts для userId=1
    // Замерь время — должно быть около 300+500=800ms
    // val start = System.currentTimeMillis()
    // val user  = ...
    // val posts = ...
    // println("Sequential: ${System.currentTimeMillis() - start}ms")
    // println("${user.name}: ${posts.size} posts")

    // TODO: сделай ПАРАЛЛЕЛЬНЫЙ запрос user + posts для userId=2
    // Используй async + await. Замерь время — должно быть около max(300,500)=500ms
    // val start2 = System.currentTimeMillis()
    // val userD  = ...  // async
    // val postsD = ...  // async
    // val user2  = userD.await()
    // val posts2 = postsD.await()
    // println("Parallel: ${System.currentTimeMillis() - start2}ms")
}

// ─────────────────────────────────────────────────────────────────
// Задание 2: awaitAll — параллельная загрузка списка
// ─────────────────────────────────────────────────────────────────
suspend fun task2() = coroutineScope {
    println("\n=== Task 2: awaitAll ===")

    val userIds = listOf(1, 2, 3, 4, 5)

    // TODO: загрузи всех пользователей параллельно через async + awaitAll
    // Замерь время — должно быть около 300ms (а не 300*5=1500ms)
    // val start = System.currentTimeMillis()
    // val users: List<User> = userIds.map { id -> async { fetchUser(id) } }.awaitAll()
    // println("Loaded ${users.size} users in ${System.currentTimeMillis() - start}ms")

    // TODO: загрузи UserWithPosts для каждого пользователя параллельно
    // Для каждого userId: параллельно fetchUser + fetchPosts через async
    // val usersWithPosts: List<UserWithPosts> = ...
    // usersWithPosts.forEach { println("${it.user.name}: ${it.posts.size} posts") }
}

// ─────────────────────────────────────────────────────────────────
// Задание 3: launch + Job — fire and forget + отмена
// ─────────────────────────────────────────────────────────────────
suspend fun task3() = coroutineScope {
    println("\n=== Task 3: launch & cancel ===")

    // TODO: запусти повторяющийся "heartbeat" через launch:
    // каждые 200ms выводит "♥ heartbeat <n>"
    // Запусти задачу на 1 секунду потом отмени через job.cancel()
    // val job = launch { ... }
    // delay(1000)
    // job.cancel()
    // println("Heartbeat stopped")

    // TODO: запусти задачу которая бросает исключение через launch
    // Поймай его через CoroutineExceptionHandler
    // val handler = CoroutineExceptionHandler { _, e -> println("Caught: ${e.message}") }
    // val failingJob = launch(handler) { ... }
    // failingJob.join()
}

// ─────────────────────────────────────────────────────────────────
// Задание 4: Flow — поток данных
// ─────────────────────────────────────────────────────────────────
suspend fun task4() {
    println("\n=== Task 4: Flow ===")

    // TODO: создай Flow который эмитит числа от 1 до 10 с задержкой 100ms
    // Примени filter (только чётные), map (возвести в квадрат), take(3)
    // Собери через collect и выведи значения
    // val flow: Flow<Int> = flow { ... }
    // flow.filter { ... }.map { ... }.take(3).collect { println(it) }
    // Ожидаемый вывод: 4, 16, 36

    // TODO: создай функцию tickerFlow(from: Int, to: Int, delayMs: Long): Flow<Int>
    // которая эмитит числа от from до to с задержкой delayMs
    // Используй withTimeoutOrNull для ограничения общего времени
    // withTimeoutOrNull(500) {
    //     tickerFlow(1, 100, 100).collect { println("Tick: $it") }
    // }
    // println("Ticker done")

    // TODO: преобразуй список пользователей в Flow и обогати каждого score
    // val userFlow: Flow<Pair<User, Int>> = listOf(1, 2, 3).asFlow()
    //     .map { id -> fetchUser(id) }
    //     .map { user -> user to fetchScore(user.id) }
    // userFlow.collect { (user, score) -> println("${user.name}: $score") }
}

// TODO: реализуй tickerFlow
fun tickerFlow(from: Int, to: Int, delayMs: Long): Flow<Int> = flow {
    // TODO
}

