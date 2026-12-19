package com.restaurant.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Represents {@link Menu}.
 * <p>
 * A list of {@link Dish} objects the restaurant offers.
 * <p>
 *  Initialized by {@link List} {@code dishes}
 *  and {@link Random} {@code random}.
 *  <p>
 *  {@link Menu} supports constructor, getter of the list
 *  and generator of a random order.
 * */
public final class Menu {

    /** List of the dishes.*/
    private final List<Dish> dishes;
    /** Instance of class Random to generate random numbers.*/
    private final Random random = new Random();

    /** Default constructor.
     * <p>
     * Constructs {@link Menu} with a list of
     * hardcoded {@link Dish} dishes.*/
    public Menu() {
        this.dishes = List.of(
                new Dish("Суп",           EquipmentType.STOVE,  800),
                new Dish("Паста",         EquipmentType.STOVE, 1000),
                new Dish("Стейк",         EquipmentType.GRILL, 1500),
                new Dish("Шашлык",        EquipmentType.GRILL, 1200),
                new Dish("Пицца",         EquipmentType.OVEN,  1200),
                new Dish("Запеканка",     EquipmentType.OVEN,  1000),
                new Dish("Картофель фри", EquipmentType.FRYER,  600),
                new Dish("Крылья",        EquipmentType.FRYER,  700)
        );
    }

    /** Returns the list of dishes. */
    public List<Dish> getDishes() { return dishes; }

    /** Generates a random order.
     * <p>
     * Checks if maxItems is valid, then creates an {@link Order}
     * list of random length (from 1 to maxItems). Then for each
     * position picks a random dish from the Menu.
     * @param id       unique id for the order.
     * @param maxItems max number of positions (from 1 to maxItems)
     * @return {@link Order}
     */
    public Order generateOrder(int id, int maxItems) {
        if (maxItems <= 0) {
            throw new IllegalArgumentException("maxItems must be > 0");
        }
        int n = 1 + random.nextInt(maxItems);
        List<OrderItem> items = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            Dish dish = dishes.get(random.nextInt(dishes.size()));
            int quantity = 1 + random.nextInt(3); // 1..3
            items.add(new OrderItem(dish, quantity));
        }
        return new Order(id, items);
    }
}