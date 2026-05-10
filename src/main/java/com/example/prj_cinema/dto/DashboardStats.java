package com.example.prj_cinema.dto;

import java.math.BigDecimal;
import java.util.List;

public record DashboardStats(BigDecimal totalRevenue, int ticketsSold, List<MonthlyRevenue> monthlyRevenue,
                             List<MovieRevenue> topMovies) {
    public record MonthlyRevenue(String month, BigDecimal revenue) {
    }

    public record MovieRevenue(String title, BigDecimal revenue) {
    }
}
