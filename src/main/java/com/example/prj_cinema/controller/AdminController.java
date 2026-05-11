package com.example.prj_cinema.controller;

import com.example.prj_cinema.domain.Role;
import com.example.prj_cinema.dto.MovieForm;
import com.example.prj_cinema.dto.ShowtimeForm;
import com.example.prj_cinema.service.CinemaService;
import com.example.prj_cinema.web.SessionUtil;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Controller quản lý admin
@Controller
@RequestMapping("/admin")
public class AdminController {

    // Khai báo service và phân trang
    private final CinemaService cinema;
    private final SessionUtil sessionUtil;
    private static final int MOVIE_PAGE_SIZE = 6;
    private static final int SHOWTIME_PAGE_SIZE = 6;

    // Constructor
    public AdminController(CinemaService cinema, SessionUtil sessionUtil) {
        this.cinema = cinema;
        this.sessionUtil = sessionUtil;
    }

    // Dashboard admin
    @GetMapping
    public String dashboard(HttpSession session, RedirectAttributes ra, Model model) {
        String guard = sessionUtil.require(session, ra, Role.ADMIN);
        if (guard != null) return guard;

        model.addAttribute("stats", cinema.dashboard());
        return "admin/dashboard";
    }

    // Hiển thị danh sách phim
    @GetMapping("/movies")
    public String movies(@RequestParam(defaultValue = "1") int page, HttpSession session, RedirectAttributes ra, Model model) {
        String guard = sessionUtil.require(session, ra, Role.ADMIN);
        if (guard != null) return guard;

        populateMovies(model, page);

        if (!model.containsAttribute("movieForm")) {
            model.addAttribute("movieForm", new MovieForm());
        }

        return "admin/movies";
    }

    // Thêm hoặc cập nhật phim
    @PostMapping("/movies")
    public String saveMovie(@RequestParam(required = false) Long id,
                            @RequestParam(defaultValue = "1") int page,
                            @Valid @ModelAttribute("movieForm") MovieForm form,
                            BindingResult result,
                            HttpSession session, RedirectAttributes ra, Model model) {

        String guard = sessionUtil.require(session, ra, Role.ADMIN);
        if (guard != null) return guard;

        // Kiểm tra validate
        if (result.hasErrors()) {
            populateMovies(model, page);
            return "admin/movies";
        }

        // Lưu phim
        try {
            cinema.saveMovie(id, form);

            ra.addFlashAttribute("success", "Đã lưu phim thành công.");
            return "redirect:/admin/movies?page=" + page;

            // Xử lý lỗi
        } catch (IllegalArgumentException ex) {

            String message = ex.getMessage();

            if ("Tên phim là bắt buộc.".equals(message)) {
                result.rejectValue("title", "movie.title", message);

            } else if ("Vui lòng chọn thể loại phim.".equals(message)) {
                result.rejectValue("genreId", "movie.genre", message);

            } else if ("Thời lượng phim phải từ 30 đến 300 phút.".equals(message)) {
                result.rejectValue("durationMinutes", "movie.duration", message);

            } else if ("URL poster phải bắt đầu bằng http hoặc https.".equals(message)) {
                result.rejectValue("posterUrl", "movie.poster", message);

            } else {
                result.reject("movie.save", message);
            }

            populateMovies(model, page);
            return "admin/movies";
        }
    }

    // Xóa phim
    @PostMapping("/movies/{id}/delete")
    public String deleteMovie(@PathVariable Long id,
                              @RequestParam(defaultValue = "1") int page,
                              HttpSession session,
                              RedirectAttributes ra) {

        String guard = sessionUtil.require(session, ra, Role.ADMIN);
        if (guard != null) return guard;

        try {
            cinema.deleteMovie(id);
            ra.addFlashAttribute("success", "Đã xóa phim.");

        } catch (Exception ex) {
            ra.addFlashAttribute("error", "Không thể xóa phim đã có suất chiếu.");
        }

        return "redirect:/admin/movies?page=" + page;
    }

    // Hiển thị danh sách suất chiếu
    @GetMapping("/showtimes")
    public String showtimes(@RequestParam(defaultValue = "1") int page,
                            HttpSession session,
                            RedirectAttributes ra,
                            Model model) {

        String guard = sessionUtil.require(session, ra, Role.ADMIN);
        if (guard != null) return guard;

        populateShowtimes(model, page);

        if (!model.containsAttribute("showtimeForm")) {
            model.addAttribute("showtimeForm", new ShowtimeForm());
        }

        return "admin/showtimes";
    }

    // Tạo suất chiếu
    @PostMapping("/showtimes")
    public String createShowtime(@RequestParam(defaultValue = "1") int page,
                                 @Valid @ModelAttribute("showtimeForm") ShowtimeForm form,
                                 BindingResult result,
                                 HttpSession session,
                                 RedirectAttributes ra,
                                 Model model) {

        String guard = sessionUtil.require(session, ra, Role.ADMIN);
        if (guard != null) return guard;

        // Kiểm tra validate
        if (result.hasErrors()) {
            populateShowtimes(model, page);
            return "admin/showtimes";
        }

        // Tạo suất chiếu
        try {
            cinema.createShowtime(
                    form.getMovieId(),
                    form.getRoomId(),
                    form.getStartTime(),
                    form.getPrice()
            );

            ra.addFlashAttribute("success", "Đã tạo suất chiếu thành công.");
            return "redirect:/admin/showtimes?page=" + page;

            // Xử lý lỗi
        } catch (Exception ex) {

            String message = ex.getMessage();

            if ("Vui lòng chọn phim.".equals(message)
                    || "Không tìm thấy phim.".equals(message)) {

                result.rejectValue("movieId", "showtime.movie", message);

            } else if ("Vui lòng chọn phòng chiếu.".equals(message)) {

                result.rejectValue("roomId", "showtime.room", message);

            } else if ("Giờ bắt đầu phải lớn hơn thời gian hiện tại.".equals(message)
                    || "Phòng chiếu bị trùng lịch. Cần cách tối thiểu 15 phút sau khi phim kết thúc.".equals(message)) {

                result.rejectValue("startTime", "showtime.startTime", message);

            } else if ("Giá vé phải lớn hơn 0.".equals(message)) {

                result.rejectValue("price", "showtime.price", message);

            } else {
                result.reject("showtime.save", message);
            }

            populateShowtimes(model, page);
            return "admin/showtimes";
        }
    }

    // Xóa suất chiếu
    @PostMapping("/showtimes/{id}/delete")
    public String deleteShowtime(@PathVariable Long id,
                                 @RequestParam(defaultValue = "1") int page,
                                 HttpSession session,
                                 RedirectAttributes ra) {

        String guard = sessionUtil.require(session, ra, Role.ADMIN);
        if (guard != null) return guard;

        try {
            cinema.deleteShowtime(id);
            ra.addFlashAttribute("success", "Đã xóa suất chiếu.");

        } catch (Exception ex) {
            ra.addFlashAttribute("error", "Không thể xóa suất chiếu đã có vé.");
        }

        return "redirect:/admin/showtimes?page=" + page;
    }

    // Load dữ liệu phim và phân trang
    private void populateMovies(Model model, int requestedPage) {

        long totalMovies = cinema.countMovies(false);

        int totalPages = totalMovies == 0
                ? 0
                : (int) Math.ceil((double) totalMovies / MOVIE_PAGE_SIZE);

        int currentPage = clampPage(requestedPage, totalPages);

        model.addAttribute("movies", cinema.movies(false, currentPage, MOVIE_PAGE_SIZE));
        model.addAttribute("genres", cinema.genres());
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalMovies", totalMovies);
    }

    // Load dữ liệu suất chiếu và phân trang
    private void populateShowtimes(Model model, int requestedPage) {

        long totalShowtimes = cinema.countAllShowtimes();

        int totalPages = totalShowtimes == 0
                ? 0
                : (int) Math.ceil((double) totalShowtimes / SHOWTIME_PAGE_SIZE);

        int currentPage = clampPage(requestedPage, totalPages);

        model.addAttribute("showtimes", cinema.allShowtimes(currentPage, SHOWTIME_PAGE_SIZE));
        model.addAttribute("movies", cinema.movies(true));
        model.addAttribute("rooms", cinema.rooms());
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalShowtimes", totalShowtimes);
    }

    // Giới hạn page hợp lệ
    private int clampPage(int requestedPage, int totalPages) {

        if (totalPages <= 0) {
            return 1;
        }

        return Math.max(1, Math.min(requestedPage, totalPages));
    }
}