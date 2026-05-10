package com.example.prj_cinema.domain;

public record Movie(Long id, String title, Long genreId, String genreName, int durationMinutes, String description,
                    String posterUrl, boolean active) {
}
