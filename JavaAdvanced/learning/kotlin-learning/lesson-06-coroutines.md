# Урок 6: Coroutines — асинхронность без боли

## 🎯 Цель урока
Coroutines — ответ Kotlin на CompletableFuture и Virtual Threads. Асинхронный код выглядит как синхронный. Никаких callback hell, никакого `thenApply(thenApply(thenApply(...)))`.

---

## 📚 1. Проблема и решение

```kotlin
// Java CompletableFuture — читать тяжело
CompletableFuture<String> result = fetchUser(id)
    .thenApply(user -> user.getName())
    .thenCompose(name -> fetchOrders(name))
    .thenApply(orders -> format(orders))
    .exceptionally(ex -> "Error: " + ex.getMessage());

// Kotlin Coroutines — выглядит как обычный последовательный код!
suspend fun getFormattedOrders(id: Long): String {
    val user   = fetchUser(id)        // приостанавливается, не блокирует поток
    val orders = fetchOrders(user.name) // то же самое
    return format(orders)
}
// Под капотом — асинхронно. Снаружи — читается линейно.
```

---

## 📚 2. suspend — функция которая умеет "паузировать"

```kotlin
// suspend function = функция, которая может приостановиться
// без блокировки потока (отличие от Thread.sleep!)

suspend fun fetchUser(id: Long): User {
    delay(1000)  // suspend — не блокирует поток (vs Thread.sleep — блокирует!)
    return User("Alex", 30, "alex@mail.com")
}

// Вызывать suspend функцию можно только из:
// 1. Другой suspend функции
// 2. Coroutine builder (launch, async, runBlocking)

// Это НЕ скомпилируется:
fun main() {
    fetchUser(1)  // ❌ Suspend function called from non-suspend context
}
```

---

## 📚 3. Coroutine builders: launch и async

```kotlin
import kotlinx.coroutines.*

fun main() = runBlocking {  // runBlocking — запускает coroutine в текущем потоке (для main/тестов)

    // launch — запускает coroutine "и забыл" (fire-and-forget), возвращает Job
    val job = launch {
        delay(1000)
        println("Coroutine done!")
    }

    println("Main continues...")  // печатается сразу!
    job.join()                    // ждём завершения (как Future.get())
    println("Job finished")

    // async — запускает coroutine с РЕЗУЛЬТАТОМ, возвращает Deferred<T>
    val deferred: Deferred<String> = async {
        delay(500)
        "Result from async"
    }
    val value = deferred.await()  // suspend — ждёт результата
    println(value)
}
```

---

## 📚 4. Параллельное выполнение

```kotlin
suspend fun fetchUserData(id: Long) = coroutineScope {
    // Последовательно — сначала user, потом orders (1000ms + 800ms = 1800ms)
    val user   = fetchUser(id)
    val orders = fetchOrders(id)

    // Параллельно — запускаем оба одновременно (max(1000ms, 800ms) = 1000ms!)
    val userDeferred   = async { fetchUser(id) }
    val ordersDeferred = async { fetchOrders(id) }

    val user2   = userDeferred.await()   // ждём оба
    val orders2 = ordersDeferred.await()

    Dashboard(user2, orders2)
}

// Ждать ВСЕ результаты: awaitAll
suspend fun fetchMany(ids: List<Long>): List<User> = coroutineScope {
    ids.map { id -> async { fetchUser(id) } }
       .awaitAll()  // запускает все параллельно, ждёт всех
}
```

---

## 📚 5. Coroutine Scope и отмена

```kotlin
// CoroutineScope — контекст для запуска корутин
// При отмене scope — отменяются ВСЕ дочерние корутины (structured concurrency)

class UserViewModel : ViewModel() {
    // viewModelScope отменяется когда ViewModel уничтожается
    fun loadUser(id: Long) = viewModelScope.launch {
        try {
            val user = fetchUser(id)  // если scope отменён — выбросит CancellationException
            updateUi(user)
        } catch (e: CancellationException) {
            throw e  // ВАЖНО: всегда перебрасывай CancellationException!
        } catch (e: Exception) {
            showError(e.message)
        }
    }
}

// Отмена — кооперативная. Suspend functions проверяют отмену сами.
// Длинные CPU-операции должны проверять isActive:
suspend fun heavyComputation() = coroutineScope {
    for (i in 1..1_000_000) {
        if (!isActive) return@coroutineScope  // проверяем отмену
        process(i)
    }
}
```

---

## 📚 6. Flow — реактивные потоки данных

```kotlin
// Flow<T> = асинхронная последовательность значений
// Как Java's Flux (Project Reactor) или RxJava Observable

import kotlinx.coroutines.flow.*

// Создание Flow
fun tickerFlow(period: Long): Flow<Int> = flow {
    var count = 0
    while (true) {
        emit(count++)      // emit — "выпустить" значение
        delay(period)
    }
}

// Flow из коллекции
val flow = listOf(1, 2, 3).asFlow()

// Операции над Flow — те же что для Collections!
fun processFlow() = flow {
    emit(1); emit(2); emit(3); emit(4); emit(5)
}
    .filter { it % 2 == 0 }
    .map    { it * it }
    .take   (2)

// Терминальная операция — collect запускает Flow
runBlocking {
    processFlow().collect { value ->
        println(value)  // 4, 16
    }

    // Удобные терминальные операции
    val list  = processFlow().toList()
    val first = processFlow().first()
    val sum   = processFlow().fold(0) { acc, v -> acc + v }
}

// stateFlow / sharedFlow — для UI state (Android)
val state = MutableStateFlow(0)  // StateFlow — всегда есть текущее значение
state.value = 42
state.collect { println("State: $it") }  // получаем все изменения
```

---

## 📚 7. Dispatchers — на каком потоке выполнять

```kotlin
// Dispatcher определяет поток/пул потоков для корутины

withContext(Dispatchers.IO) {        // I/O пул — для сети, БД, файлов
    val data = readFile("data.txt")
}

withContext(Dispatchers.Default) {   // CPU пул — для вычислений
    val result = heavyComputation()
}

withContext(Dispatchers.Main) {      // Главный поток UI (Android)
    updateUI(result)
}

// Паттерн: suspend функции сами переключают контекст
class UserRepository {
    suspend fun getUser(id: Long): User = withContext(Dispatchers.IO) {
        database.query("SELECT * FROM users WHERE id = $id")
    }
}

// Вызывающий не знает о потоке — просто вызывает как обычную функцию:
suspend fun refresh() {
    val user = repository.getUser(42)  // автоматически на IO потоке
    display(user)                       // возвращается на текущий контекст
}
```

---

## 📚 8. Coroutines vs Java — сравнение

| | Java | Kotlin Coroutines |
|---|---|---|
| Параллельная задача | `CompletableFuture.supplyAsync()` | `async { }` |
| Ждать результат | `.get()` / `.join()` | `.await()` |
| Fire-and-forget | `executor.submit()` | `launch { }` |
| Ждать несколько | `CompletableFuture.allOf()` | `awaitAll()` |
| Поток данных | `Flux<T>` (Reactor) | `Flow<T>` |
| Отмена | Сложно (future.cancel нечёткий) | Structured concurrency |
| Читаемость | Callback цепочки | Линейный код |

---

## 🎯 Практика

Открой файл `exercises/Exercise06Coroutines.kt` и выполни задания!

---

## ✅ Чек-лист

- [ ] Понимаю что такое `suspend` функция и чем отличается от обычной
- [ ] Знаю разницу `launch` (fire-and-forget) vs `async` (с результатом)
- [ ] Умею запускать задачи параллельно через `async + awaitAll`
- [ ] Понимаю structured concurrency — отмена scope отменяет всё
- [ ] Знаю `Flow` — создание и терминальные операции
- [ ] Понимаю `Dispatchers.IO` / `Default` / `Main` — и когда что использовать
- [ ] Умею `withContext` для переключения диспатчера внутри suspend функции

---

**Ты освоил Kotlin! 🎉 Дальше: практика, Spring с Kotlin, Android разработка.**

