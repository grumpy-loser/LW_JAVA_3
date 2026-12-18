package com.restaurant.model;

import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public final class Order {
    private final int id;
    private final List<OrderItem> items;
    private final long createdAtMs;
    private final int totalCookTimeMs;
    private final Set<EquipmentType> requiredEquipment;

    private volatile Integer cookedBy;

    public Order(int id, List<OrderItem> items) {
        if (items == null || items.isEmpty()) throw new IllegalArgumentException("items");
        this.id = id;
        this.items = List.copyOf(items);
        this.createdAtMs = System.currentTimeMillis();

        int total = 0;
        EnumSet<EquipmentType> equipment = EnumSet.noneOf(EquipmentType.class);
        for (OrderItem item : this.items) {
            total += item.getTotalCookTimeMs();
            equipment.add(item.getEquipment());
        }

        this.totalCookTimeMs = total;
        this.requiredEquipment = Collections.unmodifiableSet(equipment);
    }

    public int getId() { return id; }
    public List<OrderItem> getItems() { return items; }
    public long getCreatedAtMs() { return createdAtMs; }
    public int getTotalCookTimeMs() { return totalCookTimeMs; }
    public Set<EquipmentType> getRequiredEquipment() { return requiredEquipment; }
    public Integer getCookedBy() { return cookedBy; }
    public void setCookedBy(Integer cookId) { this.cookedBy = cookId; }

    @Override
    public String toString() {
        return "Order#" + id + items;
    }
}