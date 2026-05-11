package com.example.prj_cinema.repository;

import com.example.prj_cinema.domain.Role;
import com.example.prj_cinema.domain.User;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class UserRepository {
    private final JdbcClient jdbc;

    public UserRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<User> findByUsername(String username) {
        return jdbc.sql("SELECT * FROM users WHERE username = :username")
                .param("username", username)
                .query((rs, rowNum) -> new User(
                        rs.getLong("id"),
                        rs.getString("username"),
                        rs.getString("password_hash"),
                        Role.valueOf(rs.getString("role")),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        rs.getString("phone")))
                .optional();
    }

    public Optional<User> findById(Long id) {
        return jdbc.sql("SELECT * FROM users WHERE id = :id")
                .param("id", id)
                .query((rs, rowNum) -> new User(
                        rs.getLong("id"),
                        rs.getString("username"),
                        rs.getString("password_hash"),
                        Role.valueOf(rs.getString("role")),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        rs.getString("phone")))
                .optional();
    }

    public void create(String username, String passwordHash, String fullName, String email, String phone) {
        jdbc.sql("""
                INSERT INTO users (username, password_hash, role, full_name, email, phone)
                VALUES (:username, :passwordHash, 'CUSTOMER', :fullName, :email, :phone)
                """)
                .param("username", username)
                .param("passwordHash", passwordHash)
                .param("fullName", fullName)
                .param("email", email)
                .param("phone", phone)
                .update();
    }

    public void updateProfile(Long id, String fullName, String email, String phone) {
        jdbc.sql("UPDATE users SET full_name = :fullName, email = :email, phone = :phone WHERE id = :id")
                .param("id", id)
                .param("fullName", fullName)
                .param("email", email)
                .param("phone", phone)
                .update();
    }

    public void updateProfile(Long id, String fullName, String email, String phone, String passwordHash) {
        jdbc.sql("UPDATE users SET full_name = :fullName, email = :email, phone = :phone, password_hash = :passwordHash WHERE id = :id")
                .param("id", id)
                .param("fullName", fullName)
                .param("email", email)
                .param("phone", phone)
                .param("passwordHash", passwordHash)
                .update();
    }
}
