package com.restaurant.model;

public final class OrderItem {
    private final Dish dish;
    private final int quantity;

    public OrderItem(Dish dish, int quantity) {
        if (dish == null) throw new IllegalArgumentException("dish");
        if (quantity <= 0) throw new IllegalArgumentException("quantity");
        this.dish = dish;
        this.quantity = quantity;
    }

    public Dish getDish() { return dish; }
    public int getQuantity() { return quantity; }

    public EquipmentType getEquipment() {
        return dish.getEquipment();
    }

    public int getTotalCookTimeMs() {
        return dish.getCookTimeMs() * quantity;
    }

    @Override
    public String toString() {
        return dish.getName() + " x" + quantity;
    }
}