package com.yuvarajk.helpdesk.dto;

import com.yuvarajk.helpdesk.model.Category;
import com.yuvarajk.helpdesk.model.Priority;
import com.yuvarajk.helpdesk.model.Ticket;
import com.yuvarajk.helpdesk.model.TicketStatus;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Response DTO for ticket data sent to the frontend.
 * Includes formatted dates and display-friendly values.
 */
public class TicketResponse {

    private static final DateTimeFormatter DISPLAY_FORMAT =
            DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm");

    private Long id;
    private String ticketNumber;
    private String title;
    private String description;
    private Priority priority;
    private TicketStatus status;
    private Category category;
    private String categoryDisplayName;
    private String assignedEngineer;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdAtFormatted;
    private String updatedAtFormatted;

    public TicketResponse() {
    }

    /**
     * Factory method to convert a Ticket entity to a TicketResponse DTO.
     */
    public static TicketResponse fromEntity(Ticket ticket) {
        TicketResponse response = new TicketResponse();
        response.setId(ticket.getId());
        response.setTicketNumber(ticket.getTicketNumber());
        response.setTitle(ticket.getTitle());
        response.setDescription(ticket.getDescription());
        response.setPriority(ticket.getPriority());
        response.setStatus(ticket.getStatus());
        response.setCategory(ticket.getCategory());
        response.setCategoryDisplayName(
                ticket.getCategory() != null ? ticket.getCategory().getDisplayName() : null);
        response.setAssignedEngineer(ticket.getAssignedEngineer());
        response.setCreatedAt(ticket.getCreatedAt());
        response.setUpdatedAt(ticket.getUpdatedAt());
        response.setCreatedAtFormatted(
                ticket.getCreatedAt() != null ? ticket.getCreatedAt().format(DISPLAY_FORMAT) : null);
        response.setUpdatedAtFormatted(
                ticket.getUpdatedAt() != null ? ticket.getUpdatedAt().format(DISPLAY_FORMAT) : null);
        return response;
    }

    // --- Getters and Setters ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTicketNumber() {
        return ticketNumber;
    }

    public void setTicketNumber(String ticketNumber) {
        this.ticketNumber = ticketNumber;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public void setStatus(TicketStatus status) {
        this.status = status;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public String getCategoryDisplayName() {
        return categoryDisplayName;
    }

    public void setCategoryDisplayName(String categoryDisplayName) {
        this.categoryDisplayName = categoryDisplayName;
    }

    public String getAssignedEngineer() {
        return assignedEngineer;
    }

    public void setAssignedEngineer(String assignedEngineer) {
        this.assignedEngineer = assignedEngineer;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getCreatedAtFormatted() {
        return createdAtFormatted;
    }

    public void setCreatedAtFormatted(String createdAtFormatted) {
        this.createdAtFormatted = createdAtFormatted;
    }

    public String getUpdatedAtFormatted() {
        return updatedAtFormatted;
    }

    public void setUpdatedAtFormatted(String updatedAtFormatted) {
        this.updatedAtFormatted = updatedAtFormatted;
    }
}
