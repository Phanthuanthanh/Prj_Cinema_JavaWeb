package com.example.prj_cinema.web;

import com.example.prj_cinema.domain.Role;
import com.example.prj_cinema.dto.AuthUser;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Component
public class SessionUtil {
    public static final String AUTH = "authUser";

    public AuthUser user(HttpSession session) {
        return (AuthUser) session.getAttribute(AUTH);
    }

    public String require(HttpSession session, RedirectAttributes ra, Role... roles) {
        AuthUser user = user(session);
        if (user == null) {
            ra.addFlashAttribute("error", "Vui lòng đăng nhập.");
            return "redirect:/login";
        }
        if (roles.length == 0) {
            return null;
        }
        for (Role role : roles) {
            if (user.role() == role) {
                return null;
            }
        }
        ra.addFlashAttribute("error", "Tài khoản không có quyền truy cập trang này.");
        return "redirect:/";
    }
}
