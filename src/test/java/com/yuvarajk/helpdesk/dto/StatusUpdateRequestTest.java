package com.yuvarajk.helpdesk.dto;

import com.yuvarajk.helpdesk.model.TicketStatus;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class StatusUpdateRequestTest {

    @Test
    void constructorAndSetterExposeStatus() {
        StatusUpdateRequest request = new StatusUpdateRequest(TicketStatus.RESOLVED);

        assertThat(request.getStatus()).isEqualTo(TicketStatus.RESOLVED);

        request.setStatus(TicketStatus.OPEN);

        assertThat(request.getStatus()).isEqualTo(TicketStatus.OPEN);
    }
}
