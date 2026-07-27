package com.yuvarajk.helpdesk.service;

import com.yuvarajk.helpdesk.dto.DashboardStats;
import com.yuvarajk.helpdesk.dto.TicketRequest;
import com.yuvarajk.helpdesk.dto.TicketResponse;
import com.yuvarajk.helpdesk.exception.TicketNotFoundException;
import com.yuvarajk.helpdesk.model.*;
import com.yuvarajk.helpdesk.repository.TicketRepository;
import org.springframework.stereotype.Service;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for ticket business logic.
 * Handles ticket number generation, DTO mapping, search, statistics, and CSV export.
 */
@Service
public class TicketService {

    private final TicketRepository ticketRepository;

    public TicketService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    /**
     * Retrieve all tickets as response DTOs.
     */
    public List<TicketResponse> findAll() {
        return ticketRepository.findAll()
                .stream()
                .map(TicketResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Find tickets filtered by status.
     */
    public List<TicketResponse> findByStatus(TicketStatus status) {
        return ticketRepository.findByStatus(status)
                .stream()
                .map(TicketResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Find a single ticket by ID.
     */
    public TicketResponse findById(Long id) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new TicketNotFoundException(id));
        return TicketResponse.fromEntity(ticket);
    }

    /**
     * Create a new ticket from the request DTO.
     * Auto-generates a unique ticket number (HD-0001, HD-0002, ...).
     */
    public TicketResponse create(TicketRequest request) {
        Ticket ticket = new Ticket();
        ticket.setTitle(request.getTitle());
        ticket.setDescription(request.getDescription());
        ticket.setPriority(request.getPriority());
        ticket.setCategory(request.getCategory());
        ticket.setAssignedEngineer(request.getAssignedEngineer());
        ticket.setStatus(TicketStatus.OPEN);
        ticket.setTicketNumber(generateTicketNumber());

        Ticket saved = ticketRepository.save(ticket);
        return TicketResponse.fromEntity(saved);
    }

    /**
     * Update an existing ticket with new data from the request DTO.
     */
    public TicketResponse update(Long id, TicketRequest request) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new TicketNotFoundException(id));

        ticket.setTitle(request.getTitle());
        ticket.setDescription(request.getDescription());
        ticket.setPriority(request.getPriority());
        ticket.setCategory(request.getCategory());
        ticket.setAssignedEngineer(request.getAssignedEngineer());

        Ticket saved = ticketRepository.save(ticket);
        return TicketResponse.fromEntity(saved);
    }

    /**
     * Update the status of a ticket.
     */
    public TicketResponse updateStatus(Long id, TicketStatus status) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new TicketNotFoundException(id));
        ticket.setStatus(status);
        Ticket saved = ticketRepository.save(ticket);
        return TicketResponse.fromEntity(saved);
    }

    /**
     * Delete a ticket by ID.
     * @return true if deleted, false if not found
     */
    public boolean delete(Long id) {
        if (!ticketRepository.existsById(id)) {
            return false;
        }
        ticketRepository.deleteById(id);
        return true;
    }

    /**
     * Search tickets with optional keyword, status, priority, category filters and sorting.
     */
    public List<TicketResponse> searchTickets(String keyword, TicketStatus status,
                                               Priority priority, Category category,
                                               String sortBy) {
        // Normalize empty keyword to null for the query
        String searchKeyword = (keyword != null && !keyword.trim().isEmpty()) ? keyword.trim() : null;

        List<Ticket> tickets = ticketRepository.searchTickets(searchKeyword, status, priority, category);

        // Apply sorting
        if (sortBy != null) {
            switch (sortBy.toLowerCase()) {
                case "oldest":
                    tickets.sort(Comparator.comparing(Ticket::getCreatedAt));
                    break;
                case "priority":
                    tickets.sort(Comparator.comparing(Ticket::getPriority));
                    break;
                case "status":
                    tickets.sort(Comparator.comparing(Ticket::getStatus));
                    break;
                case "newest":
                default:
                    tickets.sort(Comparator.comparing(Ticket::getCreatedAt).reversed());
                    break;
            }
        }

        return tickets.stream()
                .map(TicketResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Get dashboard statistics (counts by status and priority).
     */
    public DashboardStats getDashboardStats() {
        long total = ticketRepository.count();
        long open = ticketRepository.countByStatus(TicketStatus.OPEN);
        long inProgress = ticketRepository.countByStatus(TicketStatus.IN_PROGRESS);
        long resolved = ticketRepository.countByStatus(TicketStatus.RESOLVED);
        long highPriority = ticketRepository.countByPriority(Priority.HIGH);

        return new DashboardStats(total, open, inProgress, resolved, highPriority);
    }

    /**
     * Export all tickets as a CSV string.
     */
    public String exportToCsv() {
        List<Ticket> tickets = ticketRepository.findAll();
        StringWriter stringWriter = new StringWriter();
        PrintWriter writer = new PrintWriter(stringWriter);

        // CSV header
        writer.println("Ticket Number,Title,Description,Category,Priority,Status,Assigned Engineer,Created At,Updated At");

        // CSV rows
        for (Ticket ticket : tickets) {
            writer.printf("\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"%n",
                    escapeCsv(ticket.getTicketNumber()),
                    escapeCsv(ticket.getTitle()),
                    escapeCsv(ticket.getDescription()),
                    ticket.getCategory() != null ? ticket.getCategory().getDisplayName() : "",
                    ticket.getPriority(),
                    ticket.getStatus(),
                    escapeCsv(ticket.getAssignedEngineer()),
                    ticket.getCreatedAt() != null ? ticket.getCreatedAt().toString() : "",
                    ticket.getUpdatedAt() != null ? ticket.getUpdatedAt().toString() : "");
        }

        writer.flush();
        return stringWriter.toString();
    }

    // --- Private helper methods ---

    /**
     * Generates the next sequential ticket number in the format HD-XXXX.
     */
    private String generateTicketNumber() {
        return ticketRepository.findTopByOrderByIdDesc()
                .map(lastTicket -> {
                    String lastNumber = lastTicket.getTicketNumber();
                    if (lastNumber != null && lastNumber.startsWith("HD-")) {
                        int number = Integer.parseInt(lastNumber.substring(3));
                        return String.format("HD-%04d", number + 1);
                    }
                    return "HD-0001";
                })
                .orElse("HD-0001");
    }

    /**
     * Escapes a string for safe CSV inclusion.
     */
    private String escapeCsv(String value) {
        if (value == null) return "";
        return value.replace("\"", "\"\"");
    }
}
