package com.restaurant.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class Menu {
    private final List<Dish> dishes;
    private final Random random = new Random();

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

    public List<Dish> getDishes() { return dishes; }

    /**
     * @param id       уникальный id заказа
     * @param maxItems максимальное число позиций (от 1 до maxItems)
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