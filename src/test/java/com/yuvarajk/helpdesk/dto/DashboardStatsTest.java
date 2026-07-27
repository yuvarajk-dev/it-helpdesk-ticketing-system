package com.yuvarajk.helpdesk.dto;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DashboardStatsTest {

    @Test
    void constructorPopulatesCounts() {
        DashboardStats stats = new DashboardStats(10, 3, 4, 3, 5);

        assertThat(stats.getTotalTickets()).isEqualTo(10);
        assertThat(stats.getOpenTickets()).isEqualTo(3);
        assertThat(stats.getInProgressTickets()).isEqualTo(4);
        assertThat(stats.getResolvedTickets()).isEqualTo(3);
        assertThat(stats.getHighPriorityTickets()).isEqualTo(5);
    }

    @Test
    void settersUpdateCounts() {
        DashboardStats stats = new DashboardStats();
        stats.setTotalTickets(12);
        stats.setOpenTickets(4);
        stats.setInProgressTickets(5);
        stats.setResolvedTickets(3);
        stats.setHighPriorityTickets(2);

        assertThat(stats.getTotalTickets()).isEqualTo(12);
        assertThat(stats.getHighPriorityTickets()).isEqualTo(2);
    }
}
