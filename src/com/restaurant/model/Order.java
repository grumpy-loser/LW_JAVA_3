package com.restaurant.model;

import java.util.*;

/** Represents {@link Order}.
 * <p>
 * A list of {@link OrderItem} objects the order includes.
 * <p>
 *  Initialized by int {@code id}, {@code List} {@code items},
 *  long {@code createdAtMs}, int {@code totalCookTimeMs},
 *  {@link Set} {@code requiredEquipment} and Integer {@code cookedBy}.
 *  <p>
 *  {@link Order} supports constructor, getters for all fields,
 *  a setter for cook id and an Override method  {@link #toString()}.
 * */
public final class Order {

    /** id of the order.*/
    private final int id;
    /** List of the items.*/
    private final List<OrderItem> items;
    /** Time the order was created .*/
    private final long createdAtMs;
    /** Total time required to cook the order.*/
    private final int totalCookTimeMs;
    /** Set of required equipment type.*/
    private final Set<EquipmentType> requiredEquipment;

    /** id of the cook.*/
    private volatile Integer cookedBy;

    /** Constructs {@link Order}
     * with an id and list of items.
     * @param id id of the order
     * @param items {@link OrderItem} list of items
     * */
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

    /** Returns the id of order. */
    public int getId() { return id; }
    /** Returns the list of items. */
    public List<OrderItem> getItems() { return items; }
    /** Returns the time order was created at. */
    public long getCreatedAtMs() { return createdAtMs; }
    /** Returns total time required to cook. */
    public int getTotalCookTimeMs() { return totalCookTimeMs; }
    /** Returns required equipment types. */
    public Set<EquipmentType> getRequiredEquipment() { return requiredEquipment; }
    /** Returns the id of the cook. */
    public Integer getCookedBy() { return cookedBy; }
    /** Sets the id of the cook. */
    public void setCookedBy(Integer cookId) { this.cookedBy = cookId; }

    /** Returns stringified representation of this {@link Order} id and items fields. */
    @Override
    public String toString() {
        return "Order#" + id + items;
    }
}