# Урок 6: Concurrency — многопоточность в Java

## 🎯 Цель урока
Понять модель многопоточности Java по-настоящему: от жизненного цикла Thread'а до современного асинхронного кода. Разобраться с race condition, deadlock, синхронизацией, пулами потоков и CompletableFuture.

---

## 📚 1. Зачем нужна многопоточность?

```java
// ОДНОПОТОЧНО — последовательно, долго:
String user    = fetchUser("123");     // 500ms
String orders  = fetchOrders("123");   // 700ms
String history = fetchHistory("123");  // 400ms
// Итого: 1600ms

// МНОГОПОТОЧНО — параллельно:
CompletableFuture<String> userF    = CompletableFuture.supplyAsync(() -> fetchUser("123"));
CompletableFuture<String> ordersF  = CompletableFuture.supplyAsync(() -> fetchOrders("123"));
CompletableFuture<String> historyF = CompletableFuture.supplyAsync(() -> fetchHistory("123"));
CompletableFuture.allOf(userF, ordersF, historyF).join();
// Итого: ~700ms (столько сколько самая долгая задача)
```

Многопоточность нужна для:
- **Параллелизации** — делать несколько вещей одновременно
- **Отзывчивости** — UI не зависает пока грузятся данные
- **Утилизации CPU** — несколько ядер процессора

---

## 📚 2. Thread — жизненный цикл и состояния

### Создание потока (3 способа):
```java
// Способ 1: наследование (плохо — в Java нет множественного наследования)
class MyThread extends Thread {
    @Override
    public void run() {
        System.out.println("Поток: " + Thread.currentThread().getName());
    }
}
new MyThread().start(); // start() — запускает новый поток! run() — просто вызов метода

// Способ 2: через Runnable (лучше — разделение задачи и механизма запуска)
Runnable task = () -> System.out.println("Поток: " + Thread.currentThread().getName());
Thread t = new Thread(task, "my-thread");
t.start();
t.join(); // текущий поток ЖДЁТ пока t завершится

// Способ 3: Virtual Threads (Java 21) — ОЧЕНЬ дёшевые, миллионы одновременно!
Thread vt = Thread.ofVirtual().name("virtual-1").start(() -> {
    System.out.println("Virtual thread!");
});
```

### Состояния (жизненный цикл) потока:
```
NEW → RUNNABLE → RUNNING
                    ↓            ↓
                BLOCKED      WAITING / TIMED_WAITING
                    ↓            ↓
                RUNNABLE ←───────┘
                    ↓
               TERMINATED
```

```java
Thread t = new Thread(() -> {
    try {
        Thread.sleep(1000); // TIMED_WAITING — ждём таймер
    } catch (InterruptedException e) {
        Thread.currentThread().interrupt(); // восстанавливаем флаг!
    }
});

System.out.println(t.getState()); // NEW
t.start();
System.out.println(t.getState()); // RUNNABLE или TIMED_WAITING
t.join();
System.out.println(t.getState()); // TERMINATED
```

| Состояние | Когда |
|-----------|-------|
| `NEW` | Создан, но `start()` не вызван |
| `RUNNABLE` | Готов к выполнению или выполняется |
| `BLOCKED` | Ждёт получения монитора (lock) |
| `WAITING` | Ждёт вечно — `wait()`, `join()` без таймаута |
| `TIMED_WAITING` | Ждёт с таймаутом — `sleep()`, `wait(ms)`, `join(ms)` |
| `TERMINATED` | Завершён |

### sleep vs wait vs join:
```java
Thread.sleep(1000);   // поток спит 1с, НЕ отпускает lock
object.wait();        // поток спит И отпускает монитор объекта (ждёт notify)
thread.join();        // текущий поток ждёт завершения другого потока
```

---

## 📚 3. ExecutorService — пул потоков

```java
// Создание пула
ExecutorService pool = Executors.newFixedThreadPool(4);      // 4 постоянных потока
ExecutorService cached = Executors.newCachedThreadPool();    // динамически растёт
ExecutorService single = Executors.newSingleThreadExecutor(); // 1 поток, очередь задач

// submit Runnable (без результата)
pool.submit(() -> System.out.println("Task 1"));

// submit Callable (с результатом!)
Future<Integer> future = pool.submit(() -> {
    Thread.sleep(1000); // имитируем работу
    return 42;
});

// Получаем результат (блокирующий вызов!)
Integer result = future.get();           // ждёт сколько нужно
Integer result2 = future.get(5, TimeUnit.SECONDS); // ждёт максимум 5 сек

// ВАЖНО: всегда закрывай пул!
pool.shutdown();         // дождаться выполнения всех задач
pool.shutdownNow();      // прервать немедленно
```

### try-with-resources (Java 19+):
```java
try (ExecutorService pool = Executors.newFixedThreadPool(4)) {
    pool.submit(() -> System.out.println("Task"));
} // автоматически shutdown()
```

---

## 📚 4. Race Condition и синхронизация

### Race Condition — почему счётчик врёт:
```java
// counter++ — это НЕ одна операция! Это три:
// 1. Прочитать counter (допустим, 5)
// 2. Прибавить 1 (6)
// 3. Записать обратно (6)
// Если два потока выполняют это одновременно — оба читают 5, оба пишут 6!
// Вместо ожидаемого 7 получаем 6. Это и есть race condition.

class Counter {
    private int value = 0; // не потокобезопасно!

    public void increment() { value++; } // три операции — не атомарно
    public int get() { return value; }
}
```

### Решение 1: `synchronized`
```java
class SafeCounter {
    private int value = 0;

    // Только один поток одновременно может войти в synchronized-метод
    public synchronized void increment() {
        value++; // теперь атомарно (под защитой монитора объекта)
    }

    // synchronized блок — гранулярнее, можно синхронизировать часть метода
    private final Object lock = new Object();
    public void reset() {
        synchronized (lock) {
            value = 0;
        }
        // этот код выполняется без блокировки
        System.out.println("Reset done");
    }

    public int get() { return value; }
}
```

### Решение 2: `volatile` — только для видимости, не атомарности!
```java
// volatile гарантирует:
// 1. Все потоки видят АКТУАЛЬНОЕ значение (не из кэша CPU)
// 2. Записи видны другим потокам в правильном порядке
// НО: volatile НЕ делает операции атомарными!

class StopFlag {
    private volatile boolean running = true; // ✅ volatile нужен здесь

    public void stop() {
        running = false; // одна запись — атомарна, volatile достаточно
    }

    public void run() {
        while (running) { // читает актуальное значение
            doWork();
        }
    }
}

// ❌ volatile НЕ решает race condition для counter++:
private volatile int counter = 0; // всё равно не потокобезопасно для ++
```

| | `volatile` | `synchronized` | `Atomic*` |
|---|---|---|---|
| Видимость | ✅ | ✅ | ✅ |
| Атомарность | ❌ | ✅ | ✅ |
| Производительность | Высокая | Средняя | Высокая |
| Для чего | Флаги, статусы | Составные операции | Счётчики, CAS |

### Решение 3: `Atomic*` классы — без локов, быстрее!
```java
import java.util.concurrent.atomic.*;

AtomicInteger counter = new AtomicInteger(0);
counter.incrementAndGet();          // возвращает новое значение (1)
counter.getAndIncrement();          // возвращает старое значение (1), увеличивает до 2
counter.addAndGet(5);               // +5 атомарно
counter.compareAndSet(7, 0);        // CAS: если 7 → установить 0 (returns true)

AtomicBoolean flag = new AtomicBoolean(false);
flag.compareAndSet(false, true);    // установить true только если было false

AtomicReference<String> ref = new AtomicReference<>("initial");
ref.compareAndSet("initial", "updated"); // атомарная замена объекта
```

---

## 📚 5. wait / notify — коммуникация между потоками

`wait()` и `notify()` — это механизм сигнализации между потоками через монитор объекта:

```java
// Классический паттерн: один поток производит данные, другой потребляет
class MessageQueue {
    private String message = null;
    private final Object lock = new Object();

    // Производитель: кладёт сообщение и будит потребителя
    public void produce(String msg) throws InterruptedException {
        synchronized (lock) {
            while (message != null) {
                lock.wait(); // Ждём пока потребитель не заберёт предыдущее
                             // wait() ОТПУСКАЕТ монитор! (в отличие от sleep)
            }
            message = msg;
            System.out.println("Produced: " + msg);
            lock.notify(); // будим одного ожидающего потока
            // lock.notifyAll() — будим всех ожидающих
        }
    }

    // Потребитель: берёт сообщение и будит производителя
    public String consume() throws InterruptedException {
        synchronized (lock) {
            while (message == null) {
                lock.wait(); // ждём пока производитель не положит сообщение
            }
            String msg = message;
            message = null;
            System.out.println("Consumed: " + msg);
            lock.notify();
            return msg;
        }
    }
}
```

> ⚠️ **Правило:** `wait()` всегда вызывай в `while`, не в `if`!
> Потоки могут просыпаться "spurious wakeup" (без notify). `while` защищает от этого.

---

## 📚 6. ReentrantLock — более гибкая блокировка

`synchronized` прост, но ограничен. `ReentrantLock` даёт больше контроля:

```java
import java.util.concurrent.locks.*;

class BankAccount {
    private double balance;
    private final ReentrantLock lock = new ReentrantLock();

    public void deposit(double amount) {
        lock.lock(); // захватить блокировку
        try {
            balance += amount;
        } finally {
            lock.unlock(); // ВСЕГДА в finally — даже если исключение!
        }
    }

    public boolean tryTransfer(BankAccount other, double amount) {
        // tryLock — не блокирует если занято, возвращает false
        if (lock.tryLock()) {
            try {
                if (other.lock.tryLock()) {
                    try {
                        this.balance -= amount;
                        other.balance += amount;
                        return true;
                    } finally {
                        other.lock.unlock();
                    }
                }
            } finally {
                lock.unlock();
            }
        }
        return false; // не смогли получить оба лока — попробуй снова
    }
}
```

### ReentrantReadWriteLock — разделяем чтение и запись:
```java
// Идея: много потоков могут читать ОДНОВРЕМЕННО, но запись — только один!
class CachedData {
    private Map<String, String> cache = new HashMap<>();
    private final ReadWriteLock rwLock = new ReentrantReadWriteLock();
    private final Lock readLock  = rwLock.readLock();
    private final Lock writeLock = rwLock.writeLock();

    public String get(String key) {
        readLock.lock(); // много потоков могут читать одновременно
        try {
            return cache.get(key);
        } finally {
            readLock.unlock();
        }
    }

    public void put(String key, String value) {
        writeLock.lock(); // только один поток пишет, все читатели ждут
        try {
            cache.put(key, value);
        } finally {
            writeLock.unlock();
        }
    }
}
```

### Condition — замена wait/notify с именованными условиями:
```java
class BoundedBuffer<T> {
    private final Queue<T> buffer = new LinkedList<>();
    private final int capacity;
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition notFull  = lock.newCondition(); // "не полный"
    private final Condition notEmpty = lock.newCondition(); // "не пустой"

    public BoundedBuffer(int capacity) { this.capacity = capacity; }

    public void put(T item) throws InterruptedException {
        lock.lock();
        try {
            while (buffer.size() == capacity) {
                notFull.await(); // ждём пока не освободится место
            }
            buffer.add(item);
            notEmpty.signal(); // сигнализируем что появился элемент
        } finally {
            lock.unlock();
        }
    }

    public T take() throws InterruptedException {
        lock.lock();
        try {
            while (buffer.isEmpty()) {
                notEmpty.await(); // ждём пока не появится элемент
            }
            T item = buffer.poll();
            notFull.signal(); // сигнализируем что освободилось место
            return item;
        } finally {
            lock.unlock();
        }
    }
}
```

---

## 📚 7. BlockingQueue — Producer-Consumer паттерн

`BlockingQueue` — потокобезопасная очередь с блокировкой. Лучше чем wait/notify вручную!

```java
import java.util.concurrent.*;

// Производитель кладёт данные, потребитель забирает
// BlockingQueue делает всю синхронизацию ЗА ТЕБЯ

BlockingQueue<String> queue = new LinkedBlockingQueue<>(10); // ёмкость 10

// Производитель (в своём потоке)
Runnable producer = () -> {
    for (int i = 0; i < 20; i++) {
        try {
            String item = "item-" + i;
            queue.put(item); // блокирует если очередь полна!
            System.out.println("Produced: " + item);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            break;
        }
    }
};

// Потребитель (в своём потоке)
Runnable consumer = () -> {
    while (!Thread.currentThread().isInterrupted()) {
        try {
            String item = queue.take(); // блокирует если очередь пуста!
            System.out.println("Consumed: " + item);
            Thread.sleep(100); // имитируем обработку
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            break;
        }
    }
};

ExecutorService pool = Executors.newFixedThreadPool(2);
pool.submit(producer);
pool.submit(consumer);
```

| Вид BlockingQueue | Особенность |
|---|---|
| `LinkedBlockingQueue` | Без ограничения (или с) — чаще всего |
| `ArrayBlockingQueue` | Фиксированный размер, bounded |
| `PriorityBlockingQueue` | Очередь с приоритетом |
| `SynchronousQueue` | Размер 0, передаёт напрямую потоку |
| `DelayQueue` | Элементы доступны только после задержки |

---

## 📚 8. Deadlock — тупик и как его избежать

**Deadlock** — два потока ждут друг друга вечно:

```java
// КЛАССИЧЕСКИЙ DEADLOCK:
Object lockA = new Object();
Object lockB = new Object();

// Поток 1: захватывает A, затем пытается захватить B
Thread t1 = new Thread(() -> {
    synchronized (lockA) {
        System.out.println("T1: захватил A");
        try { Thread.sleep(100); } catch (InterruptedException e) {}
        synchronized (lockB) { // ЖДЁТ B, которым владеет T2
            System.out.println("T1: захватил B");
        }
    }
});

// Поток 2: захватывает B, затем пытается захватить A
Thread t2 = new Thread(() -> {
    synchronized (lockB) {
        System.out.println("T2: захватил B");
        try { Thread.sleep(100); } catch (InterruptedException e) {}
        synchronized (lockA) { // ЖДЁТ A, которым владеет T1
            System.out.println("T2: захватил A");
        }
    }
});
// T1 ждёт T2, T2 ждёт T1 — программа зависла навсегда!
```

### Как избежать deadlock:
```java
// Способ 1: всегда захватывать локи в ОДНОМ порядке
// Поток 1 и Поток 2 оба захватывают сначала A, потом B — deadlock невозможен!
synchronized (lockA) {
    synchronized (lockB) {
        // ...
    }
}

// Способ 2: tryLock с таймаутом (ReentrantLock)
boolean gotA = lockA.tryLock(500, TimeUnit.MILLISECONDS);
if (gotA) {
    try {
        boolean gotB = lockB.tryLock(500, TimeUnit.MILLISECONDS);
        if (gotB) {
            try {
                // работаем с A и B
            } finally { lockB.unlock(); }
        }
        // не получили B — отпустим A и попробуем снова
    } finally { lockA.unlock(); }
}

// Способ 3: использовать высокоуровневые абстракции (ConcurrentHashMap,
// BlockingQueue) которые внутри уже правильно синхронизированы
```

---

## 📚 9. ThreadLocal — переменная "своя для каждого потока"

```java
// ThreadLocal — каждый поток имеет СВОЁ значение переменной
// Идеально для: user context, database connections, date formatters

ThreadLocal<String> userContext = new ThreadLocal<>();

// В потоке 1:
userContext.set("user-alice");
System.out.println(userContext.get()); // "user-alice"

// В потоке 2 (другой поток):
userContext.set("user-bob");
System.out.println(userContext.get()); // "user-bob" — не "user-alice"!

// Удалить после использования (особенно важно в thread pool!)
userContext.remove();
```

### Реальный пример — user context в Spring-приложении:
```java
public class SecurityContext {
    // Каждый HTTP-запрос выполняется в своём потоке
    // ThreadLocal хранит пользователя ДЛЯ ЭТОГО потока
    private static final ThreadLocal<User> currentUser = new ThreadLocal<>();

    public static void setUser(User user) {
        currentUser.set(user);
    }

    public static User getUser() {
        return currentUser.get();
    }

    public static void clear() {
        currentUser.remove(); // ОБЯЗАТЕЛЬНО в конце запроса!
    }
}

// В фильтре (до обработки запроса):
SecurityContext.setUser(authenticatedUser);

// В сервисе (в том же потоке):
User user = SecurityContext.getUser(); // получаем без передачи в каждый метод

// В конце запроса:
SecurityContext.clear(); // иначе в thread pool следующий запрос увидит старого пользователя!
```

> ⚠️ **Важно:** При использовании thread pools **всегда** вызывай `remove()` после завершения задачи. Потоки переиспользуются, и ThreadLocal из прошлой задачи останется!

---

## 📚 10. CompletableFuture — современный асинхронный код

`CompletableFuture` — это Java-промис. Позволяет составлять асинхронные пайплайны.

```java
// Запустить задачу асинхронно (runAsync — без результата)
CompletableFuture<Void> cf1 = CompletableFuture.runAsync(() ->
    System.out.println("Async task in: " + Thread.currentThread().getName())
);

// supplyAsync — с результатом
CompletableFuture<String> cf2 = CompletableFuture.supplyAsync(() -> {
    // Симулируем HTTP запрос
    return "data from server";
});

// По умолчанию используется ForkJoinPool.commonPool()
// Лучше указывать свой пул:
ExecutorService myPool = Executors.newFixedThreadPool(10);
CompletableFuture<String> cf3 = CompletableFuture.supplyAsync(
    () -> fetchData(), myPool
);
```

### Пайплайн: thenApply / thenAccept / thenRun
```java
CompletableFuture<String> pipeline = CompletableFuture
    .supplyAsync(() -> "user_123")          // String
    .thenApply(id -> fetchUser(id))         // String -> User
    .thenApply(user -> user.getName())      // User -> String
    .thenApply(String::toUpperCase);        // String -> String

// thenAccept — последний шаг без результата
CompletableFuture<Void> end = pipeline
    .thenAccept(name -> System.out.println("Hello, " + name));

// Блокируем и получаем результат
String result = pipeline.join(); // как get(), но без checked exception
```

### Обработка ошибок
```java
CompletableFuture<String> safe = CompletableFuture
    .supplyAsync(() -> {
        if (Math.random() > 0.5) throw new RuntimeException("Failed!");
        return "success";
    })
    .exceptionally(ex -> {
        System.err.println("Error: " + ex.getMessage());
        return "default_value"; // возвращаем fallback
    })
    .handle((result, ex) -> {  // handle: получает и результат И исключение
        if (ex != null) return "Error: " + ex.getMessage();
        return "OK: " + result;
    });
```

### Комбинирование нескольких задач
```java
CompletableFuture<String> userFuture    = CompletableFuture.supplyAsync(() -> fetchUser("123"));
CompletableFuture<String> profileFuture = CompletableFuture.supplyAsync(() -> fetchProfile("123"));

// thenCombine — объединяем два результата (оба выполняются параллельно!)
CompletableFuture<String> combined = userFuture.thenCombine(
    profileFuture,
    (user, profile) -> user + " | " + profile
);

// allOf — ждём ВСЕ задачи
CompletableFuture<Void> all = CompletableFuture.allOf(userFuture, profileFuture);
all.join(); // ждём всех

// anyOf — берём первый завершившийся результат
CompletableFuture<Object> first = CompletableFuture.anyOf(userFuture, profileFuture);
```

---

## 📚 11. Потокобезопасные коллекции

```java
// ❌ НЕ потокобезопасные (не используй в многопоточном коде!)
List<String> list = new ArrayList<>();     // потеря данных при concurrent add!
Map<String, Integer> map = new HashMap<>(); // бесконечный цикл при rehashing!

// ✅ Потокобезопасные альтернативы:

// ConcurrentHashMap — лучший выбор для Map (сегментированные локи, высокая производительность)
Map<String, Integer> concurrentMap = new ConcurrentHashMap<>();
concurrentMap.putIfAbsent("key", 0);                          // атомарно
concurrentMap.computeIfAbsent("user-1", id -> loadUser(id)); // атомарно
concurrentMap.merge("count", 1, Integer::sum);                // атомарное обновление

// CopyOnWriteArrayList — для частого чтения, редкой записи
// При каждой записи создаёт новую копию массива
List<String> copyOnWrite = new CopyOnWriteArrayList<>();
// Итерация ВСЕГДА безопасна (идёт по снимку), добавление — дорого

// Collections.synchronizedList — каждый метод под synchronized
// Внимание: итерация всё равно нужна в synchronized!
List<String> syncList = Collections.synchronizedList(new ArrayList<>());
synchronized (syncList) {       // итерацию надо синхронизировать явно!
    for (String s : syncList) { /* ... */ }
}
```

---

## 📚 12. CountDownLatch и Semaphore

```java
// CountDownLatch — ждём N событий (одноразовый)
CountDownLatch latch = new CountDownLatch(3); // ждём 3 сигнала

ExecutorService pool = Executors.newFixedThreadPool(3);
for (int i = 0; i < 3; i++) {
    final int taskNum = i;
    pool.submit(() -> {
        doWork(taskNum);
        latch.countDown(); // минус один счётчик
    });
}
latch.await(10, TimeUnit.SECONDS); // ждём максимум 10 сек
System.out.println("All tasks completed!");

// CyclicBarrier — N потоков ждут друг друга в точке встречи (многоразовый!)
CyclicBarrier barrier = new CyclicBarrier(3, () ->
    System.out.println("Все прибыли, продолжаем!")
);
// Каждый из 3 потоков вызывает barrier.await() — все трое ждут пока последний не придёт

// Semaphore — ограничение числа одновременных потоков
// Сценарий: не больше 10 одновременных HTTP-запросов
Semaphore semaphore = new Semaphore(10);

public String fetchUrl(String url) throws InterruptedException {
    semaphore.acquire(); // занять слот (блокирует если все 10 заняты)
    try {
        return httpClient.get(url);
    } finally {
        semaphore.release(); // ВСЕГДА освобождать в finally!
    }
}
```

---

## 🗺️ Когда что использовать — шпаргалка

| Задача | Инструмент |
|--------|-----------|
| Простой счётчик | `AtomicInteger` |
| Флаг состояния | `volatile boolean` |
| Критическая секция (любой код) | `synchronized` / `ReentrantLock` |
| Много читателей, мало писателей | `ReentrantReadWriteLock` |
| Producer-Consumer | `BlockingQueue` |
| Параллельные задачи с результатом | `CompletableFuture` |
| Ограничение параллелизма | `Semaphore` |
| Ждать N событий | `CountDownLatch` |
| Контекст на поток (user, session) | `ThreadLocal` |
| Потокобезопасный Map | `ConcurrentHashMap` |
| Частое чтение списка | `CopyOnWriteArrayList` |
| Миллионы лёгких задач (Java 21) | Virtual Threads |

---

## 🎯 Практика

Открой файл `exercises/Exercise06Concurrency.java` и выполни задания!

---

## ✅ Чек-лист

- [ ] Знаю 3 способа создания Thread и понимаю жизненный цикл (состояния)
- [ ] Понимаю разницу sleep / wait / join
- [ ] Знаю race condition и умею решать (synchronized / volatile / Atomic)
- [ ] Понимаю разницу volatile и synchronized (видимость vs атомарность)
- [ ] Умею использовать ReentrantLock и ReadWriteLock
- [ ] Понимаю deadlock и знаю как его избежать
- [ ] Умею использовать BlockingQueue для Producer-Consumer
- [ ] Знаю ThreadLocal и когда его применять (и удалять!)
- [ ] Умею создавать CompletableFuture пайплайны (thenApply/thenCombine/allOf)
- [ ] Знаю ConcurrentHashMap, CopyOnWriteArrayList
- [ ] Понимаю Virtual Threads (Java 21) и их преимущества

---

**Следующий урок:** Optional — никаких NullPointerException! 🛡️

