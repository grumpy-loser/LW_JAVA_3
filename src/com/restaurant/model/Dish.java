package com.restaurant.model;

public final class Dish {
    private final String name;
    private final EquipmentType equipment;
    private final int cookTimeMs;

    public Dish(String name, EquipmentType equipment, int cookTimeMs) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name");
        if (equipment == null) throw new IllegalArgumentException("equipment");
        if (cookTimeMs <= 0) throw new IllegalArgumentException("cookTimeMs");
        this.name = name;
        this.equipment = equipment;
        this.cookTimeMs = cookTimeMs;
    }

    public String getName() { return name; }
    public EquipmentType getEquipment() { return equipment; }
    public int getCookTimeMs() { return cookTimeMs; }

    @Override
    public String toString() {
        return name + "(" + equipment + "," + cookTimeMs + "ms)";
    }
}