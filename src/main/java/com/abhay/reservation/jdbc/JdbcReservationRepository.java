package com.abhay.reservation.jdbc;

import com.abhay.reservation.domain.Reservation;
import com.abhay.reservation.domain.ReservationStatus;
import com.abhay.reservation.repository.ReservationRepository;
import com.abhay.reservation.service.exceptions.PersistenceException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC adapter for reservations. All methods execute on the connection supplied
 * by the service, so validation and persistence share one transaction.
 * Cancelled rows are never deleted; they remain stored with status CANCELLED.
 */
public class JdbcReservationRepository implements ReservationRepository {

    private static final String INSERT =
            "INSERT INTO reservations (id, item_id, quantity, start_day, end_day, status) "
            + "VALUES (?, ?, ?, ?, ?, ?)";
    private static final String FIND_BY_ID =
            "SELECT id, item_id, quantity, start_day, end_day, status FROM reservations WHERE id = ?";
    private static final String FIND_BY_ITEM =
            "SELECT id, item_id, quantity, start_day, end_day, status FROM reservations WHERE item_id = ? ORDER BY start_day, id";
    private static final String FIND_ACTIVE_BY_ITEM =
            "SELECT id, item_id, quantity, start_day, end_day, status FROM reservations "
            + "WHERE item_id = ? AND status = 'ACTIVE' ORDER BY start_day, id";
    private static final String FIND_ALL =
            "SELECT id, item_id, quantity, start_day, end_day, status FROM reservations ORDER BY id";
    private static final String UPDATE_STATUS =
            "UPDATE reservations SET status = ? WHERE id = ?";
    private static final String NEXT_ID =
            "SELECT COALESCE(MAX(CAST(id AS INTEGER)), 0) + 1 FROM reservations";

    @Override
    public void save(Connection connection, Reservation reservation) {
        try (PreparedStatement ps = connection.prepareStatement(INSERT)) {
            ps.setString(1, reservation.id());
            ps.setString(2, reservation.itemId());
            ps.setInt(3, reservation.quantity());
            ps.setInt(4, reservation.startDay());
            ps.setInt(5, reservation.endDay());
            ps.setString(6, reservation.status().name());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenceException("Failed to save reservation " + reservation.id(), e);
        }
    }

    @Override
    public Optional<Reservation> findById(Connection connection, String id) {
        try (PreparedStatement ps = connection.prepareStatement(FIND_BY_ID)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(map(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenceException("Failed to load reservation " + id, e);
        }
    }

    @Override
    public List<Reservation> findByItem(Connection connection, String itemId) {
        return findByItem(connection, itemId, false);
    }

    @Override
    public List<Reservation> findActiveByItem(Connection connection, String itemId) {
        return findByItem(connection, itemId, true);
    }

    private List<Reservation> findByItem(Connection connection, String itemId, boolean activeOnly) {
        List<Reservation> reservations = new ArrayList<>();
        String sql = activeOnly ? FIND_ACTIVE_BY_ITEM : FIND_BY_ITEM;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, itemId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    reservations.add(map(rs));
                }
            }
            return reservations;
        } catch (SQLException e) {
            throw new PersistenceException("Failed to load reservations for item " + itemId, e);
        }
    }

    @Override
    public List<Reservation> findAll(Connection connection) {
        List<Reservation> reservations = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(FIND_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                reservations.add(map(rs));
            }
            return reservations;
        } catch (SQLException e) {
            throw new PersistenceException("Failed to load all reservations", e);
        }
    }

    @Override
    public void updateStatus(Connection connection, String id, ReservationStatus status) {
        try (PreparedStatement ps = connection.prepareStatement(UPDATE_STATUS)) {
            ps.setString(1, status.name());
            ps.setString(2, id);
            int updated = ps.executeUpdate();
            if (updated == 0) {
                throw new PersistenceException("No reservation found with id " + id);
            }
        } catch (PersistenceException e) {
            throw e;
        } catch (SQLException e) {
            throw new PersistenceException("Failed to update status of reservation " + id, e);
        }
    }

    @Override
    public String nextId(Connection connection) {
        try (PreparedStatement ps = connection.prepareStatement(NEXT_ID);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return String.valueOf(rs.getInt(1));
        } catch (SQLException e) {
            throw new PersistenceException("Failed to generate next reservation id", e);
        }
    }

    private static Reservation map(ResultSet rs) throws SQLException {
        return new Reservation(
                rs.getString("id"),
                rs.getString("item_id"),
                rs.getInt("quantity"),
                rs.getInt("start_day"),
                rs.getInt("end_day"),
                ReservationStatus.valueOf(rs.getString("status")));
    }
}
