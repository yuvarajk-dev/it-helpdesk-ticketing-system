package com.yuvarajk.helpdesk.exception;

/**
 * Thrown when a requested ticket cannot be found in the database.
 */
public class TicketNotFoundException extends RuntimeException {

    public TicketNotFoundException(Long id) {
        super("Ticket not found with ID: " + id);
    }

    public TicketNotFoundException(String ticketNumber) {
        super("Ticket not found: " + ticketNumber);
    }
}
