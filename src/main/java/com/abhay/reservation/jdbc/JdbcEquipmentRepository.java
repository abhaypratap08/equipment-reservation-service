package com.abhay.reservation.jdbc;

import com.abhay.reservation.domain.EquipmentItem;
import com.abhay.reservation.repository.EquipmentRepository;
import com.abhay.reservation.service.exceptions.PersistenceException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC adapter for equipment items. Translates SQL failures into
 * {@code PersistenceException}; never returns raw SQL errors to the caller.
 */
public class JdbcEquipmentRepository implements EquipmentRepository {

    private static final String FIND_BY_ID =
            "SELECT id, name, stock_quantity FROM equipment_items WHERE id = ?";
    private static final String FIND_ALL =
            "SELECT id, name, stock_quantity FROM equipment_items ORDER BY id";

    @Override
    public Optional<EquipmentItem> findById(Connection connection, String id) {
        try (PreparedStatement ps = connection.prepareStatement(FIND_BY_ID)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new EquipmentItem(
                            rs.getString("id"),
                            rs.getString("name"),
                            rs.getInt("stock_quantity")));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenceException("Failed to load item " + id, e);
        }
    }

    @Override
    public List<EquipmentItem> findAll(Connection connection) {
        List<EquipmentItem> items = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(FIND_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                items.add(new EquipmentItem(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getInt("stock_quantity")));
            }
            return items;
        } catch (SQLException e) {
            throw new PersistenceException("Failed to load equipment items", e);
        }
    }
}
