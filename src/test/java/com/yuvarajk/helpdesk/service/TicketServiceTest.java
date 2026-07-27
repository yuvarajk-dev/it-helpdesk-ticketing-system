package com.yuvarajk.helpdesk.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.yuvarajk.helpdesk.dto.DashboardStats;
import com.yuvarajk.helpdesk.dto.TicketRequest;
import com.yuvarajk.helpdesk.dto.TicketResponse;
import com.yuvarajk.helpdesk.exception.TicketNotFoundException;
import com.yuvarajk.helpdesk.model.Category;
import com.yuvarajk.helpdesk.model.Priority;
import com.yuvarajk.helpdesk.model.Ticket;
import com.yuvarajk.helpdesk.model.TicketStatus;
import com.yuvarajk.helpdesk.repository.TicketRepository;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    @Mock
    private TicketRepository ticketRepository;

    @InjectMocks
    private TicketService ticketService;

    private Ticket openTicket;
    private Ticket inProgressTicket;

    @BeforeEach
    void setUp() {
        openTicket = ticket(1L, "HD-0001", "Email outage", "Users cannot send mail", Priority.HIGH,
                TicketStatus.OPEN, Category.EMAIL, "Priya", LocalDateTime.of(2026, 7, 27, 8, 0),
                LocalDateTime.of(2026, 7, 27, 8, 15));

        inProgressTicket = ticket(2L, "HD-0002", "Printer jam", "The office printer is jammed", Priority.MEDIUM,
                TicketStatus.IN_PROGRESS, Category.PRINTER, "Arun", LocalDateTime.of(2026, 7, 27, 9, 0),
                LocalDateTime.of(2026, 7, 27, 9, 10));
    }

    @Test
    void findAllMapsEntitiesToResponses() {
        when(ticketRepository.findAll()).thenReturn(List.of(openTicket, inProgressTicket));

        List<TicketResponse> responses = ticketService.findAll();

        assertThat(responses).extracting(TicketResponse::getTicketNumber)
                .containsExactly("HD-0001", "HD-0002");
    }

    @Test
    void findByStatusFiltersAndMapsResponses() {
        when(ticketRepository.findByStatus(TicketStatus.OPEN)).thenReturn(List.of(openTicket));

        List<TicketResponse> responses = ticketService.findByStatus(TicketStatus.OPEN);

        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getStatus()).isEqualTo(TicketStatus.OPEN);
    }

    @Test
    void findByIdReturnsMappedResponseWhenTicketExists() {
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(openTicket));

        TicketResponse response = ticketService.findById(1L);

        assertThat(response.getTicketNumber()).isEqualTo("HD-0001");
        assertThat(response.getCategoryDisplayName()).isEqualTo("Email");
    }

    @Test
    void findByIdThrowsWhenTicketDoesNotExist() {
        when(ticketRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ticketService.findById(99L))
                .isInstanceOf(TicketNotFoundException.class)
                .hasMessage("Ticket not found with ID: 99");
    }

    @Test
    void createSetsDefaultsAndGeneratesNextTicketNumber() {
        Ticket lastTicket = ticket(10L, "HD-0007", "Previous", "Previous ticket", Priority.LOW,
                                TicketStatus.RESOLVED, Category.OTHER, "Sam",
                LocalDateTime.of(2026, 7, 26, 12, 0), LocalDateTime.of(2026, 7, 26, 13, 0));
        when(ticketRepository.findTopByOrderByIdDesc()).thenReturn(Optional.of(lastTicket));
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(invocation -> {
            Ticket ticket = invocation.getArgument(0);
            ticket.setId(11L);
            return ticket;
        });

        TicketRequest request = new TicketRequest("VPN not connecting", "Users cannot connect to the VPN service",
                Priority.HIGH, Category.NETWORK, "Maya");

        TicketResponse response = ticketService.create(request);

        assertThat(response.getId()).isEqualTo(11L);
        assertThat(response.getTicketNumber()).isEqualTo("HD-0008");
        assertThat(response.getStatus()).isEqualTo(TicketStatus.OPEN);
        assertThat(response.getCategory()).isEqualTo(Category.NETWORK);
        verify(ticketRepository).save(any(Ticket.class));
    }

    @Test
    void updateCopiesFieldsIntoExistingTicket() {
        Ticket existing = ticket(4L, "HD-0010", "Old title", "Old description", Priority.LOW,
                TicketStatus.OPEN, Category.SOFTWARE, "Dev", LocalDateTime.of(2026, 7, 20, 10, 0),
                LocalDateTime.of(2026, 7, 20, 10, 5));
        when(ticketRepository.findById(4L)).thenReturn(Optional.of(existing));
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TicketRequest request = new TicketRequest("New title", "New ticket description", Priority.HIGH,
                Category.SECURITY, "Nina");

        TicketResponse response = ticketService.update(4L, request);

        assertThat(response.getTitle()).isEqualTo("New title");
        assertThat(response.getPriority()).isEqualTo(Priority.HIGH);
        assertThat(response.getCategory()).isEqualTo(Category.SECURITY);
        assertThat(response.getTicketNumber()).isEqualTo("HD-0010");
    }

    @Test
    void updateStatusChangesStatusOnly() {
        Ticket existing = ticket(5L, "HD-0011", "Old title", "Old description", Priority.LOW,
                TicketStatus.OPEN, Category.SOFTWARE, null, LocalDateTime.of(2026, 7, 21, 10, 0),
                LocalDateTime.of(2026, 7, 21, 10, 5));
        when(ticketRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TicketResponse response = ticketService.updateStatus(5L, TicketStatus.RESOLVED);

        assertThat(response.getStatus()).isEqualTo(TicketStatus.RESOLVED);
        assertThat(response.getTitle()).isEqualTo("Old title");
    }

    @Test
    void deleteReturnsFalseWhenTicketIsMissing() {
        when(ticketRepository.existsById(123L)).thenReturn(false);

        assertThat(ticketService.delete(123L)).isFalse();
        verify(ticketRepository, never()).deleteById(123L);
    }

    @Test
    void deleteRemovesExistingTicket() {
        when(ticketRepository.existsById(123L)).thenReturn(true);

        assertThat(ticketService.delete(123L)).isTrue();
        verify(ticketRepository).deleteById(123L);
    }

    @Test
    void searchTicketsTrimsKeywordAndSortsByOldest() {
        Ticket older = ticket(1L, "HD-0002", "Printer issue", "Printer is offline", Priority.MEDIUM,
                TicketStatus.OPEN, Category.PRINTER, null, LocalDateTime.of(2026, 7, 27, 7, 0),
                LocalDateTime.of(2026, 7, 27, 7, 5));
        Ticket newer = ticket(2L, "HD-0003", "Network issue", "Wi-Fi is down", Priority.HIGH,
                TicketStatus.IN_PROGRESS, Category.NETWORK, null, LocalDateTime.of(2026, 7, 27, 9, 0),
                LocalDateTime.of(2026, 7, 27, 9, 5));
        when(ticketRepository.searchTickets("printer", null, null, null))
                .thenReturn(new ArrayList<>(List.of(newer, older)));

        List<TicketResponse> responses = ticketService.searchTickets(" printer ", null, null, null, "oldest");

        assertThat(responses).extracting(TicketResponse::getTicketNumber)
                .containsExactly("HD-0002", "HD-0003");
    }

    @Test
    void searchTicketsSortsByPriorityAndStatus() {
        Ticket lowPriority = ticket(1L, "HD-0004", "Low priority", "Low priority ticket", Priority.LOW,
                TicketStatus.RESOLVED, Category.OTHER, null, LocalDateTime.of(2026, 7, 27, 11, 0),
                LocalDateTime.of(2026, 7, 27, 11, 5));
        Ticket highPriority = ticket(2L, "HD-0005", "High priority", "High priority ticket", Priority.HIGH,
                TicketStatus.OPEN, Category.OTHER, null, LocalDateTime.of(2026, 7, 27, 10, 0),
                LocalDateTime.of(2026, 7, 27, 10, 5));

        when(ticketRepository.searchTickets(null, null, null, null))
                .thenReturn(new ArrayList<>(List.of(highPriority, lowPriority)));

        List<TicketResponse> byPriority = ticketService.searchTickets(null, null, null, null, "priority");
        List<TicketResponse> byStatus = ticketService.searchTickets(null, null, null, null, "status");

        assertThat(byPriority).extracting(TicketResponse::getPriority)
                .containsExactly(Priority.LOW, Priority.HIGH);
        assertThat(byStatus).extracting(TicketResponse::getStatus)
                .containsExactly(TicketStatus.OPEN, TicketStatus.RESOLVED);
    }

    @Test
    void getDashboardStatsReturnsRepositoryCounts() {
        when(ticketRepository.count()).thenReturn(8L);
        when(ticketRepository.countByStatus(TicketStatus.OPEN)).thenReturn(3L);
        when(ticketRepository.countByStatus(TicketStatus.IN_PROGRESS)).thenReturn(2L);
        when(ticketRepository.countByStatus(TicketStatus.RESOLVED)).thenReturn(3L);
        when(ticketRepository.countByPriority(Priority.HIGH)).thenReturn(4L);

        DashboardStats stats = ticketService.getDashboardStats();

        assertThat(stats.getTotalTickets()).isEqualTo(8L);
        assertThat(stats.getOpenTickets()).isEqualTo(3L);
        assertThat(stats.getHighPriorityTickets()).isEqualTo(4L);
    }

    @Test
    void exportToCsvEscapesQuotesAndHandlesNulls() {
        Ticket csvTicket = ticket(3L, "HD-0099", "Printer \"offline\"", "Desc with \"quotes\"", Priority.HIGH,
                TicketStatus.RESOLVED, Category.PRINTER, "Ravi", LocalDateTime.of(2026, 7, 27, 12, 0),
                LocalDateTime.of(2026, 7, 27, 12, 30));
        Ticket nullFieldTicket = ticket(4L, "HD-0100", "Null category", "No category available", Priority.LOW,
                TicketStatus.OPEN, null, null, null, null);
        when(ticketRepository.findAll()).thenReturn(List.of(csvTicket, nullFieldTicket));

        String csv = ticketService.exportToCsv();

        assertThat(csv).contains("Ticket Number,Title,Description,Category,Priority,Status,Assigned Engineer,Created At,Updated At");
        assertThat(csv).contains("\"HD-0099\",\"Printer \"\"offline\"\"\",\"Desc with \"\"quotes\"\"\",\"Printer\",\"HIGH\",\"RESOLVED\",\"Ravi\"");
        assertThat(csv).contains("\"HD-0100\",\"Null category\",\"No category available\",\"\",\"LOW\",\"OPEN\",\"\",\"\",\"\"");
    }

    private Ticket ticket(Long id, String ticketNumber, String title, String description, Priority priority,
                          TicketStatus status, Category category, String assignedEngineer,
                          LocalDateTime createdAt, LocalDateTime updatedAt) {
        Ticket ticket = new Ticket();
        ticket.setId(id);
        ticket.setTicketNumber(ticketNumber);
        ticket.setTitle(title);
        ticket.setDescription(description);
        ticket.setPriority(priority);
        ticket.setStatus(status);
        ticket.setCategory(category);
        ticket.setAssignedEngineer(assignedEngineer);
        ticket.setCreatedAt(createdAt);
        ticket.setUpdatedAt(updatedAt);
        return ticket;
    }
}
