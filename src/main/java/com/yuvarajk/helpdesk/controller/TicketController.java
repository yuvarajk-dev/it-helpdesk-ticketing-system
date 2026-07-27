package com.yuvarajk.helpdesk.controller;

import com.yuvarajk.helpdesk.dto.DashboardStats;
import com.yuvarajk.helpdesk.dto.StatusUpdateRequest;
import com.yuvarajk.helpdesk.dto.TicketRequest;
import com.yuvarajk.helpdesk.dto.TicketResponse;
import com.yuvarajk.helpdesk.model.Category;
import com.yuvarajk.helpdesk.model.Priority;
import com.yuvarajk.helpdesk.model.TicketStatus;
import com.yuvarajk.helpdesk.service.TicketService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

/**
 * REST controller for IT Helpdesk ticket operations.
 * Provides endpoints for CRUD, search, dashboard stats, and CSV export.
 */
@RestController
@RequestMapping("/api/tickets")
@CrossOrigin(origins = "*")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    /**
     * Get all tickets, optionally filtered by status.
     */
    @GetMapping
    public List<TicketResponse> getTickets(@RequestParam(required = false) TicketStatus status) {
        if (status != null) {
            return ticketService.findByStatus(status);
        }
        return ticketService.findAll();
    }

    /**
     * Get a single ticket by ID.
     */
    @GetMapping("/{id}")
    public TicketResponse getTicket(@PathVariable Long id) {
        return ticketService.findById(id);
    }

    /**
     * Create a new ticket.
     */
    @PostMapping
    public TicketResponse createTicket(@Valid @RequestBody TicketRequest request) {
        return ticketService.create(request);
    }

    /**
     * Update an existing ticket.
     */
    @PutMapping("/{id}")
    public TicketResponse updateTicket(@PathVariable Long id,
                                       @Valid @RequestBody TicketRequest request) {
        return ticketService.update(id, request);
    }

    /**
     * Update ticket status (In Progress, Resolve).
     */
    @PatchMapping("/{id}/status")
    public TicketResponse updateStatus(@PathVariable Long id,
                                        @Valid @RequestBody StatusUpdateRequest request) {
        return ticketService.updateStatus(id, request.getStatus());
    }

    /**
     * Reopen a resolved ticket.
     */
    @PatchMapping("/{id}/reopen")
    public TicketResponse reopenTicket(@PathVariable Long id) {
        return ticketService.updateStatus(id, TicketStatus.OPEN);
    }

    /**
     * Delete a ticket.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTicket(@PathVariable Long id) {
        if (!ticketService.delete(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }

    /**
     * Search tickets with optional keyword, status, priority, category, and sort.
     */
    @GetMapping("/search")
    public List<TicketResponse> searchTickets(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) TicketStatus status,
            @RequestParam(required = false) Priority priority,
            @RequestParam(required = false) Category category,
            @RequestParam(required = false, defaultValue = "newest") String sort) {
        return ticketService.searchTickets(keyword, status, priority, category, sort);
    }

    /**
     * Get dashboard statistics.
     */
    @GetMapping("/stats")
    public DashboardStats getDashboardStats() {
        return ticketService.getDashboardStats();
    }

    /**
     * Export all tickets as a CSV file download.
     */
    @GetMapping("/export/csv")
    public void exportCsv(HttpServletResponse response) throws IOException {
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=\"helpdesk-tickets.csv\"");
        response.getWriter().write(ticketService.exportToCsv());
        response.getWriter().flush();
    }
}
