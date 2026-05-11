package com.example.prj_cinema.service;

import com.example.prj_cinema.domain.*;
import com.example.prj_cinema.dto.DashboardStats;
import com.example.prj_cinema.dto.MovieForm;
import com.example.prj_cinema.dto.SeatView;
import com.example.prj_cinema.repository.BookingRepository;
import com.example.prj_cinema.repository.CatalogRepository;
import com.example.prj_cinema.repository.ShowtimeRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

@Service
public class CinemaService {
    private final CatalogRepository catalog;
    private final ShowtimeRepository showtimes;
    private final BookingRepository bookings;
    private final SecureRandom random = new SecureRandom();

    public CinemaService(CatalogRepository catalog, ShowtimeRepository showtimes, BookingRepository bookings) {
        this.catalog = catalog;
        this.showtimes = showtimes;
        this.bookings = bookings;
    }

    public List<Movie> movies(boolean activeOnly) {
        return catalog.movies(activeOnly);
    }

    public List<Movie> movies(boolean activeOnly, int page, int pageSize) {
        return catalog.movies(activeOnly, page, pageSize);
    }

    public long countMovies(boolean activeOnly) {
        return catalog.countMovies(activeOnly);
    }

    public Movie movie(Long id) {
        return catalog.movieById(id).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy phim."));
    }

    public List<Genre> genres() {
        return catalog.genres();
    }

    public List<Room> rooms() {
        return catalog.rooms();
    }

    public void saveMovie(Long id, MovieForm form) {
        validateMovie(form); 
        if (id == null) {
            catalog.createMovie(form);
        } else {
            catalog.updateMovie(id, form);
        }
    }

    public void deleteMovie(Long id) {
        catalog.deleteMovie(id);
    }

    public List<Showtime> publicShowtimes() {
        return showtimes.publicShowtimes();
    }

    public List<Showtime> publicShowtimes(int page, int pageSize) {
        return showtimes.publicShowtimes(page, pageSize);
    }

    public long countPublicShowtimes() {
        return showtimes.countPublicShowtimes();
    }

    public List<Showtime> allShowtimes() {
        return showtimes.all();
    }

    public List<Showtime> allShowtimes(int page, int pageSize) {
        return showtimes.all(page, pageSize);
    }

    public long countAllShowtimes() {
        return showtimes.countAllShowtimes();
    }

    public Showtime showtime(Long id) {
        return showtimes.findById(id).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy suất chiếu."));
    }

    public void createShowtime(Long movieId, Long roomId, LocalDateTime startTime, BigDecimal price) {
        Movie movie = movie(movieId);
        if (roomId == null) {
            throw new IllegalArgumentException("Vui lòng chọn phòng chiếu.");
        }
        if (startTime == null || !startTime.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Giờ bắt đầu phải lớn hơn thời gian hiện tại.");
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Giá vé phải lớn hơn 0.");
        }
        if (showtimes.hasRoomConflict(roomId, null, startTime, movie.durationMinutes())) {
            throw new IllegalArgumentException("Phòng chiếu bị trùng lịch. Cần cách tối thiểu 15 phút sau khi phim kết thúc.");
        }
        showtimes.create(movieId, roomId, startTime, price);
    }

    public void deleteShowtime(Long id) {
        showtimes.delete(id);
    }

    public List<SeatView> seatMap(Long showtimeId) {
        Showtime st = showtime(showtimeId);
        Set<Long> booked = activeSeatIds(showtimeId);
        return catalog.seatsByRoom(st.roomId()).stream()
                .map(seat -> new SeatView(seat.id(), seat.seatName(), booked.contains(seat.id())))
                .toList();
    }

    @Transactional
    public String book(Long userId, Long showtimeId, List<Long> seatIds) {
        Showtime st = showtime(showtimeId);
        if (st.started(LocalDateTime.now())) {
            throw new IllegalArgumentException("Suất chiếu đã bắt đầu, không thể đặt vé.");
        }
        if (seatIds == null || seatIds.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng chọn ít nhất một ghế.");
        }
        List<Long> uniqueSeatIds = seatIds.stream().distinct().toList();
        if (uniqueSeatIds.size() != seatIds.size()) {
            throw new IllegalArgumentException("Danh sách ghế không hợp lệ.");
        }
        if (catalog.countSeatsInRoom(st.roomId(), uniqueSeatIds) != uniqueSeatIds.size()) {
            throw new IllegalArgumentException("Ghế đã chọn không thuộc phòng chiếu của suất này.");
        }
        if (!bookings.allSeatsAvailable(showtimeId, uniqueSeatIds)) {
            throw new IllegalArgumentException("Một hoặc nhiều ghế vừa được đặt. Giao dịch đã hủy, vui lòng chọn lại.");
        }
        BigDecimal total = st.price().multiply(BigDecimal.valueOf(uniqueSeatIds.size()));
        String code = "CB" + System.currentTimeMillis() + random.nextInt(100);
        Long bookingId = bookings.createBooking(userId, showtimeId, total, code);
        try {
            for (Long seatId : uniqueSeatIds) {
                bookings.createTicket(bookingId, showtimeId, seatId, st.price());
            }
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalArgumentException("Một ghế vừa được đặt bởi khách khác. Toàn bộ giao dịch đã được hoàn tác.");
        }
        return code;
    }

    public List<Booking> history(Long userId) {
        return bookings.findByUser(userId);
    }

    public Booking bookingByCode(String code) {
        return bookings.findByCode(code).orElse(null);
    }

    @Transactional
    public void cancel(Long userId, Long bookingId) {
        Booking booking = bookings.findById(bookingId).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hóa đơn."));
        if (!booking.userId().equals(userId)) {
            throw new IllegalArgumentException("Bạn không có quyền hủy vé này.");
        }
        if (!"PAID".equals(booking.status())) {
            throw new IllegalArgumentException("Hóa đơn không còn hiệu lực.");
        }
        if (booking.startTime().minusHours(24).isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Chỉ được hủy vé trước giờ chiếu tối thiểu 24 giờ.");
        }
        bookings.cancel(bookingId);
    }

    public DashboardStats dashboard() {
        return bookings.dashboard();
    }

    public List<Showtime> showtimesByMovie(Long movieId, int page, int pageSize) {
        return showtimes.findByMovieId(movieId, page, pageSize);
    }

    public long countShowtimesByMovie(Long movieId) {
        return showtimes.countByMovieId(movieId);
    }

    private Set<Long> activeSeatIds(Long showtimeId) {
        return new HashSet<>(bookings.activeSeatIds(showtimeId));
    }

    private void validateMovie(MovieForm form) {
        if (form.getTitle() == null || form.getTitle().isBlank()) {
            throw new IllegalArgumentException("Tên phim là bắt buộc.");
        }
        if (form.getGenreId() == null) {
            throw new IllegalArgumentException("Vui lòng chọn thể loại phim.");
        }
        if (form.getDurationMinutes() < 30 || form.getDurationMinutes() > 300) {
            throw new IllegalArgumentException("Thời lượng phim phải từ 30 đến 300 phút.");
        }
        if (form.getPosterUrl() != null && !form.getPosterUrl().isBlank() && !form.getPosterUrl().startsWith("http")) {
            throw new IllegalArgumentException("URL poster phải bắt đầu bằng http hoặc https.");
        }
    }
}
