package com.yuvarajk.helpdesk.dto;

import com.yuvarajk.helpdesk.model.Category;
import com.yuvarajk.helpdesk.model.Priority;
import com.yuvarajk.helpdesk.model.Ticket;
import com.yuvarajk.helpdesk.model.TicketStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class TicketResponseTest {

    @Test
    void fromEntityMapsDisplayFieldsAndFormattedDates() {
        Ticket ticket = new Ticket();
        ticket.setId(7L);
        ticket.setTicketNumber("HD-0042");
        ticket.setTitle("VPN down");
        ticket.setDescription("The VPN gateway is not responding");
        ticket.setPriority(Priority.HIGH);
        ticket.setStatus(TicketStatus.IN_PROGRESS);
        ticket.setCategory(Category.NETWORK);
        ticket.setAssignedEngineer("Anita");
        ticket.setCreatedAt(LocalDateTime.of(2026, 7, 27, 14, 30));
        ticket.setUpdatedAt(LocalDateTime.of(2026, 7, 27, 15, 45));

        TicketResponse response = TicketResponse.fromEntity(ticket);

        assertThat(response.getId()).isEqualTo(7L);
        assertThat(response.getCategoryDisplayName()).isEqualTo("Network");
        assertThat(response.getCreatedAtFormatted()).isEqualTo("Jul 27, 2026 14:30");
        assertThat(response.getUpdatedAtFormatted()).isEqualTo("Jul 27, 2026 15:45");
    }

    @Test
    void fromEntityHandlesNullOptionalFields() {
        Ticket ticket = new Ticket();
        ticket.setTicketNumber("HD-0099");
        ticket.setTitle("Minimal ticket");
        ticket.setDescription("Minimal description for mapping");
        ticket.setPriority(Priority.MEDIUM);
        ticket.setStatus(TicketStatus.OPEN);
        ticket.setCategory(null);

        TicketResponse response = TicketResponse.fromEntity(ticket);

        assertThat(response.getCategoryDisplayName()).isNull();
        assertThat(response.getCreatedAtFormatted()).isNull();
        assertThat(response.getUpdatedAtFormatted()).isNull();
    }
}
