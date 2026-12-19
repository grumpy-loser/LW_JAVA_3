package com.restaurant.workers;

import com.restaurant.concurrency.OrderQueue;
import com.restaurant.model.Menu;
import com.restaurant.model.Order;
import com.restaurant.simulation.StatsCollector;

import java.util.Random;

import com.restaurant.app.Main;

/**
 * A producer thread in the Producer–Consumer pattern.
 * Generates orders at random intervals and places them into the shared {@link OrderQueue}.
 * Implements graceful shutdown via a volatile flag.
 */
public class Waiter implements Runnable {
    private final int id;
    private final OrderQueue queue;
    private final Menu menu;
    private final StatsCollector stats;
    private final long minIntervalMs;
    private final long maxIntervalMs;
    private final int maxItemsPerOrder;
    private final Random random = new Random();

    // volatile ensures the stop flag is visible to this thread's loop immediately
    private volatile boolean running = true;
    private int nextOrderSeq = 0;

    /**
     * Constructs a new {@code Waiter}.
     *
     * @param id the unique identifier for this waiter.
     * @param queue the shared {@link OrderQueue} to place orders.
     * @param menu the {@link Menu} used to generate orders.
     * @param stats the {@link StatsCollector} for recording metrics.
     * @param minIntervalMs the minimum pause between orders, in milliseconds.
     * @param maxIntervalMs the maximum pause between orders, in milliseconds (must be >= minIntervalMs).
     * @param maxItemsPerOrder the maximum number of items allowed in a single order.
     */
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
                // random pause between orders, uniformly distributed in [min, max]
                long pause = minIntervalMs
                        + random.nextLong(maxIntervalMs - minIntervalMs + 1);
                Thread.sleep(pause);

                if (!running) break;// re-check after sleep: stop() may have been called


                Order order = menu.generateOrder(makeOrderId(), maxItemsPerOrder);
                queue.put(order);                  // first accept into the queue, blocks if the queue is full
                stats.recordOrderCreated(order);   // then count
                if (Main.DEBUG) System.out.println(Thread.currentThread().getName()
                        + " создал заказ #" + order.getId());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt(); // restore the interrupt status and exit the loop gracefully
                break;
            } catch (IllegalStateException e) {
                // the queue is closed — no new orders are accepted
                break;
            }
        }
        if (Main.DEBUG) System.out.println(Thread.currentThread().getName() + " остановлен");
    }

    /**
     * Requests graceful shutdown of the waiter thread.
     * The loop will exit on the next iteration or immediately after a sleep.
     */
    public void stop() {
        this.running = false;
    }

    /**
     * Generates a unique order ID for this waiter.
     *
     * @return a unique ID calculated as {@code id * 100_000 + sequenceNumber}.
     */
    private int makeOrderId() {
        return id * 100_000 + (++nextOrderSeq);
    }

    public int getId() { return id; }
}