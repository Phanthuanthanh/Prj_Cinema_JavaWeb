package com.example.prj_cinema.controller;

import com.example.prj_cinema.domain.Role;
import com.example.prj_cinema.service.CinemaService;
import com.example.prj_cinema.web.SessionUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/staff")
public class StaffController {
    private final CinemaService cinema;
    private final SessionUtil sessionUtil;

    public StaffController(CinemaService cinema, SessionUtil sessionUtil) {
        this.cinema = cinema;
        this.sessionUtil = sessionUtil;
    }

    @GetMapping
    public String lookup(@RequestParam(required = false) String code, HttpSession session, RedirectAttributes ra, Model model) {
        String guard = sessionUtil.require(session, ra, Role.STAFF, Role.ADMIN);
        if (guard != null) return guard;
        if (code != null && !code.isBlank()) {
            model.addAttribute("booking", cinema.bookingByCode(code.trim()));
            model.addAttribute("searched", true);
        }
        return "staff/lookup";
    }
}
