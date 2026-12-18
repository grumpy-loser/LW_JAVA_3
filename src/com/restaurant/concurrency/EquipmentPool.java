package com.restaurant.concurrency;

import com.restaurant.model.EquipmentType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Semaphore;

public class EquipmentPool {
    private final Map<EquipmentType, Semaphore> semaphores;

    public EquipmentPool(Map<EquipmentType, Integer> capacityPerType) {
        this.semaphores = new EnumMap<>(EquipmentType.class);
        for (EquipmentType t : EquipmentType.values()) {
            int cap = capacityPerType.getOrDefault(t, 1);
            if (cap <= 0) throw new IllegalArgumentException("capacity for " + t + " must be > 0");
            semaphores.put(t, new Semaphore(cap, true)); // fair=true
        }
    }

    public void acquireAll(Set<EquipmentType> types) throws InterruptedException {
        if (types == null || types.isEmpty()) return;

        EquipmentType[] sorted = types.toArray(new EquipmentType[0]);
        Arrays.sort(sorted); // по ordinal()

        List<EquipmentType> acquired = new ArrayList<>(sorted.length);
        try {
            for (EquipmentType t : sorted) {
                semaphores.get(t).acquire();
                acquired.add(t);
            }
        } catch (InterruptedException e) {
            for (EquipmentType t : acquired) {
                semaphores.get(t).release();
            }
            throw e;
        }
    }

    public void releaseAll(Set<EquipmentType> types) {
        if (types == null) return;
        for (EquipmentType t : types) {
            semaphores.get(t).release();
        }
    }
}
