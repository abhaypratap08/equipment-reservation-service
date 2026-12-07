package com.abhay.reservation.service;

import com.abhay.reservation.domain.EquipmentItem;
import com.abhay.reservation.domain.Reservation;

import java.util.List;

/**
 * Single authoritative location for the overlap rule and the per-day capacity
 * invariant. The CLI, the service and any future API adapter delegate to this
 * class; neither the CLI nor the repository implements a duplicate rule.
 *
 * <p>Overlap predicate (inclusive integer day ranges):
 * <pre>
 *     two ranges overlap  &lt;=&gt;  newStart &lt;= existingEnd && newEnd &gt;= existingStart
 * </pre>
 * Example: days 3-5 and days 5-7 overlap on day 5; days 3-5 and days 6-7 do not.
 *
 * <p>Capacity invariant (checked for every day in the requested range):
 * <pre>
 *     sum(active reservation quantities covering day d) + requestedQuantity &lt;= item.stockQuantity
 * </pre>
 * The first violating day is reported; checking only the first requested day is incorrect.
 */
public final class CapacityPolicy {

    /**
     * Returns true iff the two inclusive day ranges overlap.
     */
    public static boolean overlaps(int newStart, int newEnd, int existingStart, int existingEnd) {
        return newStart <= existingEnd && newEnd >= existingStart;
    }

    /**
     * Result of a capacity check.
     */
    public record CapacityCheck(boolean feasible,
                                int firstConflictDay,
                                int existingDemand,
                                int requestedQuantity,
                                int stockQuantity) {
    }

    /**
     * Checks whether {@code requestedQuantity} units of {@code item} can be
     * reserved for every day in {@code [startDay, endDay]} on top of the given
     * {@code activeReservations}.
     *
     * @return a {@link CapacityCheck}; if {@code feasible} is false,
     *         {@code firstConflictDay} is the first day the invariant breaks.
     */
    public static CapacityCheck checkCapacity(EquipmentItem item, List<Reservation> activeReservations,
                                       int requestedQuantity, int startDay, int endDay) {
        if (requestedQuantity <= 0) {
            throw new IllegalArgumentException("requestedQuantity must be positive");
        }
        if (startDay > endDay) {
            throw new IllegalArgumentException("startDay must be <= endDay");
        }

        for (int day = startDay; day <= endDay; day++) {
            int currentDay = day;
            int existingDemand = activeReservations.stream()
                    .filter(reservation -> reservation.itemId().equals(item.id()))
                    .filter(reservation -> reservation.covers(currentDay))
                    .mapToInt(Reservation::quantity)
                    .sum();
            if (existingDemand + requestedQuantity > item.stockQuantity()) {
                return new CapacityCheck(false, day, existingDemand, requestedQuantity, item.stockQuantity());
            }
        }
        return new CapacityCheck(true, -1, 0, requestedQuantity, item.stockQuantity());
    }
}
