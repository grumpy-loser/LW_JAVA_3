package com.restaurant.simulation;

import com.restaurant.model.Order;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class StatsCollector {
    // Global counters (lock-free, updated by worker threads)
    private final AtomicInteger ordersCreated   = new AtomicInteger();
    private final AtomicInteger ordersCompleted = new AtomicInteger();
    private final AtomicLong    totalWaitMs     = new AtomicLong();
    private final AtomicLong    maxWaitMs       = new AtomicLong();
    private final AtomicLong    totalCookMs     = new AtomicLong();
    //Per-cook stats: cookId -> count / total cooking time
    private final ConcurrentHashMap<Integer, AtomicLong> ordersByCook   = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Integer, AtomicLong> cookTimeByCook = new ConcurrentHashMap<>();

    // Simulation window boundaries, visible across threads.
    private volatile long startMs;
    private volatile long endMs;

    public void markStart() {
        this.startMs = System.currentTimeMillis();
    }

    public void markEnd() {
        this.endMs = System.currentTimeMillis();
    }
    /** Called by a Waiter right after generating an order. */
    public void recordOrderCreated(Order order) {
        ordersCreated.incrementAndGet();
    }
    /** Called by a Cook after finishing an order. */
    public void recordOrderCompleted(Order order, int cookId, long waitMs, long cookMs) {
        ordersCompleted.incrementAndGet();
        totalWaitMs.addAndGet(waitMs);
        // Atomic "max": no synchronized needed even with multiple cooks.
        maxWaitMs.accumulateAndGet(waitMs, Math::max);
        totalCookMs.addAndGet(cookMs);
        // computeIfAbsent: create counter on first sight, then update atomically.
        ordersByCook.computeIfAbsent(cookId, k -> new AtomicLong()).incrementAndGet();
        cookTimeByCook.computeIfAbsent(cookId, k -> new AtomicLong()).addAndGet(cookMs);
    }
    /**
     * Prints the final report to stdout.
     * Called only after all worker threads have joined, so reading atomics is safe.
     */
    public void printReport() {
        // Snapshot atomics once so all report lines are mutually consistent.
        long durationMs = endMs - startMs;
        int created = ordersCreated.get();
        int completed = ordersCompleted.get();
        long totalWait = totalWaitMs.get();
        long maxWait = maxWaitMs.get();
        long totalCook = totalCookMs.get();

        System.out.println();
        System.out.printf("Создано заказов:             %d%n", created);
        // Invariant: every created order must eventually be completed.
        System.out.printf("Выполнено заказов:           %d%n", completed);
        if (created != completed) {
            System.out.println(" created != completed");
        }
        // Guard against division by zero when no orders were produced.
        if (completed > 0) {
            // (double) cast is required: long / int would truncate the fractional part.
            System.out.printf("Среднее время ожидания (мс): %.2f%n", (double) totalWait / completed);
        } else {
            System.out.println("Среднее время ожидания (мс): n/a (нет заказов)");
        }

        System.out.printf("Макс. время ожидания (мс):   %d%n", maxWait);
        System.out.printf("Суммарное время готовки (мс): %d%n", totalCook);
        System.out.printf("Длительность симуляции (мс): %d%n", durationMs);

        // Per-cook breakdown, sorted by cook id for stable output
        System.out.println("По поварам");
        List<Integer> cookIds = ordersByCook.keySet().stream().sorted().toList();
        for (Integer cookId : cookIds) {
            long orders = ordersByCook.get(cookId).get();
            long cookMs = cookTimeByCook.getOrDefault(cookId, new AtomicLong(0)).get();
            // Utilization: percentage of the simulation window spent cooking.
            // 100.0 keeps the division in double; ternary guards durationMs == 0.
            double utilization = durationMs > 0 ? (cookMs * 100.0 / durationMs) : 0.0;
            System.out.printf("Повар #%d: заказов=%d, время=%d мс, загрузка=%.1f%%%n",
                    cookId, orders, cookMs, utilization);
        }
    }

    public int getOrdersCreated()   { return ordersCreated.get(); }
    public int getOrdersCompleted() { return ordersCompleted.get(); }
    //for tests
    public long getTotalWaitMs() { return totalWaitMs.get(); }
    public long getMaxWaitMs()   { return maxWaitMs.get(); }
    public long getTotalCookMs() { return totalCookMs.get(); }
    public long getDurationMs()  { return endMs - startMs; }
}