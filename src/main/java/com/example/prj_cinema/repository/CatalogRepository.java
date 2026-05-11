package com.example.prj_cinema.repository;

import com.example.prj_cinema.domain.Genre;
import com.example.prj_cinema.domain.Movie;
import com.example.prj_cinema.domain.Room;
import com.example.prj_cinema.domain.Seat;
import com.example.prj_cinema.dto.MovieForm;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class CatalogRepository {
    private final JdbcClient jdbc;
    private final JdbcTemplate jdbcTemplate;

    public CatalogRepository(JdbcClient jdbc, JdbcTemplate jdbcTemplate) {
        this.jdbc = jdbc;
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Genre> genres() {
        return jdbc.sql("SELECT * FROM genres ORDER BY name")
                .query((rs, rowNum) -> new Genre(rs.getLong("id"), rs.getString("name")))
                .list();
    }

    public List<Room> rooms() {
        return jdbc.sql("SELECT * FROM rooms ORDER BY name")
                .query((rs, rowNum) -> new Room(rs.getLong("id"), rs.getString("name"), rs.getInt("seat_rows"), rs.getInt("seat_cols")))
                .list();
    }

    public List<Movie> movies(boolean onlyActive) {
        String sql = """
                SELECT m.*, g.name genre_name FROM movies m
                JOIN genres g ON g.id = m.genre_id
                WHERE (:onlyActive = FALSE OR m.active = TRUE)
                ORDER BY m.title
                """;
        return jdbc.sql(sql)
                .param("onlyActive", onlyActive)
                .query(this::movie)
                .list();
    }

    public List<Movie> movies(boolean onlyActive, int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        String sql = """
                SELECT m.*, g.name genre_name FROM movies m
                JOIN genres g ON g.id = m.genre_id
                WHERE (:onlyActive = FALSE OR m.active = TRUE)
                ORDER BY m.title LIMIT %d OFFSET %d
                """.formatted(pageSize, offset);
        return jdbc.sql(sql)
                .param("onlyActive", onlyActive)
                .query(this::movie)
                .list();
    }

    public long countMovies(boolean onlyActive) {
        return jdbc.sql("SELECT COUNT(*) FROM movies WHERE (:onlyActive = FALSE OR active = TRUE)")
                .param("onlyActive", onlyActive)
                .query(Long.class)
                .single();
    }

    public Optional<Movie> movieById(Long id) {
        return jdbc.sql("SELECT m.*, g.name genre_name FROM movies m JOIN genres g ON g.id = m.genre_id WHERE m.id = :id")
                .param("id", id)
                .query(this::movie)
                .optional();
    }

    public void createMovie(MovieForm form) {
        jdbc.sql("""
                INSERT INTO movies (title, genre_id, duration_minutes, description, poster_url, active)
                VALUES (:title, :genreId, :duration, :description, :posterUrl, :active)
                """)
                .param("title", form.getTitle())
                .param("genreId", form.getGenreId())
                .param("duration", form.getDurationMinutes())
                .param("description", form.getDescription())
                .param("posterUrl", form.getPosterUrl())
                .param("active", form.isActive())
                .update();
    }

    public void updateMovie(Long id, MovieForm form) {
        jdbc.sql("""
                UPDATE movies SET title = :title, genre_id = :genreId, duration_minutes = :duration,
                    description = :description, poster_url = :posterUrl, active = :active
                WHERE id = :id
                """)
                .param("id", id)
                .param("title", form.getTitle())
                .param("genreId", form.getGenreId())
                .param("duration", form.getDurationMinutes())
                .param("description", form.getDescription())
                .param("posterUrl", form.getPosterUrl())
                .param("active", form.isActive())
                .update();
    }

    public void deleteMovie(Long id) {
        jdbc.sql("DELETE FROM movies WHERE id = :id").param("id", id).update();
    }

    public List<Seat> seatsByRoom(Long roomId) {
        return jdbc.sql("SELECT * FROM seats WHERE room_id = :roomId ORDER BY seat_name")
                .param("roomId", roomId)
                .query((rs, rowNum) -> new Seat(rs.getLong("id"), rs.getLong("room_id"), rs.getString("seat_name")))
                .list();
    }

    public long countSeatsInRoom(Long roomId, List<Long> seatIds) {
        if (seatIds == null || seatIds.isEmpty()) {
            return 0;
        }
        String marks = String.join(",", java.util.Collections.nCopies(seatIds.size(), "?"));
        List<Object> args = new java.util.ArrayList<>();
        args.add(roomId);
        args.addAll(seatIds);
        Long count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM seats WHERE room_id = ? AND id IN (%s)".formatted(marks),
                Long.class, args.toArray());
        return count == null ? 0 : count;
    }

    private Movie movie(java.sql.ResultSet rs, int rowNum) throws java.sql.SQLException {
        return new Movie(rs.getLong("id"), rs.getString("title"), rs.getLong("genre_id"), rs.getString("genre_name"),
                rs.getInt("duration_minutes"), rs.getString("description"), rs.getString("poster_url"), rs.getBoolean("active"));
    }
}
