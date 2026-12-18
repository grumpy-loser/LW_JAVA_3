package com.restaurant.workers;

import com.restaurant.concurrency.OrderQueue;
import com.restaurant.model.Menu;
import com.restaurant.model.Order;
import com.restaurant.simulation.StatsCollector;

import java.util.Random;

public class Waiter implements Runnable {
    private final int id;
    private final OrderQueue queue;
    private final Menu menu;
    private final StatsCollector stats;
    private final long minIntervalMs;
    private final long maxIntervalMs;
    private final int maxItemsPerOrder;
    private final Random random = new Random();

    private volatile boolean running = true;
    private int nextOrderSeq = 0;

    public Waiter(int id,
                  OrderQueue queue,
                  Menu menu,
                  StatsCollector stats,
                  long minIntervalMs,
                  long maxIntervalMs,
                  int maxItemsPerOrder) {
        this.id = id;
        this.queue = queue;
        this.menu = menu;
        this.stats = stats;
        this.minIntervalMs = minIntervalMs;
        this.maxIntervalMs = maxIntervalMs;
        this.maxItemsPerOrder = maxItemsPerOrder;
    }

    @Override
    public void run() {
        while (running) {
            try {
                long pause = minIntervalMs
                        + random.nextLong(maxIntervalMs - minIntervalMs + 1);
                Thread.sleep(pause);

                if (!running) break;

                Order order = menu.generateOrder(makeOrderId(), maxItemsPerOrder);
                stats.recordOrderCreated(order);
                queue.put(order); // блокируем, если очередь полна
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break; // завершаем
            } catch (IllegalStateException e) {
                // очередь закрыта
                break;
            }
        }
    }

    public void stop() {
        this.running = false;
    }

    private int makeOrderId() {
        return id * 100_000 + (++nextOrderSeq);
    }

    public int getId() { return id; }
}