package com.restaurant.app;

import com.restaurant.model.EquipmentType;
import com.restaurant.simulation.Restaurant;
import com.restaurant.simulation.SimulationConfig;
import com.restaurant.simulation.StatsCollector;

import java.util.EnumMap;
import java.util.Map;

/**
 * Performance / stress test runner for the restaurant simulation.
 *
 * Each scenario runs in a separate daemon thread with a timeout, so a deadlock
 * in the shutdown sequence (Waiter.run / Cook.run / close()) cannot hang the
 * entire test run. If a scenario times out, it is reported and we move on.
 *
 * Metrics printed per scenario:
 *   - created / completed : order counts (must be equal)
 *   - throughput          : completed orders per second
 *   - avgWait / maxWait   : average and worst wait time in ms
 *   - utilization         : average cook utilization across all cooks, %
 */
public class PerformanceTest {

    public static void main(String[] args) {
        // name, waiters, cooks, queue, duration(ms), minInt, maxInt, maxItems,
        // oven, stove, grill, fryer
        Scenario[] scenarios = new Scenario[] {
                new Scenario("базовый случай",      2, 3, 10, 5000, 200, 1000, 5, 1, 2, 1, 1),
                new Scenario("много официанты",  5, 3, 10, 5000, 200, 1000, 5, 1, 2, 1, 1),
                new Scenario("много повара",    2, 6, 10, 5000, 200, 1000, 5, 1, 2, 1, 1),
                new Scenario("маленькая очередь",   3, 3,  2, 5000, 200, 1000, 5, 1, 2, 1, 1),
                new Scenario("оборудование",   2, 3, 10, 5000, 200, 1000, 5, 1, 1, 1, 1),
                new Scenario("большая загруженность",    4, 4, 20, 5000,  50,  200, 3, 1, 2, 1, 1),
        };

        System.out.printf("%-14s | %2s | %2s | %3s | %7s | %9s | %8s | %8s | %8s%n",
                "вариант", "W", "C", "Q", "создано", "завершено", "thr/s", "avgW ms", "util %");
        System.out.println("-".repeat(92));

        for (Scenario s : scenarios) {
            // Grace period: duration + 3s. If the scenario does not finish by then,
            // its close()/join() is most likely stuck -> report TIMEOUT and exit.
            runWithTimeout(s, s.durationMs + 3000);
        }
    }

    /**
     * Runs one scenario in a daemon thread and joins it with a timeout.
     * On timeout we report it and terminate the JVM: the worker threads created
     * by Restaurant are non-daemon, so simply "moving on" would leave them
     * running and the JVM would never exit.
     */
    private static void runWithTimeout(Scenario s, long timeoutMs) {
        Thread t = new Thread(() -> {
            try {
                runScenario(s);
            } catch (Throwable e) {
                System.out.printf("%-14s | ERROR: %s%n", s.name, e);
            }
        }, "perf-" + s.name);
        t.setDaemon(true);
        t.start();

        try {
            t.join(timeoutMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        if (t.isAlive()) {
            System.out.printf("%-14s | TIMEOUT после %d ms -> возможныйe deadlock%n",
                    s.name, timeoutMs);
            System.exit(2);   // force exit: worker threads are non-daemon
        }
    }

    private static void runScenario(Scenario s) throws InterruptedException {
        // Default-like equipment map, with per-scenario capacities.
        Map<EquipmentType, Integer> eq = new EnumMap<>(EquipmentType.class);
        eq.put(EquipmentType.OVEN,  s.oven);
        eq.put(EquipmentType.STOVE, s.stove);
        eq.put(EquipmentType.GRILL, s.grill);
        eq.put(EquipmentType.FRYER, s.fryer);

        SimulationConfig cfg = new SimulationConfig(
                s.waiterCount, s.cookCount, s.queueCapacity,
                eq, s.durationMs, s.minInterval, s.maxInterval,
                s.maxItems, 100L);

        Restaurant r = new Restaurant(cfg);

        // nanoTime is monotonic and accurate for interval measurement.
        long t0 = System.nanoTime();
        r.start();
        r.runFor(cfg.getSimulationDurationMs());
        double elapsedSec = (System.nanoTime() - t0) / 1_000_000_000.0;

        StatsCollector stats = r.getStats();
        int created = stats.getOrdersCreated();
        int completed = stats.getOrdersCompleted();
        long totalWait = stats.getTotalWaitMs();
        long maxWait = stats.getMaxWaitMs();
        long totalCook = stats.getTotalCookMs();

        double throughput = completed / elapsedSec;
        double avgWait = completed > 0 ? (double) totalWait / completed : 0.0;
        // Sum of all cook times / (simulation duration * cook count) = average utilization.
        double avgUtil = s.cookCount > 0 && cfg.getSimulationDurationMs() > 0
                ? totalCook * 100.0 / (cfg.getSimulationDurationMs() * s.cookCount)
                : 0.0;

        System.out.printf("%-14s | %2d | %2d | %3d | %7d | %9d | %8.2f | %8.1f | %7.1f%n",
                s.name, s.waiterCount, s.cookCount, s.queueCapacity,
                created, completed, throughput, avgWait, avgUtil);

        // Invariant check: every created order must be completed.
        if (created != completed) {
            System.out.println("    !!! created != completed - lost orders!");
        }
    }

    /** Simple value object for one test scenario. */
    private static final class Scenario {
        final String name;
        final int waiterCount, cookCount, queueCapacity;
        final long durationMs, minInterval, maxInterval;
        final int maxItems;
        final int oven, stove, grill, fryer;

        Scenario(String name,
                 int waiters, int cooks, int queue, long durationMs,
                 long minInterval, long maxInterval, int maxItems,
                 int oven, int stove, int grill, int fryer) {
            this.name = name;
            this.waiterCount = waiters;
            this.cookCount = cooks;
            this.queueCapacity = queue;
            this.durationMs = durationMs;
            this.minInterval = minInterval;
            this.maxInterval = maxInterval;
            this.maxItems = maxItems;
            this.oven = oven;
            this.stove = stove;
            this.grill = grill;
            this.fryer = fryer;
        }
    }
}