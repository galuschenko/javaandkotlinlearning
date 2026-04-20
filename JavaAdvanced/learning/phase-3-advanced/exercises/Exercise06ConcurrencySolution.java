import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

/**
 * РЕШЕНИЕ: Упражнение 6 — Concurrency
 */
public class Exercise06ConcurrencySolution {

    public static void main(String[] args) throws Exception {

        // 1. ExecutorService + Future
        ExecutorService pool = Executors.newFixedThreadPool(3);
        List<Future<Integer>> futures = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            final int n = i;
            futures.add(pool.submit(() -> n * n));
        }
        List<Integer> results = new ArrayList<>();
        for (Future<Integer> f : futures) results.add(f.get());
        pool.shutdown();
        System.out.println("1. Squares: " + results); // [1, 4, 9, 16, 25]

        // 2. AtomicInteger
        AtomicInteger counter = new AtomicInteger(0);
        ExecutorService pool2 = Executors.newFixedThreadPool(10);
        CountDownLatch latch = new CountDownLatch(10);
        for (int i = 0; i < 10; i++) {
            pool2.submit(() -> {
                for (int j = 0; j < 1000; j++) counter.incrementAndGet();
                latch.countDown();
            });
        }
        latch.await();
        pool2.shutdown();
        System.out.println("2. Counter (should be 10000): " + counter.get());

        // 3. CompletableFuture — пайплайн
        CompletableFuture<Void> pipeline = CompletableFuture
            .supplyAsync(() -> "USR-42")
            .thenApply(id -> id.replace("USR-", "User#"))
            .thenApply(String::toUpperCase)
            .thenAccept(s -> System.out.println("3. " + s));
        pipeline.join();

        // 4. thenCombine — параллельно
        long start = System.currentTimeMillis();
        CompletableFuture<String> userFuture   = CompletableFuture.supplyAsync(() -> fetchUser("1"));
        CompletableFuture<Integer> scoreFuture = CompletableFuture.supplyAsync(() -> fetchScore("1"));
        String combined = userFuture
            .thenCombine(scoreFuture, (u, s) -> u + " scored " + s)
            .join();
        System.out.println("4. " + combined + " (in " + (System.currentTimeMillis() - start) + "ms)");

        // 5. Обработка ошибок
        Random random = new Random();
        for (int i = 0; i < 5; i++) {
            String result = CompletableFuture
                .supplyAsync(() -> {
                    if (random.nextBoolean()) throw new RuntimeException("Network error");
                    return "data";
                })
                .exceptionally(ex -> "fallback")
                .join();
            System.out.println("5." + i + " " + result);
        }

        // 6. allOf
        long start2 = System.currentTimeMillis();
        CompletableFuture<String> t1 = CompletableFuture.supplyAsync(() -> { sleep(100); return "task1"; });
        CompletableFuture<String> t2 = CompletableFuture.supplyAsync(() -> { sleep(200); return "task2"; });
        CompletableFuture<String> t3 = CompletableFuture.supplyAsync(() -> { sleep(300); return "task3"; });
        CompletableFuture.allOf(t1, t2, t3).join();
        List<String> allResults = List.of(t1.join(), t2.join(), t3.join());
        System.out.println("6. " + allResults + " in " + (System.currentTimeMillis() - start2) + "ms");
    }

    static String fetchUser(String id)  { sleep(200); return "Alice"; }
    static int    fetchScore(String id) { sleep(300); return 95; }
    static void   sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}

