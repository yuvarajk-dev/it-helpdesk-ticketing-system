package com.yuvarajk.helpdesk.model;

/**
 * Represents the category of an IT helpdesk ticket.
 * Each category has a human-readable display name for the frontend.
 */
public enum Category {

    HARDWARE("Hardware"),
    SOFTWARE("Software"),
    NETWORK("Network"),
    PRINTER("Printer"),
    OPERATING_SYSTEM("Operating System"),
    EMAIL("Email"),
    SECURITY("Security"),
    OTHER("Other");

    private final String displayName;

    Category(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
