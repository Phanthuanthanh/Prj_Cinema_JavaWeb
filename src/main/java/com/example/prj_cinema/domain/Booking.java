package com.example.prj_cinema.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Booking(Long id, String code, Long userId, String customerName, Long showtimeId, String movieTitle,
                      String roomName, LocalDateTime startTime, BigDecimal totalAmount, String status,
                      LocalDateTime createdAt, String seats) {
}
