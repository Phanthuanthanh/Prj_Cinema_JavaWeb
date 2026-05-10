package com.example.prj_cinema.controller;

import com.example.prj_cinema.domain.Role;
import com.example.prj_cinema.dto.AuthUser;
import com.example.prj_cinema.dto.BookingRequest;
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
public class BookingController {
    private final CinemaService cinema;
    private final SessionUtil sessionUtil;

    public BookingController(CinemaService cinema, SessionUtil sessionUtil) {
        this.cinema = cinema;
        this.sessionUtil = sessionUtil;
    }

    @GetMapping("/showtimes/{id}")
    public String seatMap(@PathVariable Long id, HttpSession session, RedirectAttributes ra, Model model) {
        String guard = sessionUtil.require(session, ra, Role.CUSTOMER);
        if (guard != null) return guard;
        model.addAttribute("showtime", cinema.showtime(id));
        model.addAttribute("seats", cinema.seatMap(id));
        if (!model.containsAttribute("bookingRequest")) {
            BookingRequest request = new BookingRequest();
            request.setShowtimeId(id);
            model.addAttribute("bookingRequest", request);
        }
        return "customer/booking";
    }

    @PostMapping("/bookings")
    public String book(@Valid @ModelAttribute("bookingRequest") BookingRequest request,
                       BindingResult result,
                       HttpSession session, RedirectAttributes ra) {
        String guard = sessionUtil.require(session, ra, Role.CUSTOMER);
        if (guard != null) return guard;

        if (result.hasErrors()) {
            ra.addFlashAttribute("error", result.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/showtimes/" + request.getShowtimeId();
        }

        AuthUser user = sessionUtil.user(session);
        try {
            String code = cinema.book(user.id(), request.getShowtimeId(), request.getSeatIds());
            ra.addFlashAttribute("success", "Đặt vé thành công. Mã đơn: " + code);
            return "redirect:/history";
        } catch (Exception ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            return "redirect:/showtimes/" + request.getShowtimeId();
        }
    }

    @GetMapping("/history")
    public String history(HttpSession session, RedirectAttributes ra, Model model) {
        String guard = sessionUtil.require(session, ra, Role.CUSTOMER);
        if (guard != null) return guard;
        model.addAttribute("bookings", cinema.history(sessionUtil.user(session).id()));
        return "customer/history";
    }

    @PostMapping("/bookings/{id}/cancel")
    public String cancel(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        String guard = sessionUtil.require(session, ra, Role.CUSTOMER);
        if (guard != null) return guard;
        try {
            cinema.cancel(sessionUtil.user(session).id(), id);
            ra.addFlashAttribute("success", "Đã hủy vé và giải phóng ghế.");
        } catch (Exception ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/history";
    }
}
