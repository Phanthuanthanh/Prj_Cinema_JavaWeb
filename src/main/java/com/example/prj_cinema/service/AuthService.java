package com.example.prj_cinema.service;

import com.example.prj_cinema.domain.User;
import com.example.prj_cinema.dto.AuthUser;
import com.example.prj_cinema.repository.UserRepository;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    private static final Pattern PHONE = Pattern.compile("^(|0[0-9]{9,10})$");

    public AuthService(UserRepository users) {
        this.users = users;
    }

    public Optional<AuthUser> login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return Optional.empty();
        }
        return users.findByUsername(username)
                .filter(user -> encoder.matches(password, user.passwordHash()))
                .map(this::authUser);
    }

    public void register(String username, String password, String fullName, String email, String phone) {
        validateAccount(username, password, fullName, email, phone);
        users.create(username, encoder.encode(password), fullName, email, phone);
    }

    public AuthUser refresh(Long id) {
        return users.findById(id).map(this::authUser).orElseThrow();
    }

    public void updateProfile(Long id, String fullName, String email, String phone, String password) {
        validateProfile(fullName, email, phone);
        if (password != null && !password.isBlank()) {
            if (password.length() < 6) {
                throw new IllegalArgumentException("Mật khẩu phải có ít nhất 6 ký tự.");
            }
            users.updateProfile(id, fullName, email, phone, encoder.encode(password));
        } else {
            users.updateProfile(id, fullName, email, phone);
        }
    }

    private void validateAccount(String username, String password, String fullName, String email, String phone) {
        if (username == null || !username.matches("^[A-Za-z0-9_]{4,30}$")) {
            throw new IllegalArgumentException("Tên đăng nhập phải dài 4-30 ký tự và chỉ gồm chữ, số hoặc dấu gạch dưới.");
        }
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Mật khẩu phải có ít nhất 6 ký tự.");
        }
        validateProfile(fullName, email, phone);
    }

    private void validateProfile(String fullName, String email, String phone) {
        if (fullName == null || fullName.isBlank() || fullName.trim().length() < 2) {
            throw new IllegalArgumentException("Họ tên không được để trống.");
        }
        if (email == null || !EMAIL.matcher(email.trim()).matches()) {
            throw new IllegalArgumentException("Email không hợp lệ.");
        }
        if (phone != null && !PHONE.matcher(phone.trim()).matches()) {
            throw new IllegalArgumentException("Số điện thoại phải bắt đầu bằng 0 và có 10-11 chữ số.");
        }
    }

    private AuthUser authUser(User user) {
        return new AuthUser(user.id(), user.username(), user.role(), user.fullName(), user.email(), user.phone());
    }
}
