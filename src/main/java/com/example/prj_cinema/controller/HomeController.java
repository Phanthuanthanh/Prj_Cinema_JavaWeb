package com.example.prj_cinema.controller;

import com.example.prj_cinema.service.CinemaService;
import com.example.prj_cinema.web.SessionUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.stream.Collectors;

@Controller
public class HomeController {
    private final CinemaService cinema;
    private final SessionUtil sessionUtil;
    private static final int SHOWTIME_PAGE_SIZE = 6;

    public HomeController(CinemaService cinema, SessionUtil sessionUtil) {
        this.cinema = cinema;
        this.sessionUtil = sessionUtil;
    }

    @GetMapping("/")
    public String home(@RequestParam(defaultValue = "1") int showtimePage,
                       Model model, HttpSession session) {
        model.addAttribute("auth", sessionUtil.user(session));
        model.addAttribute("movies", cinema.movies(true));

        long totalShowtimes = cinema.countPublicShowtimes();
        int showtimeTotalPages = totalShowtimes == 0 ? 0 : (int) Math.ceil((double) totalShowtimes / SHOWTIME_PAGE_SIZE);
        int currentShowtimePage = normalizePage(showtimePage, showtimeTotalPages);
        var showtimes = cinema.publicShowtimes(currentShowtimePage, SHOWTIME_PAGE_SIZE);
        var allShowtimes = cinema.publicShowtimes();
        model.addAttribute("showtimes", showtimes);
        model.addAttribute("showtimeCurrentPage", currentShowtimePage);
        model.addAttribute("showtimeTotalPages", showtimeTotalPages);
        model.addAttribute("showtimeTotalItems", totalShowtimes);
        model.addAttribute("movieIdsWithShowtimes", allShowtimes.stream()
                .map(com.example.prj_cinema.domain.Showtime::movieId)
                .collect(Collectors.toSet()));
        return "home";
    }

    private int normalizePage(int requestedPage, int totalPages) {
        if (totalPages <= 0) {
            return 1;
        }
        return Math.max(1, Math.min(requestedPage, totalPages));
    }
}
