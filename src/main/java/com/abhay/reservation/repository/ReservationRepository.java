package com.abhay.reservation.repository;

import com.abhay.reservation.domain.Reservation;
import com.abhay.reservation.domain.ReservationStatus;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;

/**
 * Repository for reservations. All methods run on a caller-supplied connection
 * so the service can group validation and insertion in one transaction
 * (ADR-006). Cancelled rows are kept; status filtering happens in queries.
 */
public interface ReservationRepository {

    void save(Connection connection, Reservation reservation);

    Optional<Reservation> findById(Connection connection, String id);

    List<Reservation> findByItem(Connection connection, String itemId);

    List<Reservation> findActiveByItem(Connection connection, String itemId);

    List<Reservation> findAll(Connection connection);

    void updateStatus(Connection connection, String id, ReservationStatus status);

    String nextId(Connection connection);
}
