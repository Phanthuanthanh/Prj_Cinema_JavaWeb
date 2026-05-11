package com.example.prj_cinema.controller;

import com.example.prj_cinema.dto.AuthUser;
import com.example.prj_cinema.dto.LoginRequest;
import com.example.prj_cinema.dto.RegisterRequest;
import com.example.prj_cinema.dto.ProfileUpdateRequest;
import com.example.prj_cinema.service.AuthService;
import com.example.prj_cinema.web.SessionUtil;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {
    private final AuthService auth;
    private final SessionUtil sessionUtil;

    public AuthController(AuthService auth, SessionUtil sessionUtil) {
        this.auth = auth;
        this.sessionUtil = sessionUtil;
    }

    @GetMapping("/login")
    public String loginPage(Model model) {
        if (!model.containsAttribute("loginRequest")) {
            model.addAttribute("loginRequest", new LoginRequest());
        }
        return "auth/login";
    }

    @PostMapping("/login")
    public String login(@Valid @ModelAttribute("loginRequest") LoginRequest request,
                        BindingResult result, HttpSession session) {
        if (result.hasErrors()) {
            return "auth/login";
        }

        return auth.login(request.getUsername(), request.getPassword())
                .map(user -> {
                    session.setAttribute(SessionUtil.AUTH, user);
                    return switch (user.role()) {
                        case ADMIN -> "redirect:/admin";
                        case STAFF -> "redirect:/staff";
                        case CUSTOMER -> "redirect:/";
                    };
                })
                .orElseGet(() -> {
                    result.rejectValue("username", "auth.invalid", "Sai tên đăng nhập hoặc mật khẩu.");
                    result.rejectValue("password", "auth.invalid", "Sai tên đăng nhập hoặc mật khẩu.");
                    return "auth/login";
                });
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        if (!model.containsAttribute("registerRequest")) {
            model.addAttribute("registerRequest", new RegisterRequest());
        }
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registerRequest") RegisterRequest request,
                           BindingResult result, Model model, RedirectAttributes ra) {
        if (result.hasErrors()) {
            return "auth/register";
        }
        try {
            auth.register(request.getUsername(), request.getPassword(), request.getFullName(), request.getEmail(), request.getPhone());
            ra.addFlashAttribute("success", "Đăng ký thành công. Hãy đăng nhập.");
            return "redirect:/login";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return "auth/register";
        } catch (DataIntegrityViolationException ex) {
            model.addAttribute("error", "Tên đăng nhập hoặc email đã tồn tại.");
            return "auth/register";
        }
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    // --- PHẦN HỒ SƠ ĐÃ ĐƯỢC FIX TÊN BIẾN ĐỂ KHỚP VỚI HTML ---

    @GetMapping("/profile")
    public String profile(HttpSession session, RedirectAttributes ra, Model model) {
        String guard = sessionUtil.require(session, ra);
        if (guard != null) return guard;

        AuthUser user = sessionUtil.user(session);
        model.addAttribute("user", user);

        // Đổi profileRequest -> profileForm để khớp với th:object="${profileForm}"
        if (!model.containsAttribute("profileForm")) {
            ProfileUpdateRequest profileForm = new ProfileUpdateRequest();
            profileForm.setFullName(user.fullName());
            profileForm.setEmail(user.email());
            profileForm.setPhone(user.phone());
            model.addAttribute("profileForm", profileForm);
        }
        return "profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@Valid @ModelAttribute("profileForm") ProfileUpdateRequest request,
                                BindingResult result, HttpSession session, Model model, RedirectAttributes ra) {
        String guard = sessionUtil.require(session, ra);
        if (guard != null) return guard;

        AuthUser current = sessionUtil.user(session);
        if (result.hasErrors()) {
            model.addAttribute("user", current);
            return "profile";
        }

        try {
            auth.updateProfile(current.id(), request.getFullName(), request.getEmail(), request.getPhone(), request.getPassword());
            session.setAttribute(SessionUtil.AUTH, auth.refresh(current.id()));
            ra.addFlashAttribute("success", "Đã cập nhật hồ sơ thành công.");
            return "redirect:/profile";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("user", current);
            return "profile";
        }
    }
}