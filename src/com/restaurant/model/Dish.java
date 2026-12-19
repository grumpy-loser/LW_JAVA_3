package com.restaurant.model;

/**
 * Represents a {@link Dish} object.
 * <p>
 * A template description for a single dish from the {@link Menu}.
 * <p>
 * Initialized by string {@code name}, {@link EquipmentType} {@code equipment},
 * int {@code cookTimeMs}.
 * <p>
 * {@link Dish} supports constructor, getters for all three fields and
 * an Override method {@link #toString()}.
 *
 */
public final class Dish {

    /** Name of the dish.*/
    private final String name;
    /** Equipment required to cook this dish.*/
    private final EquipmentType equipment;
    /** Time required to cook this dish in milliseconds.*/
    private final int cookTimeMs;

    /** Constructs  {@link Dish} object.
     * @param name name of the dish
     * @param equipment required equipment
     * @param cookTimeMs required amount of time to cook
     * */
    public Dish(String name, EquipmentType equipment, int cookTimeMs) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name");
        if (equipment == null) throw new IllegalArgumentException("equipment");
        if (cookTimeMs <= 0) throw new IllegalArgumentException("cookTimeMs");
        this.name = name;
        this.equipment = equipment;
        this.cookTimeMs = cookTimeMs;
    }

    /** Returns the name of the dish. */
    public String getName() { return name; }
    /** Returns required type of equipment. */
    public EquipmentType getEquipment() { return equipment; }
    /** Returns reuqired amount of time to cook. */
    public int getCookTimeMs() { return cookTimeMs; }

    /** Returns stringified representation of this {@link Dish} fields. */
    @Override
    public String toString() {
        return name + "(" + equipment + "," + cookTimeMs + "ms)";
    }
}