package com.yuvarajk.helpdesk.repository;

import com.yuvarajk.helpdesk.model.Category;
import com.yuvarajk.helpdesk.model.Priority;
import com.yuvarajk.helpdesk.model.Ticket;
import com.yuvarajk.helpdesk.model.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for Ticket entities.
 * Provides CRUD operations plus custom queries for search, filtering, and statistics.
 */
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    // --- Filter queries ---
    List<Ticket> findByStatus(TicketStatus status);

    List<Ticket> findByPriority(Priority priority);

    List<Ticket> findByCategory(Category category);

    // --- Lookup ---
    Optional<Ticket> findByTicketNumber(String ticketNumber);

    // --- Dashboard statistics ---
    long countByStatus(TicketStatus status);

    long countByPriority(Priority priority);

    // --- Ticket number generation ---
    Optional<Ticket> findTopByOrderByIdDesc();

    // --- Advanced search with optional filters ---
    @Query("SELECT t FROM Ticket t WHERE " +
           "(:keyword IS NULL OR LOWER(t.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(t.ticketNumber) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(t.description) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:status IS NULL OR t.status = :status) " +
           "AND (:priority IS NULL OR t.priority = :priority) " +
           "AND (:category IS NULL OR t.category = :category) " +
           "ORDER BY t.createdAt DESC")
    List<Ticket> searchTickets(@Param("keyword") String keyword,
                               @Param("status") TicketStatus status,
                               @Param("priority") Priority priority,
                               @Param("category") Category category);
}
