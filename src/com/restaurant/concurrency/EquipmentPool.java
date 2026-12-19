package com.restaurant.concurrency;

import com.restaurant.model.EquipmentType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Semaphore;

import com.restaurant.app.Main;
/**
 * Equipment pool for the Producer–Consumer pattern.
 * Manages access to kitchen equipment using {@link Semaphore} instances.
 * Each equipment type is backed by a semaphore with permits equal to the number of available units.
 */
public class EquipmentPool {
    private final Map<EquipmentType, Semaphore> semaphores;

    /**
     * Initializes the equipment pool with specified capacities per type.
     *
     * @param capacityPerType a map from {@link EquipmentType} to the number of units (permits).
     *                        If a type is missing, it defaults to 1 unit.
     * @throws IllegalArgumentException if any capacity is less than or equal to 0.
     */
    public EquipmentPool(Map<EquipmentType, Integer> capacityPerType) {
        this.semaphores = new EnumMap<>(EquipmentType.class);
        for (EquipmentType t : EquipmentType.values()) {
            int cap = capacityPerType.getOrDefault(t, 1);
            if (cap <= 0) throw new IllegalArgumentException("capacity for " + t + " must be > 0");
            semaphores.put(t, new Semaphore(cap, true)); // fair=true
        }
    }

    /**
     * Acquires all specified equipment types atomically.
     * Uses a sorted order to prevent deadlocks. Rolls back on interruption.
     *
     * @param types the set of {@link EquipmentType}s to acquire.
     * @throws InterruptedException if the thread is interrupted while waiting for permits.
     */
    public void acquireAll(Set<EquipmentType> types) throws InterruptedException {
        if (types == null || types.isEmpty()) return;

        EquipmentType[] sorted = types.toArray(new EquipmentType[0]);
        Arrays.sort(sorted); // consistent acquisition order prevents circular wait deadlock

        List<EquipmentType> acquired = new ArrayList<>(sorted.length);
        try {
            for (EquipmentType t : sorted) {
                if (Main.DEBUG) System.out.println(Thread.currentThread().getName() + " ждёт " + t);
                semaphores.get(t).acquire();
                acquired.add(t);
                if (Main.DEBUG) System.out.println(Thread.currentThread().getName() + " захватил " + t);
            }
        } catch (InterruptedException e) {
            // rollback: release permits acquired before the interruption
            for (EquipmentType t : acquired) {
                semaphores.get(t).release();
                if (Main.DEBUG) System.out.println(Thread.currentThread().getName()
                        + " освободил " + t + " (откат)");
            }
            throw e;
        }
    }

    /**
     * Releases all specified equipment types.
     *
     * @param types the set of {@link EquipmentType}s to release.
     */
    public void releaseAll(Set<EquipmentType> types) {
        if (types == null) return;
        for (EquipmentType t : types) {
            semaphores.get(t).release();
            if (Main.DEBUG) System.out.println(Thread.currentThread().getName()
                    + " освободил " + t);
        }
    }
}
