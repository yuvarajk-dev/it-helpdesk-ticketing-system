package com.yuvarajk.helpdesk.dto;

import com.yuvarajk.helpdesk.model.Category;
import com.yuvarajk.helpdesk.model.Priority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating and updating tickets.
 * Validates input before it reaches the service layer.
 */
public class TicketRequest {

    @NotBlank(message = "Title is required")
    @Size(min = 3, max = 100, message = "Title must be between 3 and 100 characters")
    private String title;

    @NotBlank(message = "Description is required")
    @Size(min = 10, max = 1000, message = "Description must be between 10 and 1000 characters")
    private String description;

    @NotNull(message = "Priority is required")
    private Priority priority = Priority.MEDIUM;

    @NotNull(message = "Category is required")
    private Category category = Category.OTHER;

    @Size(max = 50, message = "Engineer name must not exceed 50 characters")
    private String assignedEngineer;

    public TicketRequest() {
    }

    public TicketRequest(String title, String description, Priority priority,
                         Category category, String assignedEngineer) {
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.category = category;
        this.assignedEngineer = assignedEngineer;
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

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public String getAssignedEngineer() {
        return assignedEngineer;
    }

    public void setAssignedEngineer(String assignedEngineer) {
        this.assignedEngineer = assignedEngineer;
    }
}
