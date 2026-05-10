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

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final CinemaService cinema;
    private final SessionUtil sessionUtil;

    public AdminController(CinemaService cinema, SessionUtil sessionUtil) {
        this.cinema = cinema;
        this.sessionUtil = sessionUtil;
    }

    @GetMapping
    public String dashboard(HttpSession session, RedirectAttributes ra, Model model) {
        String guard = sessionUtil.require(session, ra, Role.ADMIN);
        if (guard != null) return guard;
        model.addAttribute("stats", cinema.dashboard());
        return "admin/dashboard";
    }

    @GetMapping("/movies")
    public String movies(HttpSession session, RedirectAttributes ra, Model model) {
        String guard = sessionUtil.require(session, ra, Role.ADMIN);
        if (guard != null) return guard;
        model.addAttribute("movies", cinema.movies(false));
        model.addAttribute("genres", cinema.genres());
        if (!model.containsAttribute("movieForm")) {
            model.addAttribute("movieForm", new MovieForm());
        }
        return "admin/movies";
    }

    @PostMapping("/movies")
    public String saveMovie(@RequestParam(required = false) Long id, 
                            @Valid @ModelAttribute("movieForm") MovieForm form,
                            BindingResult result,
                            HttpSession session, RedirectAttributes ra) {
        String guard = sessionUtil.require(session, ra, Role.ADMIN);
        if (guard != null) return guard;

        if (result.hasErrors()) {
            ra.addFlashAttribute("error", result.getAllErrors().get(0).getDefaultMessage());
            ra.addFlashAttribute("org.springframework.validation.BindingResult.movieForm", result);
            ra.addFlashAttribute("movieForm", form);
            return "redirect:/admin/movies";
        }

        try {
            cinema.saveMovie(id, form);
            ra.addFlashAttribute("success", "Đã lưu phim thành công.");
        } catch (Exception ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            ra.addFlashAttribute("movieForm", form);
        }
        return "redirect:/admin/movies";
    }

    @PostMapping("/movies/{id}/delete")
    public String deleteMovie(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        String guard = sessionUtil.require(session, ra, Role.ADMIN);
        if (guard != null) return guard;
        try {
            cinema.deleteMovie(id);
            ra.addFlashAttribute("success", "Đã xóa phim.");
        } catch (Exception ex) {
            ra.addFlashAttribute("error", "Không thể xóa phim đã có suất chiếu.");
        }
        return "redirect:/admin/movies";
    }

    @GetMapping("/showtimes")
    public String showtimes(HttpSession session, RedirectAttributes ra, Model model) {
        String guard = sessionUtil.require(session, ra, Role.ADMIN);
        if (guard != null) return guard;
        model.addAttribute("showtimes", cinema.allShowtimes());
        model.addAttribute("movies", cinema.movies(true));
        model.addAttribute("rooms", cinema.rooms());
        if (!model.containsAttribute("showtimeForm")) {
            model.addAttribute("showtimeForm", new ShowtimeForm());
        }
        return "admin/showtimes";
    }

    @PostMapping("/showtimes")
    public String createShowtime(@Valid @ModelAttribute("showtimeForm") ShowtimeForm form,
                                 BindingResult result,
                                 HttpSession session, RedirectAttributes ra) {
        String guard = sessionUtil.require(session, ra, Role.ADMIN);
        if (guard != null) return guard;

        if (result.hasErrors()) {
            ra.addFlashAttribute("error", result.getAllErrors().get(0).getDefaultMessage());
            ra.addFlashAttribute("org.springframework.validation.BindingResult.showtimeForm", result);
            ra.addFlashAttribute("showtimeForm", form);
            return "redirect:/admin/showtimes";
        }

        try {
            cinema.createShowtime(form.getMovieId(), form.getRoomId(), form.getStartTime(), form.getPrice());
            ra.addFlashAttribute("success", "Đã tạo suất chiếu thành công.");
        } catch (Exception ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            ra.addFlashAttribute("showtimeForm", form);
        }
        return "redirect:/admin/showtimes";
    }

    @PostMapping("/showtimes/{id}/delete")
    public String deleteShowtime(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        String guard = sessionUtil.require(session, ra, Role.ADMIN);
        if (guard != null) return guard;
        try {
            cinema.deleteShowtime(id);
            ra.addFlashAttribute("success", "Đã xóa suất chiếu.");
        } catch (Exception ex) {
            ra.addFlashAttribute("error", "Không thể xóa suất chiếu đã có vé.");
        }
        return "redirect:/admin/showtimes";
    }
}
