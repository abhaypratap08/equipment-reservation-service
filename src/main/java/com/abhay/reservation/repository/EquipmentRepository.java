package com.abhay.reservation.repository;

import com.abhay.reservation.domain.EquipmentItem;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;

/**
 * Read-only repository for equipment items. The repository layer knows nothing
 * about overlap or capacity rules; those live in the domain service.
 */
public interface EquipmentRepository {

    Optional<EquipmentItem> findById(Connection connection, String id);

    List<EquipmentItem> findAll(Connection connection);
}
