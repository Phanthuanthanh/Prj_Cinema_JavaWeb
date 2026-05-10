package com.example.prj_cinema.dto;

import com.example.prj_cinema.domain.Role;

public record AuthUser(Long id, String username, Role role, String fullName, String email, String phone) {
}
