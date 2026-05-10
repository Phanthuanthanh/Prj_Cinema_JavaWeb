package com.example.prj_cinema.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Showtime(Long id, Long movieId, String movieTitle, int durationMinutes, Long roomId, String roomName,
                       LocalDateTime startTime, BigDecimal price, int totalSeats, int bookedSeats) {
    public LocalDateTime endTimeWithCleanup() {
        return startTime.plusMinutes(durationMinutes + 15L);
    }

    public boolean started(LocalDateTime now) {
        return !startTime.isAfter(now);
    }

    public boolean soldOut() {
        return totalSeats > 0 && bookedSeats >= totalSeats;
    }
}
