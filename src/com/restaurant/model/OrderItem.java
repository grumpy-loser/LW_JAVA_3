package com.restaurant.model;

/** Represents a {@link OrderItem} object.
 * <p>
 * A template description for a single order item from the {@link Order}.
 * <p>
 * Initialized by {@link Dish} {@code dish}, and int {@code quantity}.
 * <p>
 * {@link OrderItem} supports constructor, getters for both fields and equipment,
 * a counter of cooking time and an Override method {@link #toString()}.
 * */
public final class OrderItem {

    /** Dish.*/
    private final Dish dish;
    /** Number of dishes.*/
    private final int quantity;

    /** Constructs  {@link OrderItem} object.
     * @param dish the dish
     * @param quantity required quantity
     * */
    public OrderItem(Dish dish, int quantity) {
        if (dish == null) throw new IllegalArgumentException("dish");
        if (quantity <= 0) throw new IllegalArgumentException("quantity");
        this.dish = dish;
        this.quantity = quantity;
    }

    /** Returns the dish to cook. */
    public Dish getDish() { return dish; }
    /** Returns quantity. */
    public int getQuantity() { return quantity; }
    /** Returns the required equipment to cook. */
    public EquipmentType getEquipment() {
        return dish.getEquipment();
    }

    /** Returns total count of time necessary to cook the position. */
    public int getTotalCookTimeMs() {
        return dish.getCookTimeMs() * quantity;
    }


    /** Returns stringified representation of this {@link OrderItem} fields. */
    @Override
    public String toString() {
        return dish.getName() + " x" + quantity;
    }
}