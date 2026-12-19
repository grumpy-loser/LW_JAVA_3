package com.restaurant.model;

/** Lists types of equipment cooks can use.
 * */
public enum EquipmentType {
    /** The order original() is used in EquipmentPool to sort (protection from deadlock). */
    OVEN,
    STOVE,
    GRILL,
    FRYER
}