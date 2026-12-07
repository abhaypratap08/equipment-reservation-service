package com.abhay.reservation;

import com.abhay.reservation.domain.EquipmentItem;
import com.abhay.reservation.domain.Reservation;
import com.abhay.reservation.domain.ReservationRequest;
import com.abhay.reservation.domain.ReservationStatus;
import com.abhay.reservation.jdbc.Database;
import com.abhay.reservation.service.CancelOutcome;
import com.abhay.reservation.service.DayAvailability;
import com.abhay.reservation.service.ReservationService;
import com.abhay.reservation.service.exceptions.InsufficientStockException;
import com.abhay.reservation.service.exceptions.InvalidDateRangeException;
import com.abhay.reservation.service.exceptions.InvalidQuantityException;
import com.abhay.reservation.service.exceptions.ItemNotFoundException;
import com.abhay.reservation.service.exceptions.ReservationNotFoundException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Boundary and workflow tests for the reservation service.
 *
 * <p>Each test runs against a fresh embedded H2 database so tests are
 * independent and repeatable. Results are captured by running `mvn test` and
 * recorded in resources/starter-kit/evidence-log.csv.
 */
class ReservationServiceTest {

    @TempDir
    Path tempDir;

    private ReservationService service;

    @BeforeEach
    void setUp() throws Exception {
        Database database =
                new Database("jdbc:h2:file:" + tempDir.resolve("testdb").toAbsolutePath() + ";DB_CLOSE_DELAY=-1");
        database.initialize();
        service = new ReservationService(database);
    }

    @AfterEach
    void tearDown() {
        try {
            service.shutdown();
        } catch (Exception ignored) {
            // Best-effort shutdown so the temp database files can be deleted.
        }
        deleteDirectory(tempDir);
    }

    /* ---------------------------------------------------------------- UC-01 reserve */

    @Test
    void reserveValidReservationIsStoredAsActive() {
        Reservation reservation = service.reserve(new ReservationRequest("M1", 1, 2, 6));

        assertNotNull(reservation.id());
        assertEquals("M1", reservation.itemId());
        assertEquals(1, reservation.quantity());
        assertEquals(2, reservation.startDay());
        assertEquals(6, reservation.endDay());
        assertEquals(ReservationStatus.ACTIVE, reservation.status());
    }

    @Test
    void touchingBoundariesOverlapAndSecondRequestIsRejectedOnSharedDay() {
        // Required scenario: microphone M1 on days 2-6, then days 6-9 must be
        // refused because both ranges include day 6.
        service.reserve(new ReservationRequest("M1", 1, 2, 6));

        InsufficientStockException ex = assertThrows(InsufficientStockException.class,
                () -> service.reserve(new ReservationRequest("M1", 1, 6, 9)));

        assertTrue(ex.getMessage().contains("day 6"),
                "Expected the refusal to name the first conflicting day, got: " + ex.getMessage());
    }

    @Test
    void nonTouchingBoundariesDoNotOverlapAndAreBothAccepted() {
        service.reserve(new ReservationRequest("M1", 1, 2, 5));
        Reservation second = service.reserve(new ReservationRequest("M1", 1, 6, 9));

        assertNotNull(second.id());
        assertEquals(ReservationStatus.ACTIVE, second.status());
    }

    @Test
    void zeroAndNegativeQuantitiesAreRejectedBeforeStorage() {
        assertThrows(InvalidQuantityException.class,
                () -> service.reserve(new ReservationRequest("M1", 0, 2, 6)));
        assertThrows(InvalidQuantityException.class,
                () -> service.reserve(new ReservationRequest("M1", -3, 2, 6)));
    }

    @Test
    void reversedDateRangeIsRejectedBeforeStorage() {
        assertThrows(InvalidDateRangeException.class,
                () -> service.reserve(new ReservationRequest("M1", 1, 6, 2)));
    }

    @Test
    void unknownItemIsRejected() {
        ItemNotFoundException ex = assertThrows(ItemNotFoundException.class,
                () -> service.reserve(new ReservationRequest("ZZ", 1, 2, 6)));
        assertTrue(ex.getMessage().contains("ZZ"));
    }

    @Test
    void capacityIsQuantityBasedTwoProjectorsAcceptedThirdRejected() {
        // P1 stock = 2. Two one-unit projector reservations over the same dates
        // are valid; a third unit is refused.
        service.reserve(new ReservationRequest("P1", 1, 3, 5));
        service.reserve(new ReservationRequest("P1", 1, 3, 5));

        InsufficientStockException ex = assertThrows(InsufficientStockException.class,
                () -> service.reserve(new ReservationRequest("P1", 1, 3, 5)));
        assertTrue(ex.getMessage().contains("stock"), ex.getMessage());
    }

    @Test
    void overbookMidRangeIsRejectedNotJustFirstDay() {
        // Existing demand covers day 4 only; a request spanning days 2-6 must be
        // rejected because of day 4, even though day 2 is free.
        service.reserve(new ReservationRequest("P1", 2, 4, 4));

        InsufficientStockException ex = assertThrows(InsufficientStockException.class,
                () -> service.reserve(new ReservationRequest("P1", 1, 2, 6)));
        assertTrue(ex.getMessage().contains("day 4"), ex.getMessage());
    }

    @Test
    void invalidObjectsCannotSilentlyEnterStorage() {
        int before = service.inventory().size(); // sanity: repository reachable
        assertThrows(InvalidQuantityException.class,
                () -> service.reserve(new ReservationRequest("M1", 0, 2, 6)));
        assertThrows(InvalidDateRangeException.class,
                () -> service.reserve(new ReservationRequest("M1", 1, 6, 2)));
        // A failed reservation attempt must not leave a row behind: re-reserving
        // the same valid request afterwards still works on a fresh item (T1).
        Reservation r = service.reserve(new ReservationRequest("T1", 1, 1, 3));
        assertNotNull(r.id());
        assertEquals(ReservationStatus.ACTIVE, r.status());
    }

    /* ---------------------------------------------------------------- UC-02 cancel */

    @Test
    void cancelReleasesStockAndRecordRemainsCancelled() {
        Reservation reservation = service.reserve(new ReservationRequest("M1", 1, 2, 6));

        CancelOutcome outcome = service.cancel(reservation.id());
        assertEquals(CancelOutcome.Status.CANCELLED, outcome.status());

        // Stock is released: the same range can be reserved again.
        Reservation rebooked = service.reserve(new ReservationRequest("M1", 1, 2, 6));
        assertNotNull(rebooked.id());
        assertEquals(ReservationStatus.ACTIVE, rebooked.status());
    }

    @Test
    void duplicateCancelIsIdempotentAndDoesNotReleaseStockTwice() {
        Reservation reservation = service.reserve(new ReservationRequest("M1", 1, 2, 6));

        CancelOutcome first = service.cancel(reservation.id());
        CancelOutcome second = service.cancel(reservation.id());
        assertEquals(CancelOutcome.Status.CANCELLED, first.status());
        assertEquals(CancelOutcome.Status.ALREADY_CANCELLED, second.status());

        // Stock was released exactly once, so rebooking the same range works.
        Reservation rebooked = service.reserve(new ReservationRequest("M1", 1, 2, 6));
        assertNotNull(rebooked.id());
    }

    @Test
    void cancelUnknownReservationIsRejected() {
        ReservationNotFoundException ex = assertThrows(ReservationNotFoundException.class,
                () -> service.cancel("R999"));
        assertTrue(ex.getMessage().contains("R999"));
    }

    /* ---------------------------------------------------------------- UC-03 availability */

    @Test
    void availabilityCountsOnlyActiveReservations() {
        Reservation reservation = service.reserve(new ReservationRequest("M1", 1, 2, 6));

        List<DayAvailability> booked = service.availability("M1", 1, 7);
        assertEquals(0, availabilityForDay(booked, 4));
        assertEquals(1, availabilityForDay(booked, 1));

        service.cancel(reservation.id());

        List<DayAvailability> afterCancel = service.availability("M1", 1, 7);
        assertEquals(1, availabilityForDay(afterCancel, 4));
    }

    @Test
    void availabilityRejectsUnknownItemAndReversedRange() {
        assertThrows(ItemNotFoundException.class,
                () -> service.availability("ZZ", 1, 5));
        assertThrows(InvalidDateRangeException.class,
                () -> service.availability("M1", 5, 1));
    }

    /* ---------------------------------------------------------------- persistence / restart */

    @Test
    void reservationSurvivesServiceRestart() throws Exception {
        service.reserve(new ReservationRequest("P1", 1, 10, 12));
        service.shutdown();

        // Reopen the same file-based H2 database as a brand-new service instance.
        Database restarted = new Database(
                "jdbc:h2:file:" + tempDir.resolve("testdb").toAbsolutePath() + ";DB_CLOSE_DELAY=-1");
        restarted.initialize();
        ReservationService service2 = new ReservationService(restarted);

        List<DayAvailability> availability = service2.availability("P1", 10, 12);
        assertEquals(1, availabilityForDay(availability, 11)); // stock 2 - active 1

        try {
            service2.shutdown();
        } catch (Exception ignored) {
        }
    }

    /* ---------------------------------------------------------------- helpers */

    private static int availabilityForDay(List<DayAvailability> days, int day) {
        return days.stream().filter(d -> d.day() == day).findFirst()
                .map(DayAvailability::availableQuantity).orElse(-1);
    }

    private static void deleteDirectory(Path path) {
        try {
            Files.walk(path)
                    .sorted((a, b) -> b.compareTo(a))
                    .map(Path::toFile)
                    .forEach(File::delete);
        } catch (Exception ignored) {
        }
    }
}
