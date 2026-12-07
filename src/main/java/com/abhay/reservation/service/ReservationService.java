package com.abhay.reservation.service;

import com.abhay.reservation.domain.EquipmentItem;
import com.abhay.reservation.domain.Reservation;
import com.abhay.reservation.domain.ReservationRequest;
import com.abhay.reservation.domain.ReservationStatus;
import com.abhay.reservation.jdbc.Database;
import com.abhay.reservation.jdbc.JdbcEquipmentRepository;
import com.abhay.reservation.jdbc.JdbcReservationRepository;
import com.abhay.reservation.repository.EquipmentRepository;
import com.abhay.reservation.repository.ReservationRepository;
import com.abhay.reservation.service.exceptions.AlreadyCancelledException;
import com.abhay.reservation.service.exceptions.InsufficientStockException;
import com.abhay.reservation.service.exceptions.InvalidDateRangeException;
import com.abhay.reservation.service.exceptions.InvalidQuantityException;
import com.abhay.reservation.service.exceptions.ItemNotFoundException;
import com.abhay.reservation.service.exceptions.PersistenceException;
import com.abhay.reservation.service.exceptions.ReservationException;
import com.abhay.reservation.service.exceptions.ReservationNotFoundException;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Application service for the reservation workflow.
 *
 * <p>Dependency direction: CLI -> ReservationService -> CapacityPolicy/domain
 * rules -> repository interface -> JDBC/H2 adapter. Overlap and capacity
 * validation live only in {@link CapacityPolicy}; the CLI and repository never
 * implement a duplicate rule (ADR-004).
 *
 * <p>Validation happens before anything is persisted, and validation plus
 * insertion run in a single JDBC transaction. Persistence failures are reported
 * as failures, never as success (requirement R-14).
 */
public class ReservationService {

    private final Database database;
    private final EquipmentRepository equipmentRepository;
    private final ReservationRepository reservationRepository;
    private final CapacityPolicy capacityPolicy = new CapacityPolicy();

    public ReservationService(Database database) {
        this.database = Objects.requireNonNull(database, "database");
        this.equipmentRepository = new JdbcEquipmentRepository();
        this.reservationRepository = new JdbcReservationRepository();
    }

    /**
     * Reserves equipment according to UC-01.
     *
     * @return the persisted {@link Reservation} with status ACTIVE.
     * @throws ItemNotFoundException       when the item id is unknown.
     * @throws InvalidQuantityException    when quantity is not positive.
     * @throws InvalidDateRangeException   when endDay is before startDay.
     * @throws InsufficientStockException  when stock would be exceeded on any day
     *                                     of the inclusive range; the message names
     *                                     the first conflicting day.
     * @throws PersistenceException        when the reservation cannot be stored.
     */
    public Reservation reserve(ReservationRequest request) throws ReservationException {
        Objects.requireNonNull(request, "request");

        try (Connection connection = database.getConnection()) {
            connection.setAutoCommit(false);
            try {
                EquipmentItem item = equipmentRepository.findById(connection, request.itemId())
                        .orElseThrow(() -> new ItemNotFoundException(
                                "Unknown item: " + request.itemId()));

                if (request.quantity() <= 0) {
                    throw new InvalidQuantityException(
                            "Quantity must be a positive integer, was " + request.quantity());
                }
                if (request.startDay() > request.endDay()) {
                    throw new InvalidDateRangeException(
                            "Invalid date range: endDay " + request.endDay()
                            + " is before startDay " + request.startDay());
                }

                List<Reservation> active =
                        reservationRepository.findActiveByItem(connection, item.id());

                CapacityPolicy.CapacityCheck check = capacityPolicy.checkCapacity(
                        item, active, request.quantity(), request.startDay(), request.endDay());

                if (!check.feasible()) {
                    throw new InsufficientStockException(
                            "Insufficient stock for item " + item.id() + " (" + item.name()
                            + ", stock " + check.stockQuantity() + ") on day "
                            + check.firstConflictDay() + ": active demand "
                            + check.existingDemand() + " + requested "
                            + check.requestedQuantity() + " > stock");
                }

                String id = reservationRepository.nextId(connection);
                Reservation reservation = new Reservation(
                        id, request.itemId(), request.quantity(),
                        request.startDay(), request.endDay(), ReservationStatus.ACTIVE);
                reservationRepository.save(connection, reservation);

                connection.commit();
                return reservation;
            } catch (RuntimeException | SQLException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackFailure) {
                    e.addSuppressed(rollbackFailure);
                }
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenceException("Database connection failed", e);
        }
    }

    /**
     * Cancels a reservation according to UC-02.
     *
     * <p>Cancellation is idempotent: an already cancelled reservation returns
     * {@link CancelOutcome.Status#ALREADY_CANCELLED} without changing state or
     * releasing stock again.
     */
    public CancelOutcome cancel(String reservationId) throws ReservationException {
        Objects.requireNonNull(reservationId, "reservationId");

        try (Connection connection = database.getConnection()) {
            connection.setAutoCommit(false);
            try {
                Reservation reservation = reservationRepository.findById(connection, reservationId)
                        .orElseThrow(() -> new ReservationNotFoundException(
                                "Unknown reservation: " + reservationId));

                if (reservation.status() == ReservationStatus.CANCELLED) {
                    connection.commit();
                    return new CancelOutcome(reservationId, CancelOutcome.Status.ALREADY_CANCELLED);
                }

                reservationRepository.updateStatus(connection, reservationId, ReservationStatus.CANCELLED);
                connection.commit();
                return new CancelOutcome(reservationId, CancelOutcome.Status.CANCELLED);
            } catch (RuntimeException | SQLException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackFailure) {
                    e.addSuppressed(rollbackFailure);
                }
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenceException("Database connection failed", e);
        }
    }

    /**
     * Returns the available quantity per day for an item over an inclusive
     * range (UC-03). Cancelled reservations are ignored.
     */
    public List<DayAvailability> availability(String itemId, int startDay, int endDay)
            throws ReservationException {
        Objects.requireNonNull(itemId, "itemId");

        try (Connection connection = database.getConnection()) {
            EquipmentItem item = equipmentRepository.findById(connection, itemId)
                    .orElseThrow(() -> new ItemNotFoundException("Unknown item: " + itemId));

            if (startDay > endDay) {
                throw new InvalidDateRangeException(
                        "Invalid date range: endDay " + endDay + " is before startDay " + startDay);
            }

            List<Reservation> active = reservationRepository.findActiveByItem(connection, itemId);
            List<DayAvailability> result = new ArrayList<>();
            for (int day = startDay; day <= endDay; day++) {
                int currentDay = day;
                int used = active.stream()
                        .filter(reservation -> reservation.covers(currentDay))
                        .mapToInt(Reservation::quantity)
                        .sum();
                result.add(new DayAvailability(day, item.stockQuantity() - used));
            }
            return result;
        } catch (SQLException e) {
            throw new PersistenceException("Database connection failed", e);
        }
    }

    /** Fixed demo inventory: P1 Projector=2, T1 Tripod=3, M1 Microphone=1. */
    public List<EquipmentItem> inventory() throws ReservationException {
        try (Connection connection = database.getConnection()) {
            return equipmentRepository.findAll(connection);
        } catch (SQLException e) {
            throw new PersistenceException("Failed to load inventory", e);
        }
    }

    /** Resets the demo to a clean seeded state (removes all reservations). */
    public void reset() throws ReservationException {
        try {
            database.reset();
        } catch (SQLException e) {
            throw new PersistenceException("Reset failed", e);
        }
    }

    /** Shuts down the embedded database (mainly for tests). */
    public void shutdown() throws ReservationException {
        try {
            database.shutdown();
        } catch (SQLException e) {
            throw new PersistenceException("Shutdown failed", e);
        }
    }
}
