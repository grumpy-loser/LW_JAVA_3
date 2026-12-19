package com.restaurant.workers;

import com.restaurant.concurrency.EquipmentPool;
import com.restaurant.concurrency.OrderQueue;
import com.restaurant.model.Order;
import com.restaurant.simulation.StatsCollector;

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
                // poll with timeout: allows the cook to periodically check
                // the shutdown condition instead of waiting forever in take()
                order = queue.poll(pollTimeoutMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt(); // restore interrupt status
                if (queue.isClosed() && queue.isEmpty()) break;
                continue;
            }

            // no order within the timeout: check if it's time to shut down
            if (order == null) {
                if (queue.isClosed() && queue.isEmpty()) break;
                continue;
            }

            // waiting time = from order creation to the moment cooking starts
            long waitMs = System.currentTimeMillis() - order.getCreatedAtMs();

            try {
                // blocks until all required equipment units are available
                equipmentPool.acquireAll(order.getRequiredEquipment());
                try {
                    Thread.sleep(order.getTotalCookTimeMs());
                } finally {
                    // always release equipment, even if the thread was interrupted
                    equipmentPool.releaseAll(order.getRequiredEquipment());
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                // the order is considered aborted
            }

            order.setCookedBy(id);
            stats.recordOrderCompleted(order, id, waitMs, order.getTotalCookTimeMs());
        }
    }

    public int getId() { return id; }
}