package com.restaurant.simulation;

import com.restaurant.concurrency.EquipmentPool;
import com.restaurant.concurrency.OrderQueue;
import com.restaurant.model.Menu;
import com.restaurant.workers.Cook;
import com.restaurant.workers.Waiter;

import java.util.ArrayList;
import java.util.List;

import com.restaurant.app.Main;
/**
 * Orchestrator: owns all shared resources and worker threads.
 * Lifecycle: new -> start() -> runFor(ms) -> (close() is called inside runFor).
 */

public class Restaurant {
    private final SimulationConfig config;
    private final OrderQueue queue;
    private final EquipmentPool equipmentPool;
    private final StatsCollector stats;
    private final Menu menu = new Menu();

    // Workers and their threads are kept separately:
    //   stop()/interrupt()/join() target the Thread;
    //   stop() targets the Runnable (Waiter).

    private final List<Waiter> waiters = new ArrayList<>();
    private final List<Cook>   cooks   = new ArrayList<>();
    private final List<Thread> waiterThreads = new ArrayList<>();
    private final List<Thread> cookThreads   = new ArrayList<>();

    public Restaurant(SimulationConfig config) {
        this.config = config;
        // Shared resources are created here, threads are NOT started yet.
        this.queue = new OrderQueue(config.getQueueCapacity());
        this.equipmentPool = new EquipmentPool(config.getEquipmentCapacity());
        this.stats = new StatsCollector();
        // Spawn Waiter objects and their Threads
        for (int i = 0; i < config.getWaiterCount(); i++) {
            Waiter w = new Waiter(i, queue, menu, stats,
                    config.getMinOrderIntervalMs(),
                    config.getMaxOrderIntervalMs(),
                    config.getMaxItemsPerOrder());
            waiters.add(w);
            waiterThreads.add(new Thread(w, "waiter-" + i));
        }
        // spawn Cook objects and their Threads
        for (int i = 0; i < config.getCookCount(); i++) {
            Cook c = new Cook(i, queue, equipmentPool, stats, config.getPollTimeoutMs());
            cooks.add(c);
            cookThreads.add(new Thread(c, "cook-" + i));
        }
    }
    /** Starts the simulation: records start time, then launches every thread. */
    public void start() {
        stats.markStart(); // before Thread.start() so timing starts with first worker
        if (Main.DEBUG) System.out.println("Симуляция запущена");
        waiterThreads.forEach(Thread::start);
        cookThreads.forEach(Thread::start);
    }
    /** Runs the simulation for the given duration, then shuts it down. */
    public void runFor(long durationMs) throws InterruptedException {
        Thread.sleep(durationMs);  // main sleeps while workers run in background
        close();
    }
    /**
     * Shutdown sequence. The order of steps below is critical:
     *   1. stop waiters (flag)           - they will exit their loop
     *   2. interrupt waiters             - unblock sleep()/put()
     *   3. join waiters                  - wait until they actually terminate
     *   4. close queue                   - signal cooks that no more orders will arrive
     *   5. join cooks (do NOT interrupt) - they must finish orders they already took
     *   6. mark end + print report
     */
    public void close() {
        if (Main.DEBUG) System.out.println("Закрытие ресторана...");
        //  Сначала просим официантов остановиться (флаг)
        waiters.forEach(Waiter::stop);

        //  Прерываем их потоки — они могут спать в Thread.sleep или висеть на queue.put()
        waiterThreads.forEach(Thread::interrupt);

        // Ждём, пока официанты реально завершатся
        waiterThreads.forEach(Restaurant::joinUnchecked);

        // закрываем очередь — повара увидят closed и empty и выйдут
        queue.close();

        //Поваров НЕ прерываем — они сами выйдут по poll() == null и closed
        cookThreads.forEach(Restaurant::joinUnchecked);

        // Фиксируем конец и печатаем отчёт
        stats.markEnd();
        stats.printReport();
    }

    // helper для C — в скелете достаточно заглушки
    private static void joinUnchecked(Thread t) {
        try { t.join(); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    public StatsCollector getStats() { return stats; }
    public SimulationConfig getConfig() { return config; }
}