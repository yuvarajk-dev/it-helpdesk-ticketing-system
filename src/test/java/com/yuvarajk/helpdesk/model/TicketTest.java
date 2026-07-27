package com.yuvarajk.helpdesk.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class TicketTest {

    @Test
    void defaultConstructorUsesExpectedEnumDefaults() {
        Ticket ticket = new Ticket();

        assertThat(ticket.getPriority()).isEqualTo(Priority.MEDIUM);
        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.OPEN);
        assertThat(ticket.getCategory()).isEqualTo(Category.OTHER);
    }

    @Test
    void onCreateInitializesTimestampsWhenMissing() {
        Ticket ticket = new Ticket();

        ticket.onCreate();

        assertThat(ticket.getCreatedAt()).isNotNull();
        assertThat(ticket.getUpdatedAt()).isNotNull();
        assertThat(ticket.getUpdatedAt()).isEqualTo(ticket.getCreatedAt());
    }

    @Test
    void onCreatePreservesExistingTimestamps() {
        Ticket ticket = new Ticket();
        LocalDateTime createdAt = LocalDateTime.of(2026, 7, 27, 10, 0);
        LocalDateTime updatedAt = LocalDateTime.of(2026, 7, 27, 11, 0);
        ticket.setCreatedAt(createdAt);
        ticket.setUpdatedAt(updatedAt);

        ticket.onCreate();

        assertThat(ticket.getCreatedAt()).isEqualTo(createdAt);
        assertThat(ticket.getUpdatedAt()).isEqualTo(updatedAt);
    }

    @Test
    void onUpdateRefreshesUpdatedAt() {
        Ticket ticket = new Ticket();
        LocalDateTime previous = LocalDateTime.of(2026, 7, 27, 12, 0);
        ticket.setUpdatedAt(previous);

        ticket.onUpdate();

        assertThat(ticket.getUpdatedAt()).isAfter(previous);
    }
}
