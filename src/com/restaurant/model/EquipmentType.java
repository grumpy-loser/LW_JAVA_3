package com.restaurant.model;

public enum EquipmentType {
    /// ВАЖНО: порядок ordinal() используется в EquipmentPool
    ///для сортировки при захвате (защита от deadlock).
    OVEN,
    STOVE,
    GRILL,
    FRYER
}