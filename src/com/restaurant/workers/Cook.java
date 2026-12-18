package com.restaurant.workers;

import com.restaurant.concurrency.EquipmentPool;
import com.restaurant.concurrency.OrderQueue;
import com.restaurant.model.Order;
import com.restaurant.simulation.StatsCollector;

public class Cook implements Runnable {
    private final int id;
    private final OrderQueue queue;
    private final EquipmentPool equipmentPool;
    private final StatsCollector stats;
    private final long pollTimeoutMs;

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
                Thread.currentThread().interrupt();
                if (queue.isClosed() && queue.isEmpty()) break;
                continue;
            }

            if (order == null) {
                if (queue.isClosed() && queue.isEmpty()) break;
                continue;
            }

            long waitMs = System.currentTimeMillis() - order.getCreatedAtMs();

            try {
                equipmentPool.acquireAll(order.getRequiredEquipment());
                try {
                    Thread.sleep(order.getTotalCookTimeMs());
                } finally {
                    equipmentPool.releaseAll(order.getRequiredEquipment());
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                // заказ считается прерванным
            }

            order.setCookedBy(id);
            stats.recordOrderCompleted(order, id, waitMs, order.getTotalCookTimeMs());
        }
    }

    public int getId() { return id; }
}