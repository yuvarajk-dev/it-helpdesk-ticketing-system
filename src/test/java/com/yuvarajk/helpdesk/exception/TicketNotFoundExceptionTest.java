package com.yuvarajk.helpdesk.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TicketNotFoundExceptionTest {

    @Test
    void constructorWithIdFormatsMessage() {
        TicketNotFoundException exception = new TicketNotFoundException(42L);

        assertThat(exception).hasMessage("Ticket not found with ID: 42");
    }

    @Test
    void constructorWithTicketNumberFormatsMessage() {
        TicketNotFoundException exception = new TicketNotFoundException("HD-0021");

        assertThat(exception).hasMessage("Ticket not found: HD-0021");
    }
}