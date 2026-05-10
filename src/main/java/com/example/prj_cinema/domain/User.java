package com.example.prj_cinema.domain;

public record User(Long id, String username, String passwordHash, Role role, String fullName, String email, String phone) {
}
