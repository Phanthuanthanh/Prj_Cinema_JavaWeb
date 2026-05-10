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
                        BindingResult result, HttpSession session, RedirectAttributes ra) {
        if (result.hasErrors()) {
            ra.addFlashAttribute("error", "Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu.");
            return "redirect:/login";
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
                    ra.addFlashAttribute("error", "Sai tên đăng nhập hoặc mật khẩu.");
                    return "redirect:/login";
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
                           BindingResult result, RedirectAttributes ra) {
        if (result.hasErrors()) {
            ra.addFlashAttribute("error", result.getAllErrors().get(0).getDefaultMessage());
            ra.addFlashAttribute("org.springframework.validation.BindingResult.registerRequest", result);
            ra.addFlashAttribute("registerRequest", request);
            return "redirect:/register";
        }
        try {
            auth.register(request.getUsername(), request.getPassword(), request.getFullName(), request.getEmail(), request.getPhone());
            ra.addFlashAttribute("success", "Đăng ký thành công. Hãy đăng nhập.");
            return "redirect:/login";
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            ra.addFlashAttribute("registerRequest", request);
            return "redirect:/register";
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "Tên đăng nhập hoặc email đã tồn tại.");
            ra.addFlashAttribute("registerRequest", request);
            return "redirect:/register";
        }
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    @GetMapping("/profile")
    public String profile(HttpSession session, RedirectAttributes ra, Model model) {
        String guard = sessionUtil.require(session, ra);
        if (guard != null) return guard;
        
        AuthUser user = sessionUtil.user(session);
        model.addAttribute("user", user);
        
        if (!model.containsAttribute("profileRequest")) {
            ProfileUpdateRequest profileRequest = new ProfileUpdateRequest();
            profileRequest.setFullName(user.fullName());
            profileRequest.setEmail(user.email());
            profileRequest.setPhone(user.phone());
            model.addAttribute("profileRequest", profileRequest);
        }
        
        return "profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@Valid @ModelAttribute("profileRequest") ProfileUpdateRequest request,
                                BindingResult result, HttpSession session, RedirectAttributes ra) {
        String guard = sessionUtil.require(session, ra);
        if (guard != null) return guard;
        
        AuthUser current = sessionUtil.user(session);
        if (result.hasErrors()) {
            ra.addFlashAttribute("error", result.getAllErrors().get(0).getDefaultMessage());
            ra.addFlashAttribute("org.springframework.validation.BindingResult.profileRequest", result);
            ra.addFlashAttribute("profileRequest", request);
            return "redirect:/profile";
        }
        
        try {
            auth.updateProfile(current.id(), request.getFullName(), request.getEmail(), request.getPhone());
            session.setAttribute(SessionUtil.AUTH, auth.refresh(current.id()));
            ra.addFlashAttribute("success", "Đã cập nhật hồ sơ.");
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            ra.addFlashAttribute("profileRequest", request);
        }
        return "redirect:/profile";
    }
}
