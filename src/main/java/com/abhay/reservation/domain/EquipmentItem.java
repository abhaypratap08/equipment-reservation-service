package com.abhay.reservation.domain;

import java.util.Objects;

/**
 * A piece of equipment with finite stock.
 *
 * <p>Invariants: id and name are non-blank; stock quantity is positive.
 */
public record EquipmentItem(String id, String name, int stockQuantity) {

    public EquipmentItem {
        Objects.requireNonNull(id, "Item id must not be null");
        if (id.isBlank()) {
            throw new IllegalArgumentException("Item id must not be blank");
        }
        Objects.requireNonNull(name, "Item name must not be null");
        if (name.isBlank()) {
            throw new IllegalArgumentException("Item name must not be blank");
        }
        if (stockQuantity <= 0) {
            throw new IllegalArgumentException("Stock quantity must be positive, was " + stockQuantity);
        }
    }
}
