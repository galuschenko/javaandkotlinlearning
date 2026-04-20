import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.stream.*;

/**
 * Упражнение 6: Concurrency — Threads, Future, CompletableFuture
 */
public class Exercise06Concurrency {

    public static void main(String[] args) throws Exception {

        // ============================================
        // ЗАДАНИЕ 1: ExecutorService + Future
        // ============================================
        // TODO: Создай пул из 3 потоков.
        //       Отправь 5 задач — каждая возвращает квадрат своего номера (1*1, 2*2 ... 5*5)
        //       Собери все результаты в список и выведи.
        //       Не забудь закрыть пул!

        ExecutorService pool = null; // TODO
        List<Future<Integer>> futures = new ArrayList<>();

        // for (int i = 1; i <= 5; i++) { ... }

        List<Integer> results = new ArrayList<>();
        // for (Future<Integer> f : futures) { results.add(f.get()); }

        System.out.println("1. Squares: " + results); // [1, 4, 9, 16, 25]


        // ============================================
        // ЗАДАНИЕ 2: Race condition и AtomicInteger
        // ============================================
        // TODO: Запусти 10 потоков, каждый увеличивает счётчик 1000 раз.
        //       Используй AtomicInteger — результат должен всегда быть 10000.

        AtomicInteger counter = new AtomicInteger(0);
        ExecutorService pool2 = Executors.newFixedThreadPool(10);
        // CountDownLatch чтобы дождаться всех потоков
        CountDownLatch latch = new CountDownLatch(10);

        for (int i = 0; i < 10; i++) {
            pool2.submit(() -> {
                // TODO: 1000 раз увеличь counter
                latch.countDown();
            });
        }

        latch.await();
        pool2.shutdown();
        System.out.println("2. Counter (should be 10000): " + counter.get());


        // ============================================
        // ЗАДАНИЕ 3: CompletableFuture — базовый пайплайн
        // ============================================
        // TODO: Создай пайплайн:
        //   1. Асинхронно "загрузи" userId = "USR-42"
        //   2. Трансформируй в "User#42" (замени "USR-" на "User#")
        //   3. Переведи в верхний регистр
        //   4. Выведи результат через thenAccept

        CompletableFuture<Void> pipeline = CompletableFuture
            .supplyAsync(null) // TODO: () -> "USR-42"
            .thenApply(null)   // TODO: замена
            .thenApply(null)   // TODO: uppercase
            .thenAccept(null); // TODO: вывод

        pipeline.join();
        // Ожидаемый вывод: "3. USER#42"


        // ============================================
        // ЗАДАНИЕ 4: Параллельные запросы + thenCombine
        // ============================================
        // TODO: Симулируй параллельную загрузку:
        //   - fetchUser(id) — возвращает "Alice" через 200мс
        //   - fetchScore(id) — возвращает 95 через 300мс
        //   Объедини результаты: "Alice scored 95"
        //   Замерь время — должно быть ~300ms (не 500!)

        long start = System.currentTimeMillis();

        CompletableFuture<String> userFuture  = CompletableFuture.supplyAsync(null); // TODO
        CompletableFuture<Integer> scoreFuture = CompletableFuture.supplyAsync(null); // TODO

        String combined = userFuture
            .thenCombine(scoreFuture, null) // TODO: объедини
            .join();

        long elapsed = System.currentTimeMillis() - start;
        System.out.println("4. " + combined + " (in " + elapsed + "ms)");


        // ============================================
        // ЗАДАНИЕ 5: Обработка ошибок
        // ============================================
        // TODO: Создай CompletableFuture, которая:
        //   - 50% бросает RuntimeException("Network error")
        //   - 50% возвращает "data"
        // Используй exceptionally чтобы вернуть "fallback" при ошибке.
        // Выведи результат 5 раз — должны быть и "data" и "fallback"

        for (int i = 0; i < 5; i++) {
            String result = CompletableFuture
                .supplyAsync(null)  // TODO: случайная ошибка или результат
                .exceptionally(null) // TODO: вернуть "fallback"
                .join();
            System.out.println("5." + i + " " + result);
        }


        // ============================================
        // ЗАДАНИЕ 6: allOf — ждём всех
        // ============================================
        // TODO: Создай 3 задачи с разными задержками (100, 200, 300 мс).
        //       Дождись всех через allOf.
        //       После — собери их результаты в список.
        //       Общее время должно быть ~300ms.

        long start2 = System.currentTimeMillis();

        CompletableFuture<String> t1 = CompletableFuture.supplyAsync(null); // 100ms "task1"
        CompletableFuture<String> t2 = CompletableFuture.supplyAsync(null); // 200ms "task2"
        CompletableFuture<String> t3 = CompletableFuture.supplyAsync(null); // 300ms "task3"

        CompletableFuture.allOf(t1, t2, t3).join();

        List<String> allResults = List.of(t1.join(), t2.join(), t3.join());
        long elapsed2 = System.currentTimeMillis() - start2;
        System.out.println("6. " + allResults + " in " + elapsed2 + "ms");
    }

    // Вспомогательные методы — используй в заданиях
    static String fetchUser(String id) {
        sleep(200);
        return "Alice";
    }

    static int fetchScore(String id) {
        sleep(300);
        return 95;
    }

    static void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}

