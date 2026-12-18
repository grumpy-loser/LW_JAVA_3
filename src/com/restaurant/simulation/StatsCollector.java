package com.restaurant.simulation;

import com.restaurant.model.Order;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class StatsCollector {
    private final AtomicInteger ordersCreated   = new AtomicInteger();
    private final AtomicInteger ordersCompleted = new AtomicInteger();
    private final AtomicLong    totalWaitMs     = new AtomicLong();
    private final AtomicLong    maxWaitMs       = new AtomicLong();
    private final AtomicLong    totalCookMs     = new AtomicLong();
    private final ConcurrentHashMap<Integer, AtomicLong> ordersByCook   = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Integer, AtomicLong> cookTimeByCook = new ConcurrentHashMap<>();

    private volatile long startMs;
    private volatile long endMs;

    public void markStart() {
        this.startMs = System.currentTimeMillis();
    }

    public void markEnd() {
        this.endMs = System.currentTimeMillis();
    }

    public void recordOrderCreated(Order order) {
        ordersCreated.incrementAndGet();
    }

    public void recordOrderCompleted(Order order, int cookId, long waitMs, long cookMs) {
        ordersCompleted.incrementAndGet();
        totalWaitMs.addAndGet(waitMs);
        maxWaitMs.accumulateAndGet(waitMs, Math::max);
        totalCookMs.addAndGet(cookMs);
        ordersByCook.computeIfAbsent(cookId, k -> new AtomicLong()).incrementAndGet();
        cookTimeByCook.computeIfAbsent(cookId, k -> new AtomicLong()).addAndGet(cookMs);
    }

    public void printReport() {
        long durationMs = endMs - startMs;
        int created = ordersCreated.get();
        int completed = ordersCompleted.get();
        long totalWait = totalWaitMs.get();
        long maxWait = maxWaitMs.get();
        long totalCook = totalCookMs.get();

        System.out.println();
        System.out.printf("Создано заказов:             %d%n", created);
        System.out.printf("Выполнено заказов:           %d%n", completed);
        if (created != completed) {
            System.out.println(" created != completed");
        }

        if (completed > 0) {
            System.out.printf("Среднее время ожидания (мс): %.2f%n", (double) totalWait / completed);
        } else {
            System.out.println("Среднее время ожидания (мс): n/a (нет заказов)");
        }

        System.out.printf("Макс. время ожидания (мс):   %d%n", maxWait);
        System.out.printf("Суммарное время готовки (мс): %d%n", totalCook);
        System.out.printf("Длительность симуляции (мс): %d%n", durationMs);

        System.out.println("--- По поварам ---");
        List<Integer> cookIds = ordersByCook.keySet().stream().sorted().toList();
        for (Integer cookId : cookIds) {
            long orders = ordersByCook.get(cookId).get();
            long cookMs = cookTimeByCook.getOrDefault(cookId, new AtomicLong(0)).get();
            double utilization = durationMs > 0 ? (cookMs * 100.0 / durationMs) : 0.0;
            System.out.printf("Повар #%d: заказов=%d, время=%d мс, загрузка=%.1f%%%n",
                    cookId, orders, cookMs, utilization);
        }
    }

    public int getOrdersCreated()   { return ordersCreated.get(); }
    public int getOrdersCompleted() { return ordersCompleted.get(); }
}