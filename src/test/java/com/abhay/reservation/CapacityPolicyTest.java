package com.abhay.reservation;

import com.abhay.reservation.domain.EquipmentItem;
import com.abhay.reservation.domain.Reservation;
import com.abhay.reservation.domain.ReservationStatus;
import com.abhay.reservation.service.CapacityPolicy;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for CapacityPolicy: the single location that holds the overlap
 * predicate and per-day capacity invariant. The CLI and repository must never
 * duplicate these rules.
 */
class CapacityPolicyTest {

    @Test
    void overlappingRangesAreDetected() {
        assertTrue(CapacityPolicy.overlaps(3, 5, 5, 7));   // touch on day 5
        assertTrue(CapacityPolicy.overlaps(2, 6, 6, 9));   // required scenario touch on day 6
        assertTrue(CapacityPolicy.overlaps(3, 5, 4, 6));   // partial overlap
        assertTrue(CapacityPolicy.overlaps(3, 5, 3, 5));   // identical range
        assertTrue(CapacityPolicy.overlaps(3, 5, 2, 7));   // existing contains new
        assertTrue(CapacityPolicy.overlaps(2, 7, 3, 5));   // new contains existing
    }

    @Test
    void nonOverlappingRangesAreNotDetected() {
        assertFalse(CapacityPolicy.overlaps(3, 5, 6, 7));  // day 5 end, day 6 start: no touch
        assertFalse(CapacityPolicy.overlaps(6, 7, 3, 5));
        assertFalse(CapacityPolicy.overlaps(3, 5, 1, 2));
    }

    @Test
    void capacityCheckReportsFirstConflictDay() {
        EquipmentItem item = new EquipmentItem("M1", "Microphone", 1);
        Reservation existing = new Reservation("R1", "M1", 1, 2, 6, ReservationStatus.ACTIVE);

        CapacityPolicy.CapacityCheck check = CapacityPolicy.checkCapacity(
                item, List.of(existing), 1, 6, 9);

        assertFalse(check.feasible());
        assertEquals(6, check.firstConflictDay());
        assertEquals(1, check.existingDemand());
        assertEquals(1, check.requestedQuantity());
        assertEquals(1, check.stockQuantity());

        CapacityPolicy.CapacityCheck ok = CapacityPolicy.checkCapacity(
                item, List.of(existing), 1, 7, 9);
        assertTrue(ok.feasible());
    }
}
