package com.example.prj_cinema.controller;

import com.example.prj_cinema.service.CinemaService;
import com.example.prj_cinema.web.SessionUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    private final CinemaService cinema;
    private final SessionUtil sessionUtil;

    public HomeController(CinemaService cinema, SessionUtil sessionUtil) {
        this.cinema = cinema;
        this.sessionUtil = sessionUtil;
    }

    @GetMapping("/")
    public String home(Model model, HttpSession session) {
        model.addAttribute("auth", sessionUtil.user(session));
        model.addAttribute("movies", cinema.movies(true));
        model.addAttribute("showtimes", cinema.publicShowtimes());
        return "home";
    }
}
