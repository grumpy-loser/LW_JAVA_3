package com.restaurant.simulation;

import com.restaurant.model.EquipmentType;

import java.util.Map;

public final class SimulationConfig {
    private final int waiterCount;
    private final int cookCount;
    private final int queueCapacity;
    private final Map<EquipmentType, Integer> equipmentCapacity;
    private final long simulationDurationMs;
    private final long minOrderIntervalMs;
    private final long maxOrderIntervalMs;
    private final int maxItemsPerOrder;
    private final long pollTimeoutMs;

    public SimulationConfig(int waiterCount,
                            int cookCount,
                            int queueCapacity,
                            Map<EquipmentType, Integer> equipmentCapacity,
                            long simulationDurationMs,
                            long minOrderIntervalMs,
                            long maxOrderIntervalMs,
                            int maxItemsPerOrder,
                            long pollTimeoutMs) {
        // Validation fail fast on any bad argument
        if (waiterCount <= 0) throw new IllegalArgumentException("waiterCount must be > 0");
        if (cookCount <= 0) throw new IllegalArgumentException("cookCount must be > 0");
        if (queueCapacity <= 0) throw new IllegalArgumentException("queueCapacity must be > 0");
        if (equipmentCapacity == null || equipmentCapacity.isEmpty())
            // Equipment map non-null, non-empty, every capacity must be positive.
            // Also guards Map.copyOf below against null keys/values
            throw new IllegalArgumentException("equipmentCapacity must not be null/empty");
        for (Map.Entry<EquipmentType, Integer> e : equipmentCapacity.entrySet()) {
            if (e.getKey() == null || e.getValue() == null || e.getValue() <= 0)
                throw new IllegalArgumentException("equipment capacity must be > 0 for " + e.getKey());
        }
        if (simulationDurationMs <= 0) throw new IllegalArgumentException("simulationDurationMs must be > 0");
        if (minOrderIntervalMs < 0) throw new IllegalArgumentException("minOrderIntervalMs must be >= 0");
        // max < min would break random.nextLong(max - min + 1) in Waiter
        if (maxOrderIntervalMs < minOrderIntervalMs)
            throw new IllegalArgumentException("maxOrderIntervalMs < minOrderIntervalMs");
        if (maxItemsPerOrder <= 0) throw new IllegalArgumentException("maxItemsPerOrder must be > 0");
        if (pollTimeoutMs <= 0) throw new IllegalArgumentException("pollTimeoutMs must be > 0");
        //Assign final fields (required exactly once in the constructor)
        this.waiterCount = waiterCount;
        this.cookCount = cookCount;
        this.queueCapacity = queueCapacity;
        // Defensive immutable copy: external mutation is impossible after construction.
        this.equipmentCapacity = Map.copyOf(equipmentCapacity);
        this.simulationDurationMs = simulationDurationMs;
        this.minOrderIntervalMs = minOrderIntervalMs;
        this.maxOrderIntervalMs = maxOrderIntervalMs;
        this.maxItemsPerOrder = maxItemsPerOrder;
        this.pollTimeoutMs = pollTimeoutMs;
    }

    public int getWaiterCount() { return waiterCount; }
    public int getCookCount() { return cookCount; }
    public int getQueueCapacity() { return queueCapacity; }
    public Map<EquipmentType, Integer> getEquipmentCapacity() { return equipmentCapacity; }
    public long getSimulationDurationMs() { return simulationDurationMs; }
    public long getMinOrderIntervalMs() { return minOrderIntervalMs; }
    public long getMaxOrderIntervalMs() { return maxOrderIntervalMs; }
    public int getMaxItemsPerOrder() { return maxItemsPerOrder; }
    public long getPollTimeoutMs() { return pollTimeoutMs; }
}