package com.example.prj_cinema.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class MovieForm {
    @NotBlank(message = "Tên phim không được để trống")
    @Size(max = 255, message = "Tên phim không quá 255 ký tự")
    private String title;

    @NotNull(message = "Vui lòng chọn thể loại phim")
    private Long genreId;

    @NotNull(message = "Thời lượng phim không được để trống")
    @Min(value = 30, message = "Thời lượng phim phải từ 30 đến 300 phút")
    @Max(value = 300, message = "Thời lượng phim phải từ 30 đến 300 phút")
    private Integer durationMinutes;

    @NotBlank(message = "Mô tả phim không được để trống")
    private String description;

    @NotBlank(message = "URL poster không được để trống")
    private String posterUrl;

    private boolean active = true;

    // Getters and Setters
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public Long getGenreId() { return genreId; }
    public void setGenreId(Long genreId) { this.genreId = genreId; }

    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getPosterUrl() { return posterUrl; }
    public void setPosterUrl(String posterUrl) { this.posterUrl = posterUrl; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
