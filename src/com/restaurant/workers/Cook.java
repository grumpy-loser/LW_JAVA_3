package com.restaurant.workers;

import com.restaurant.concurrency.EquipmentPool;
import com.restaurant.concurrency.OrderQueue;
import com.restaurant.model.Order;
import com.restaurant.simulation.StatsCollector;

import com.restaurant.app.Main;

/**
 * A consumer thread in the Producer–Consumer pattern.
 * Takes orders from the shared {@link OrderQueue}, acquires required equipment from
 * {@link EquipmentPool}, simulates cooking, then releases equipment and records statistics.
 */
public class Cook implements Runnable {
    private final int id;
    private final OrderQueue queue;
    private final EquipmentPool equipmentPool;
    private final StatsCollector stats;
    private final long pollTimeoutMs;

    /**
     * Constructs a new {@code Cook}.
     *
     * @param id the unique identifier for this cook.
     * @param queue the shared {@link OrderQueue} to take orders from.
     * @param equipmentPool the {@link EquipmentPool} to acquire and release equipment.
     * @param stats the {@link StatsCollector} for recording completion metrics.
     * @param pollTimeoutMs the timeout for polling orders from the queue, in milliseconds.
     */
    public Cook(int id,
                OrderQueue queue,
                EquipmentPool equipmentPool,
                StatsCollector stats,
                long pollTimeoutMs) {
        this.id = id;
        this.queue = queue;
        this.equipmentPool = equipmentPool;
        this.stats = stats;
        this.pollTimeoutMs = pollTimeoutMs;
    }

    @Override
    public void run() {
        while (true) {
            Order order;
            try {
                order = queue.poll(pollTimeoutMs);
            } catch (InterruptedException e) {
                /** shutdown for Cook */
                break;
            }

            if (order == null) {
                if (queue.isClosed() && queue.isEmpty()) break;
                continue;
            }
            if (Main.DEBUG) System.out.println(Thread.currentThread().getName()
                    + " взял заказ #" + order.getId());

            try {
                equipmentPool.acquireAll(order.getRequiredEquipment());
                long waitMs = System.currentTimeMillis() - order.getCreatedAtMs();
                try {
                    Thread.sleep(order.getTotalCookTimeMs());
                } finally {
                    equipmentPool.releaseAll(order.getRequiredEquipment());
                }
                order.setCookedBy(id);
                stats.recordOrderCompleted(order, id, waitMs, order.getTotalCookTimeMs());
                if (Main.DEBUG) System.out.println(Thread.currentThread().getName()
                        + " завершил заказ #" + order.getId()
                        + " wait=" + waitMs + "ms");
            } catch (InterruptedException e) {
                /** Order was not finished and will not be written down, it's lost */
                if (Main.DEBUG) System.out.println(Thread.currentThread().getName()
                        + " прерван на заказе #" + order.getId());
                break;
            }
        }
        if (Main.DEBUG) System.out.println(Thread.currentThread().getName() + " завершился");
    }

    public int getId() { return id; }
}