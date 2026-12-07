package com.abhay.reservation.cli;

import com.abhay.reservation.domain.EquipmentItem;
import com.abhay.reservation.domain.Reservation;
import com.abhay.reservation.domain.ReservationRequest;
import com.abhay.reservation.jdbc.Database;
import com.abhay.reservation.service.CancelOutcome;
import com.abhay.reservation.service.DayAvailability;
import com.abhay.reservation.service.ReservationService;
import com.abhay.reservation.service.exceptions.ReservationException;

import java.util.List;

/**
 * Thin command-line adapter for the reservation service.
 *
 * <p>The CLI performs input/output only: parsing arguments, calling the
 * service, and printing readable results or errors. It contains no overlap or
 * capacity logic; all rules live in {@link com.abhay.reservation.service.CapacityPolicy}.
 *
 * <p>Usage:
 * <pre>
 *   ReservationCli reserve    <itemId> <quantity> <startDay> <endDay>
 *   ReservationCli cancel     <reservationId>
 *   ReservationCli availability <itemId> <startDay> <endDay>
 *   ReservationCli inventory
 *   ReservationCli reset
 * </pre>
 *
 * <p>User-facing failures print a single readable ERROR line and exit with a
 * non-zero code; no stack traces are leaked to the user (requirement R-14).
 */
public class ReservationCli {

    private final ReservationService service;

    public ReservationCli(Database database) {
        this.service = new ReservationService(database);
    }

    public int run(String[] args) {
        if (args.length == 0) {
            printUsage();
            return 2;
        }

        String command = args[0];
        try {
            return switch (command) {
                case "reserve" -> reserve(args);
                case "cancel" -> cancel(args);
                case "availability" -> availability(args);
                case "inventory" -> inventory();
                case "reset" -> reset();
                case "help", "--help", "-h" -> { printUsage(); yield 0; }
                default -> {
                    System.err.println("ERROR: unknown command '" + command + "'");
                    printUsage();
                    yield 2;
                }
            };
        } catch (ReservationException e) {
            System.err.println("ERROR: " + e.getMessage());
            return 1;
        } catch (IllegalArgumentException e) {
            System.err.println("ERROR: " + e.getMessage());
            return 1;
        } catch (Exception e) {
            System.err.println("ERROR: unexpected failure: " + e.getMessage());
            return 1;
        }
    }

    private int reserve(String[] args) throws ReservationException {
        if (args.length != 5) {
            System.err.println("ERROR: usage: reserve <itemId> <quantity> <startDay> <endDay>");
            return 2;
        }
        String itemId = args[1];
        int quantity = parseInt(args[2], "quantity");
        int startDay = parseInt(args[3], "startDay");
        int endDay = parseInt(args[4], "endDay");

        Reservation reservation = service.reserve(new ReservationRequest(itemId, quantity, startDay, endDay));
        System.out.println("RESERVED id=" + reservation.id()
                + " item=" + reservation.itemId()
                + " quantity=" + reservation.quantity()
                + " startDay=" + reservation.startDay()
                + " endDay=" + reservation.endDay()
                + " status=" + reservation.status());
        return 0;
    }

    private int cancel(String[] args) throws ReservationException {
        if (args.length != 2) {
            System.err.println("ERROR: usage: cancel <reservationId>");
            return 2;
        }
        CancelOutcome outcome = service.cancel(args[1]);
        switch (outcome.status()) {
            case CANCELLED ->
                    System.out.println("CANCELLED reservation " + outcome.reservationId() + " (stock released)");
            case ALREADY_CANCELLED ->
                    System.out.println("ALREADY_CANCELLED reservation " + outcome.reservationId()
                            + " (no state or inventory change)");
        }
        return 0;
    }

    private int availability(String[] args) throws ReservationException {
        if (args.length != 4) {
            System.err.println("ERROR: usage: availability <itemId> <startDay> <endDay>");
            return 2;
        }
        String itemId = args[1];
        int startDay = parseInt(args[2], "startDay");
        int endDay = parseInt(args[3], "endDay");

        List<DayAvailability> days = service.availability(itemId, startDay, endDay);
        System.out.println("AVAILABILITY item=" + itemId + " days " + startDay + "-" + endDay);
        for (DayAvailability day : days) {
            System.out.println("  day=" + day.day() + " available=" + day.availableQuantity());
        }
        return 0;
    }

    private int inventory() throws ReservationException {
        List<EquipmentItem> items = service.inventory();
        System.out.println("INVENTORY");
        for (EquipmentItem item : items) {
            System.out.println("  id=" + item.id() + " name=" + item.name()
                    + " stock=" + item.stockQuantity());
        }
        return 0;
    }

    private int reset() throws ReservationException {
        service.reset();
        System.out.println("RESET complete: inventory re-seeded, all reservations removed");
        return 0;
    }

    private static int parseInt(String value, String field) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid " + field + " (expected an integer): " + value);
        }
    }

    private static void printUsage() {
        System.out.println("Equipment Reservation Service");
        System.out.println("  Usage: ReservationCli <command> [args]");
        System.out.println("  Commands:");
        System.out.println("    reserve       <itemId> <quantity> <startDay> <endDay>");
        System.out.println("    cancel        <reservationId>");
        System.out.println("    availability  <itemId> <startDay> <endDay>");
        System.out.println("    inventory");
        System.out.println("    reset");
        System.out.println("  Items: P1 Projector=2, T1 Tripod=3, M1 Microphone=1 (inclusive day ranges)");
    }
}
