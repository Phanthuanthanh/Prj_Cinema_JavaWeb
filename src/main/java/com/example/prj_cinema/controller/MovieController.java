package com.example.prj_cinema.controller;

import com.example.prj_cinema.service.CinemaService;
import com.example.prj_cinema.web.SessionUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class MovieController {
    private final CinemaService cinema;
    private final SessionUtil sessionUtil;
    private static final int PAGE_SIZE = 10;

    public MovieController(CinemaService cinema, SessionUtil sessionUtil) {
        this.cinema = cinema;
        this.sessionUtil = sessionUtil;
    }

    @GetMapping("/movies/{id}")
    public String movieDetails(@PathVariable Long id, @RequestParam(defaultValue = "1") int page, Model model, HttpSession session) {
        try {
            var movie = cinema.movie(id);
            var showtimes = cinema.showtimesByMovie(id, page, PAGE_SIZE);
            var totalShowtimes = cinema.countShowtimesByMovie(id);
            var totalPages = (int) Math.ceil((double) totalShowtimes / PAGE_SIZE);

            model.addAttribute("movie", movie);
            model.addAttribute("showtimes", showtimes);
            model.addAttribute("currentPage", page);
            model.addAttribute("totalPages", totalPages);
            model.addAttribute("totalShowtimes", totalShowtimes);

            return "movie-details";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "redirect:/";
        }
    }
}

