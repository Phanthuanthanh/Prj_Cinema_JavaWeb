package com.example.prj_cinema.repository;

import com.example.prj_cinema.domain.Booking;
import com.example.prj_cinema.dto.DashboardStats;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Repository
public class BookingRepository {
    private final DataSource dataSource;
    private final org.springframework.jdbc.core.JdbcTemplate jdbc;

    public BookingRepository(DataSource dataSource) {
        this.dataSource = dataSource;
        this.jdbc = new org.springframework.jdbc.core.JdbcTemplate(dataSource);
    }

    public Long createBooking(Long userId, Long showtimeId, BigDecimal totalAmount, String code) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement("""
                    INSERT INTO bookings (code, user_id, showtime_id, total_amount, status)
                    VALUES (?, ?, ?, ?, 'PAID')
                    """, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, code);
            ps.setLong(2, userId);
            ps.setLong(3, showtimeId);
            ps.setBigDecimal(4, totalAmount);
            return ps;
        }, keyHolder);
        Object id = keyHolder.getKeys() == null ? null : keyHolder.getKeys().get("id");
        if (id instanceof Number number) {
            return number.longValue();
        }
        return keyHolder.getKey().longValue();
    }

    public void createTicket(Long bookingId, Long showtimeId, Long seatId, BigDecimal price) {
        jdbc.update("""
                        INSERT INTO tickets (booking_id, showtime_id, seat_id, price, status, active_lock)
                        VALUES (?, ?, ?, ?, 'ACTIVE', ?)
                        """,
                bookingId, showtimeId, seatId, price, seatId);
    }

    public boolean allSeatsAvailable(Long showtimeId, List<Long> seatIds) {
        if (seatIds.isEmpty()) {
            return false;
        }
        String marks = String.join(",", java.util.Collections.nCopies(seatIds.size(), "?"));
        List<Object> args = new java.util.ArrayList<>();
        args.add(showtimeId);
        args.addAll(seatIds);
        Long count = jdbc.queryForObject("""
                SELECT COUNT(*) FROM tickets
                WHERE showtime_id = ? AND status = 'ACTIVE' AND seat_id IN (%s)
                """.formatted(marks), Long.class, args.toArray());
        return count == 0;
    }

    public List<Long> activeSeatIds(Long showtimeId) {
        return jdbc.query("SELECT seat_id FROM tickets WHERE showtime_id = ? AND status = 'ACTIVE'",
                (rs, rowNum) -> rs.getLong("seat_id"), showtimeId);
    }

    public List<Booking> findByUser(Long userId) {
        return jdbc.query(baseSql() + " WHERE b.user_id = ? GROUP BY b.id ORDER BY b.created_at DESC", this::map, userId);
    }

    public Optional<Booking> findByCode(String code) {
        List<Booking> rows = jdbc.query(baseSql() + " WHERE b.code = ? GROUP BY b.id", this::map, code);
        return rows.stream().findFirst();
    }

    public Optional<Booking> findById(Long id) {
        List<Booking> rows = jdbc.query(baseSql() + " WHERE b.id = ? GROUP BY b.id", this::map, id);
        return rows.stream().findFirst();
    }

    public void cancel(Long bookingId) {
        jdbc.update("UPDATE bookings SET status = 'CANCELLED' WHERE id = ?", bookingId);
        jdbc.update("UPDATE tickets SET status = 'CANCELLED', active_lock = NULL WHERE booking_id = ?", bookingId);
    }

    public DashboardStats dashboard() {
        BigDecimal total = jdbc.queryForObject("SELECT COALESCE(SUM(total_amount), 0) FROM bookings WHERE status = 'PAID'", BigDecimal.class);
        Integer tickets = jdbc.queryForObject("SELECT COUNT(*) FROM tickets WHERE status = 'ACTIVE'", Integer.class);
        List<DashboardStats.MonthlyRevenue> monthly = jdbc.query("""
                SELECT FORMATDATETIME(created_at, 'yyyy-MM') month_key, SUM(total_amount) revenue
                FROM bookings
                WHERE status = 'PAID'
                GROUP BY FORMATDATETIME(created_at, 'yyyy-MM')
                ORDER BY month_key
                """, (rs, rowNum) -> new DashboardStats.MonthlyRevenue(rs.getString("month_key"), rs.getBigDecimal("revenue")));
        List<DashboardStats.MovieRevenue> top = jdbc.query("""
                SELECT m.title, SUM(b.total_amount) revenue
                FROM bookings b
                JOIN showtimes s ON s.id = b.showtime_id
                JOIN movies m ON m.id = s.movie_id
                WHERE b.status = 'PAID'
                GROUP BY m.title
                ORDER BY revenue DESC
                LIMIT 5
                """, (rs, rowNum) -> new DashboardStats.MovieRevenue(rs.getString("title"), rs.getBigDecimal("revenue")));
        return new DashboardStats(total, tickets == null ? 0 : tickets, monthly, top);
    }

    public Connection connection() throws java.sql.SQLException {
        return dataSource.getConnection();
    }

    private String baseSql() {
        return """
                SELECT b.id, b.code, b.user_id, u.full_name customer_name, b.showtime_id, m.title movie_title,
                       r.name room_name, s.start_time, b.total_amount, b.status, b.created_at,
                       GROUP_CONCAT(seats.seat_name ORDER BY seats.seat_name SEPARATOR ', ') seats
                FROM bookings b
                JOIN users u ON u.id = b.user_id
                JOIN showtimes s ON s.id = b.showtime_id
                JOIN movies m ON m.id = s.movie_id
                JOIN rooms r ON r.id = s.room_id
                JOIN tickets t ON t.booking_id = b.id
                JOIN seats ON seats.id = t.seat_id
                """;
    }

    private Booking map(java.sql.ResultSet rs, int rowNum) throws java.sql.SQLException {
        Timestamp created = rs.getTimestamp("created_at");
        return new Booking(rs.getLong("id"), rs.getString("code"), rs.getLong("user_id"),
                rs.getString("customer_name"), rs.getLong("showtime_id"), rs.getString("movie_title"),
                rs.getString("room_name"), rs.getTimestamp("start_time").toLocalDateTime(),
                rs.getBigDecimal("total_amount"), rs.getString("status"),
                created == null ? null : created.toLocalDateTime(), rs.getString("seats"));
    }
}
