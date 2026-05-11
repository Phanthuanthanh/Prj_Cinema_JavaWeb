package com.example.prj_cinema.repository;

import com.example.prj_cinema.domain.Showtime;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class ShowtimeRepository {
    private final JdbcClient jdbc;

    public ShowtimeRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<Showtime> publicShowtimes() {
        return jdbc.sql(baseSql("WHERE s.start_time > CURRENT_TIMESTAMP") + " ORDER BY s.start_time")
                .query(this::map)
                .list();
    }

    public List<Showtime> publicShowtimes(int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        return jdbc.sql(baseSql("WHERE s.start_time > CURRENT_TIMESTAMP") + " ORDER BY s.start_time LIMIT " + pageSize + " OFFSET " + offset)
                .query(this::map)
                .list();
    }

    public List<Showtime> all() {
        return jdbc.sql(baseSql("") + " ORDER BY s.start_time DESC")
                .query(this::map)
                .list();
    }

    public List<Showtime> all(int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        return jdbc.sql(baseSql("") + " ORDER BY s.start_time DESC LIMIT " + pageSize + " OFFSET " + offset)
                .query(this::map)
                .list();
    }

    public long countPublicShowtimes() {
        return jdbc.sql("SELECT COUNT(*) FROM showtimes WHERE start_time > CURRENT_TIMESTAMP")
                .query(Long.class)
                .single();
    }

    public long countAllShowtimes() {
        return jdbc.sql("SELECT COUNT(*) FROM showtimes")
                .query(Long.class)
                .single();
    }

    public Optional<Showtime> findById(Long id) {
        return jdbc.sql(baseSql("WHERE s.id = :id"))
                .param("id", id)
                .query(this::map)
                .optional();
    }

    public List<Showtime> findByMovieId(Long movieId, int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        return jdbc.sql(baseSql("WHERE s.movie_id = :movieId AND s.start_time > CURRENT_TIMESTAMP") +
                " ORDER BY s.start_time LIMIT " + pageSize + " OFFSET " + offset)
                .param("movieId", movieId)
                .query(this::map)
                .list();
    }

    public long countByMovieId(Long movieId) {
        return jdbc.sql("SELECT COUNT(*) FROM showtimes WHERE movie_id = :movieId AND start_time > CURRENT_TIMESTAMP")
                .param("movieId", movieId)
                .query(Long.class)
                .single();
    }

    public boolean hasRoomConflict(Long roomId, Long ignoreShowtimeId, LocalDateTime start, int durationMinutes) {
        LocalDateTime end = start.plusMinutes(durationMinutes + 15L);
        Long count = jdbc.sql("""
                SELECT COUNT(*)
                FROM showtimes s
                JOIN movies m ON m.id = s.movie_id
                WHERE s.room_id = :roomId
                  AND (:ignoreId IS NULL OR s.id <> :ignoreId)
                  AND s.start_time < :endTime
                  AND DATEADD('MINUTE', m.duration_minutes + 15, s.start_time) > :startTime
                """)
                .param("roomId", roomId)
                .param("ignoreId", ignoreShowtimeId)
                .param("startTime", Timestamp.valueOf(start))
                .param("endTime", Timestamp.valueOf(end))
                .query(Long.class)
                .single();
        return count > 0;
    }

    public void create(Long movieId, Long roomId, LocalDateTime startTime, BigDecimal price) {
        jdbc.sql("INSERT INTO showtimes (movie_id, room_id, start_time, price) VALUES (:movieId, :roomId, :startTime, :price)")
                .param("movieId", movieId)
                .param("roomId", roomId)
                .param("startTime", Timestamp.valueOf(startTime))
                .param("price", price)
                .update();
    }

    public void delete(Long id) {
        jdbc.sql("DELETE FROM showtimes WHERE id = :id").param("id", id).update();
    }

    private String baseSql(String whereClause) {
        return """
                SELECT s.id, s.movie_id, m.title movie_title, m.duration_minutes, s.room_id, r.name room_name,
                       s.start_time, s.price, COUNT(DISTINCT seats.id) total_seats,
                       COUNT(DISTINCT CASE WHEN t.status = 'ACTIVE' THEN t.seat_id END) booked_seats
                FROM showtimes s
                JOIN movies m ON m.id = s.movie_id
                JOIN rooms r ON r.id = s.room_id
                JOIN seats ON seats.room_id = r.id
                LEFT JOIN tickets t ON t.showtime_id = s.id
                %s
                GROUP BY s.id, s.movie_id, m.title, m.duration_minutes, s.room_id, r.name, s.start_time, s.price
                """.formatted(whereClause);
    }

    private Showtime map(java.sql.ResultSet rs, int rowNum) throws java.sql.SQLException {
        return new Showtime(rs.getLong("id"), rs.getLong("movie_id"), rs.getString("movie_title"),
                rs.getInt("duration_minutes"), rs.getLong("room_id"), rs.getString("room_name"),
                rs.getTimestamp("start_time").toLocalDateTime(), rs.getBigDecimal("price"),
                rs.getInt("total_seats"), rs.getInt("booked_seats"));
    }
}
