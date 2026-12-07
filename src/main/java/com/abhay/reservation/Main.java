package com.abhay.reservation;

import com.abhay.reservation.cli.ReservationCli;
import com.abhay.reservation.jdbc.Database;

/**
 * Entry point for the Equipment Reservation Service.
 *
 * <p>Data directory: {@code ./data} relative to the working directory. The
 * embedded H2 database is file-based, so data survives restarts.
 */
public class Main {

    public static void main(String[] args) {
        Database database = new Database("jdbc:h2:file:./data/reservationdb;DB_CLOSE_DELAY=-1");
        try {
            database.initialize();
            int exitCode = new ReservationCli(database).run(args);
            System.exit(exitCode);
        } catch (Exception e) {
            System.err.println("ERROR: failed to start service: " + e.getMessage());
            System.exit(1);
        } finally {
            try {
                database.shutdown();
            } catch (Exception ignored) {
                // Best-effort shutdown during process exit.
            }
        }
    }
}
