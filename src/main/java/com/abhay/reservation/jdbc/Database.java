package com.abhay.reservation.jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * H2 embedded database manager. Creates the schema on first use and seeds the
 * fixed inventory (P1 Projector=2, T1 Tripod=3, M1 Microphone=1).
 *
 * <p>The database is file-based so reservations survive a service restart
 * (requirement R-13). A single process opens the file; distributed locking is
 * out of scope and documented in architecture-decisions.md (ADR-006).
 */
public class Database {

    private final String url;

    public Database(String url) {
        this.url = url;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url);
    }

    /**
     * Creates tables if missing and seeds the inventory when empty.
     */
    public void initialize() throws SQLException {
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS equipment_items (
                        id            VARCHAR PRIMARY KEY,
                        name          VARCHAR NOT NULL,
                        stock_quantity INTEGER NOT NULL
                    )
                    """);
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS reservations (
                        id          VARCHAR PRIMARY KEY,
                        item_id     VARCHAR NOT NULL REFERENCES equipment_items(id),
                        quantity    INTEGER NOT NULL,
                        start_day   INTEGER NOT NULL,
                        end_day     INTEGER NOT NULL,
                        status      VARCHAR NOT NULL
                    )
                    """);
        }
        seedInventoryIfEmpty();
    }

    /**
     * Idempotent reset used by the CLI: removes all reservations and re-seeds
     * the fixed inventory, so a demo can be reproduced from a clean state.
     */
    public void reset() throws SQLException {
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("DELETE FROM reservations");
        }
        seedInventoryIfEmpty();
    }

    public void shutdown() throws SQLException {
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("SHUTDOWN");
        }
    }

    private void seedInventoryIfEmpty() throws SQLException {
        try (Connection connection = getConnection();
             PreparedStatement count = connection.prepareStatement("SELECT COUNT(*) FROM equipment_items")) {
            try (var rs = count.executeQuery()) {
                if (rs.next() && rs.getInt(1) == 0) {
                    try (PreparedStatement insert = connection.prepareStatement(
                            "INSERT INTO equipment_items (id, name, stock_quantity) VALUES (?, ?, ?)")) {
                        insertItem(insert, "P1", "Projector", 2);
                        insertItem(insert, "T1", "Tripod", 3);
                        insertItem(insert, "M1", "Microphone", 1);
                        insert.executeBatch();
                    }
                }
            }
        }
    }

    private static void insertItem(PreparedStatement insert, String id, String name, int stock)
            throws SQLException {
        insert.setString(1, id);
        insert.setString(2, name);
        insert.setInt(3, stock);
        insert.addBatch();
    }
}
