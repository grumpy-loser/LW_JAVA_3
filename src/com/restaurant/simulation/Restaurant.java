package com.restaurant.simulation;

import com.restaurant.concurrency.EquipmentPool;
import com.restaurant.concurrency.OrderQueue;
import com.restaurant.model.Menu;
import com.restaurant.workers.Cook;
import com.restaurant.workers.Waiter;

import java.util.ArrayList;
import java.util.List;

public class Restaurant {
    private final SimulationConfig config;
    private final OrderQueue queue;
    private final EquipmentPool equipmentPool;
    private final StatsCollector stats;
    private final Menu menu = new Menu();

    private final List<Waiter> waiters = new ArrayList<>();
    private final List<Cook>   cooks   = new ArrayList<>();
    private final List<Thread> waiterThreads = new ArrayList<>();
    private final List<Thread> cookThreads   = new ArrayList<>();

    public Restaurant(SimulationConfig config) {
        this.config = config;
        this.queue = new OrderQueue(config.getQueueCapacity());
        this.equipmentPool = new EquipmentPool(config.getEquipmentCapacity());
        this.stats = new StatsCollector();

        for (int i = 0; i < config.getWaiterCount(); i++) {
            Waiter w = new Waiter(i, queue, menu, stats,
                    config.getMinOrderIntervalMs(),
                    config.getMaxOrderIntervalMs(),
                    config.getMaxItemsPerOrder());
            waiters.add(w);
            waiterThreads.add(new Thread(w, "waiter-" + i));
        }
        for (int i = 0; i < config.getCookCount(); i++) {
            Cook c = new Cook(i, queue, equipmentPool, stats, config.getPollTimeoutMs());
            cooks.add(c);
            cookThreads.add(new Thread(c, "cook-" + i));
        }
    }

    public void start() {
        stats.markStart();
        waiterThreads.forEach(Thread::start);
        cookThreads.forEach(Thread::start);
    }

    public void runFor(long durationMs) throws InterruptedException {
        Thread.sleep(durationMs);
        close();
    }

    public void close() {
        // 1. Сначала просим официантов остановиться (флаг)
        waiters.forEach(Waiter::stop);

        // 2. Прерываем их потоки — они могут спать в Thread.sleep или висеть на queue.put()
        waiterThreads.forEach(Thread::interrupt);

        // 3. Ждём, пока официанты реально завершатся
        waiterThreads.forEach(Restaurant::joinUnchecked);

        // 4. Теперь закрываем очередь — повара увидят closed && empty и выйдут
        queue.close();

        // 5. Поваров НЕ прерываем — они сами выйдут по poll() == null и closed
        cookThreads.forEach(Restaurant::joinUnchecked);

        // 6. Фиксируем конец и печатаем отчёт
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