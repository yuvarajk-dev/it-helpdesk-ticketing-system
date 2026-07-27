package com.yuvarajk.helpdesk.dto;

import com.yuvarajk.helpdesk.model.TicketStatus;
import jakarta.validation.constraints.NotNull;

public class StatusUpdateRequest {

    @NotNull(message = "Status is required")
    private TicketStatus status;

    public StatusUpdateRequest() {
    }

    public StatusUpdateRequest(TicketStatus status) {
        this.status = status;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public void setStatus(TicketStatus status) {
        this.status = status;
    }
}
