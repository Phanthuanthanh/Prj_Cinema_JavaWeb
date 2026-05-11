CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(80) NOT NULL UNIQUE,
    password_hash VARCHAR(120) NOT NULL,
    role VARCHAR(20) NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(120) NOT NULL,
    phone VARCHAR(30),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS genres (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(80) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS rooms (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(80) NOT NULL UNIQUE,
    seat_rows INT NOT NULL,
    seat_cols INT NOT NULL
);

CREATE TABLE IF NOT EXISTS seats (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    room_id BIGINT NOT NULL,
    seat_name VARCHAR(10) NOT NULL,
    FOREIGN KEY (room_id) REFERENCES rooms(id),
    UNIQUE (room_id, seat_name)
);

CREATE TABLE IF NOT EXISTS movies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(160) NOT NULL,
    genre_id BIGINT NOT NULL,
    duration_minutes INT NOT NULL,
    description VARCHAR(1200),
    poster_url VARCHAR(500),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    FOREIGN KEY (genre_id) REFERENCES genres(id)
);

CREATE TABLE IF NOT EXISTS showtimes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    movie_id BIGINT NOT NULL,
    room_id BIGINT NOT NULL,
    start_time TIMESTAMP NOT NULL,
    price DECIMAL(12,2) NOT NULL,
    FOREIGN KEY (movie_id) REFERENCES movies(id),
    FOREIGN KEY (room_id) REFERENCES rooms(id)
);

CREATE TABLE IF NOT EXISTS bookings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(30) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    showtime_id BIGINT NOT NULL,
    total_amount DECIMAL(12,2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (showtime_id) REFERENCES showtimes(id)
);

CREATE TABLE IF NOT EXISTS tickets (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id BIGINT NOT NULL,
    showtime_id BIGINT NOT NULL,
    seat_id BIGINT NOT NULL,
    price DECIMAL(12,2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    active_lock BIGINT,
    FOREIGN KEY (booking_id) REFERENCES bookings(id),
    FOREIGN KEY (showtime_id) REFERENCES showtimes(id),
    FOREIGN KEY (seat_id) REFERENCES seats(id),
    UNIQUE (showtime_id, seat_id, active_lock)
);

ALTER TABLE tickets ADD COLUMN IF NOT EXISTS active_lock BIGINT;
UPDATE tickets SET active_lock = seat_id WHERE status = 'ACTIVE' AND active_lock IS NULL;

INSERT INTO genres (name)
SELECT * FROM (SELECT 'Hành động') x WHERE NOT EXISTS (SELECT 1 FROM genres WHERE name = 'Hành động');
INSERT INTO genres (name)
SELECT * FROM (SELECT 'Tâm lý') x WHERE NOT EXISTS (SELECT 1 FROM genres WHERE name = 'Tâm lý');
INSERT INTO genres (name)
SELECT * FROM (SELECT 'Hoạt hình') x WHERE NOT EXISTS (SELECT 1 FROM genres WHERE name = 'Hoạt hình');
INSERT INTO genres (name)
SELECT * FROM (SELECT 'Khoa học viễn tưởng') x WHERE NOT EXISTS (SELECT 1 FROM genres WHERE name = 'Khoa học viễn tưởng');

INSERT INTO rooms (name, seat_rows, seat_cols)
SELECT * FROM (SELECT 'Phòng 1', 5, 8) x WHERE NOT EXISTS (SELECT 1 FROM rooms WHERE name = 'Phòng 1');
INSERT INTO rooms (name, seat_rows, seat_cols)
SELECT * FROM (SELECT 'Phòng 2', 6, 8) x WHERE NOT EXISTS (SELECT 1 FROM rooms WHERE name = 'Phòng 2');
INSERT INTO rooms (name, seat_rows, seat_cols)
SELECT * FROM (SELECT 'Phòng VIP', 4, 6) x WHERE NOT EXISTS (SELECT 1 FROM rooms WHERE name = 'Phòng VIP');

INSERT INTO seats (room_id, seat_name)
SELECT r.id, CONCAT(CHAR(64 + row_num), col_num)
FROM rooms r
JOIN (
    SELECT 1 row_num UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4 UNION ALL SELECT 5 UNION ALL SELECT 6
) rows ON rows.row_num <= r.seat_rows
JOIN (
    SELECT 1 col_num UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4 UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8
) cols ON cols.col_num <= r.seat_cols
WHERE NOT EXISTS (
    SELECT 1 FROM seats s WHERE s.room_id = r.id AND s.seat_name = CONCAT(CHAR(64 + row_num), col_num)
);

INSERT INTO users (username, password_hash, role, full_name, email, phone)
SELECT * FROM (SELECT 'admin', '{bcrypt}$2a$10$YMh6N5ToDQbJGCZmJJzaxuCtn.nDpMJbVoad85SDxeZbcp2L7FUIy', 'ADMIN', 'Cinema Admin', 'admin@cinema.local', '0900000001') x
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin');
INSERT INTO users (username, password_hash, role, full_name, email, phone)
SELECT * FROM (SELECT 'staff', '{bcrypt}$2a$10$YMh6N5ToDQbJGCZmJJzaxuCtn.nDpMJbVoad85SDxeZbcp2L7FUIy', 'STAFF', 'Nhân viên quầy vé', 'staff@cinema.local', '0900000002') x
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'staff');
INSERT INTO users (username, password_hash, role, full_name, email, phone)
SELECT * FROM (SELECT 'customer', '{bcrypt}$2a$10$YMh6N5ToDQbJGCZmJJzaxuCtn.nDpMJbVoad85SDxeZbcp2L7FUIy', 'CUSTOMER', 'Khách hàng mẫu', 'customer@cinema.local', '0900000003') x
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'customer');
UPDATE users SET password_hash = '{bcrypt}$2a$10$YMh6N5ToDQbJGCZmJJzaxuCtn.nDpMJbVoad85SDxeZbcp2L7FUIy'
WHERE username IN ('admin', 'staff', 'customer');

INSERT INTO movies (title, genre_id, duration_minutes, description, poster_url, active)
SELECT 'Tín Hiệu Nửa Đêm', g.id, 118, 'Một bộ phim khoa học viễn tưởng căng thẳng về đội cứu hộ lần theo tín hiệu bí ẩn ngoài không gian.', 'https://images.unsplash.com/photo-1440404653325-ab127d49abc1?auto=format&fit=crop&w=900&q=80', TRUE
FROM genres g WHERE g.name = 'Khoa học viễn tưởng' AND NOT EXISTS (SELECT 1 FROM movies WHERE title = 'Tín Hiệu Nửa Đêm');
INSERT INTO movies (title, genre_id, duration_minutes, description, poster_url, active)
SELECT 'Mùa Hè Sài Gòn', g.id, 102, 'Câu chuyện tâm lý ấm áp về tình bạn, hoài bão và cơ hội làm lại giữa thành phố.', 'https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?auto=format&fit=crop&w=900&q=80', TRUE
FROM genres g WHERE g.name = 'Tâm lý' AND NOT EXISTS (SELECT 1 FROM movies WHERE title = 'Mùa Hè Sài Gòn');

INSERT INTO movies (title, genre_id, duration_minutes, description, poster_url, active)
SELECT 'Bóng Tối Thành Phố', g.id, 124, 'Một cảnh sát chìm lần theo mạng lưới tội phạm ẩn sau ánh đèn đô thị.', 'https://images.unsplash.com/photo-1478720568477-152d9b164e26?auto=format&fit=crop&w=900&q=80', TRUE
FROM genres g WHERE g.name = 'Hành động' AND NOT EXISTS (SELECT 1 FROM movies WHERE title = 'Bóng Tối Thành Phố');
INSERT INTO movies (title, genre_id, duration_minutes, description, poster_url, active)
SELECT 'Người Giữ Ký Ức', g.id, 111, 'Hành trình chữa lành của một người đàn ông đi tìm lại quá khứ đã bị lãng quên.', 'https://images.unsplash.com/photo-1517604931442-7e0c8ed2963c?auto=format&fit=crop&w=900&q=80', TRUE
FROM genres g WHERE g.name = 'Tâm lý' AND NOT EXISTS (SELECT 1 FROM movies WHERE title = 'Người Giữ Ký Ức');
INSERT INTO movies (title, genre_id, duration_minutes, description, poster_url, active)
SELECT 'Mèo Máy Phiêu Lưu', g.id, 96, 'Một chú mèo máy tinh nghịch cùng nhóm bạn nhỏ khám phá thế giới kỳ thú.', 'https://images.unsplash.com/photo-1514525253161-7a46d19cd819?auto=format&fit=crop&w=900&q=80', TRUE
FROM genres g WHERE g.name = 'Hoạt hình' AND NOT EXISTS (SELECT 1 FROM movies WHERE title = 'Mèo Máy Phiêu Lưu');
INSERT INTO movies (title, genre_id, duration_minutes, description, poster_url, active)
SELECT 'Thành Phố Tương Lai', g.id, 129, 'Khi công nghệ vượt ngoài tầm kiểm soát, một kỹ sư phải cứu lấy toàn bộ thành phố.', 'https://images.unsplash.com/photo-1464787958924-3f9e0e9c3d5f?auto=format&fit=crop&w=900&q=80', TRUE
FROM genres g WHERE g.name = 'Khoa học viễn tưởng' AND NOT EXISTS (SELECT 1 FROM movies WHERE title = 'Thành Phố Tương Lai');
INSERT INTO movies (title, genre_id, duration_minutes, description, poster_url, active)
SELECT 'Cuộc Đua Cuối Cùng', g.id, 118, 'Một tay đua đường phố buộc phải tham gia trận đấu sinh tử để cứu em trai.', 'https://images.unsplash.com/photo-1503376780353-7e6692767b70?auto=format&fit=crop&w=900&q=80', TRUE
FROM genres g WHERE g.name = 'Hành động' AND NOT EXISTS (SELECT 1 FROM movies WHERE title = 'Cuộc Đua Cuối Cùng');
INSERT INTO movies (title, genre_id, duration_minutes, description, poster_url, active)
SELECT 'Nhật Ký Mùa Mưa', g.id, 104, 'Những lá thư cũ mở ra câu chuyện tình yêu dang dở giữa hai người trẻ.', 'https://images.unsplash.com/photo-1501386761578-eac5c94b800a?auto=format&fit=crop&w=900&q=80', TRUE
FROM genres g WHERE g.name = 'Tâm lý' AND NOT EXISTS (SELECT 1 FROM movies WHERE title = 'Nhật Ký Mùa Mưa');
INSERT INTO movies (title, genre_id, duration_minutes, description, poster_url, active)
SELECT 'Vương Quốc Màu Nắng', g.id, 88, 'Một cuộc hành trình hoạt hình rực rỡ nơi ánh sáng có thể biến mọi ước mơ thành hiện thực.', 'https://images.unsplash.com/photo-1524985069026-dd778a71c7b4?auto=format&fit=crop&w=900&q=80', TRUE
FROM genres g WHERE g.name = 'Hoạt hình' AND NOT EXISTS (SELECT 1 FROM movies WHERE title = 'Vương Quốc Màu Nắng');
INSERT INTO movies (title, genre_id, duration_minutes, description, poster_url, active)
SELECT 'Quỹ Đạo Bí Ẩn', g.id, 121, 'Một nhóm nhà khoa học phát hiện dấu hiệu sống trên một vệ tinh bị bỏ quên.', 'https://images.unsplash.com/photo-1446776811953-b23d57bd21aa?auto=format&fit=crop&w=900&q=80', TRUE
FROM genres g WHERE g.name = 'Khoa học viễn tưởng' AND NOT EXISTS (SELECT 1 FROM movies WHERE title = 'Quỹ Đạo Bí Ẩn');
INSERT INTO movies (title, genre_id, duration_minutes, description, poster_url, active)
SELECT 'Ngọn Lửa Công Lý', g.id, 113, 'Một nhóm đặc nhiệm truy quét đường dây buôn lậu trong thành phố cảng.', 'https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?auto=format&fit=crop&w=900&q=80', TRUE
FROM genres g WHERE g.name = 'Hành động' AND NOT EXISTS (SELECT 1 FROM movies WHERE title = 'Ngọn Lửa Công Lý');
INSERT INTO movies (title, genre_id, duration_minutes, description, poster_url, active)
SELECT 'Khoảng Lặng Sau Mưa', g.id, 107, 'Một gia đình học cách tha thứ sau biến cố lớn làm thay đổi mọi thứ.', 'https://images.unsplash.com/photo-1517604931442-7e0c8ed2963c?auto=format&fit=crop&w=900&q=80', TRUE
FROM genres g WHERE g.name = 'Tâm lý' AND NOT EXISTS (SELECT 1 FROM movies WHERE title = 'Khoảng Lặng Sau Mưa');

INSERT INTO showtimes (movie_id, room_id, start_time, price)
SELECT m.id, r.id, DATEADD('DAY', 3, DATEADD('HOUR', 19, CURRENT_DATE)), 90000
FROM movies m, rooms r
WHERE m.title = 'Tín Hiệu Nửa Đêm' AND r.name = 'Phòng 1'
  AND NOT EXISTS (SELECT 1 FROM showtimes s WHERE s.movie_id = m.id AND s.room_id = r.id);
INSERT INTO showtimes (movie_id, room_id, start_time, price)
SELECT m.id, r.id, DATEADD('DAY', 4, DATEADD('HOUR', 20, CURRENT_DATE)), 85000
FROM movies m, rooms r
WHERE m.title = 'Mùa Hè Sài Gòn' AND r.name = 'Phòng 2'
  AND NOT EXISTS (SELECT 1 FROM showtimes s WHERE s.movie_id = m.id AND s.room_id = r.id);
INSERT INTO showtimes (movie_id, room_id, start_time, price)
SELECT m.id, r.id, DATEADD('DAY', 2, DATEADD('HOUR', 18, CURRENT_DATE)), 95000
FROM movies m, rooms r
WHERE m.title = 'Bóng Tối Thành Phố' AND r.name = 'Phòng 1'
  AND NOT EXISTS (SELECT 1 FROM showtimes s WHERE s.movie_id = m.id AND s.room_id = r.id);
INSERT INTO showtimes (movie_id, room_id, start_time, price)
SELECT m.id, r.id, DATEADD('DAY', 5, DATEADD('HOUR', 19, CURRENT_DATE)), 82000
FROM movies m, rooms r
WHERE m.title = 'Người Giữ Ký Ức' AND r.name = 'Phòng 2'
  AND NOT EXISTS (SELECT 1 FROM showtimes s WHERE s.movie_id = m.id AND s.room_id = r.id);
INSERT INTO showtimes (movie_id, room_id, start_time, price)
SELECT m.id, r.id, DATEADD('DAY', 2, DATEADD('HOUR', 20, CURRENT_DATE)), 78000
FROM movies m, rooms r
WHERE m.title = 'Mèo Máy Phiêu Lưu' AND r.name = 'Phòng VIP'
  AND NOT EXISTS (SELECT 1 FROM showtimes s WHERE s.movie_id = m.id AND s.room_id = r.id);
INSERT INTO showtimes (movie_id, room_id, start_time, price)
SELECT m.id, r.id, DATEADD('DAY', 6, DATEADD('HOUR', 18, CURRENT_DATE)), 98000
FROM movies m, rooms r
WHERE m.title = 'Thành Phố Tương Lai' AND r.name = 'Phòng 1'
  AND NOT EXISTS (SELECT 1 FROM showtimes s WHERE s.movie_id = m.id AND s.room_id = r.id);
INSERT INTO showtimes (movie_id, room_id, start_time, price)
SELECT m.id, r.id, DATEADD('DAY', 3, DATEADD('HOUR', 21, CURRENT_DATE)), 90000
FROM movies m, rooms r
WHERE m.title = 'Cuộc Đua Cuối Cùng' AND r.name = 'Phòng 2'
  AND NOT EXISTS (SELECT 1 FROM showtimes s WHERE s.movie_id = m.id AND s.room_id = r.id);
INSERT INTO showtimes (movie_id, room_id, start_time, price)
SELECT m.id, r.id, DATEADD('DAY', 7, DATEADD('HOUR', 19, CURRENT_DATE)), 85000
FROM movies m, rooms r
WHERE m.title = 'Nhật Ký Mùa Mưa' AND r.name = 'Phòng VIP'
  AND NOT EXISTS (SELECT 1 FROM showtimes s WHERE s.movie_id = m.id AND s.room_id = r.id);
INSERT INTO showtimes (movie_id, room_id, start_time, price)
SELECT m.id, r.id, DATEADD('DAY', 4, DATEADD('HOUR', 18, CURRENT_DATE)), 76000
FROM movies m, rooms r
WHERE m.title = 'Vương Quốc Màu Nắng' AND r.name = 'Phòng 1'
  AND NOT EXISTS (SELECT 1 FROM showtimes s WHERE s.movie_id = m.id AND s.room_id = r.id);
INSERT INTO showtimes (movie_id, room_id, start_time, price)
SELECT m.id, r.id, DATEADD('DAY', 8, DATEADD('HOUR', 20, CURRENT_DATE)), 92000
FROM movies m, rooms r
WHERE m.title = 'Quỹ Đạo Bí Ẩn' AND r.name = 'Phòng 2'
  AND NOT EXISTS (SELECT 1 FROM showtimes s WHERE s.movie_id = m.id AND s.room_id = r.id);
INSERT INTO showtimes (movie_id, room_id, start_time, price)
SELECT m.id, r.id, DATEADD('DAY', 5, DATEADD('HOUR', 18, CURRENT_DATE)), 94000
FROM movies m, rooms r
WHERE m.title = 'Ngọn Lửa Công Lý' AND r.name = 'Phòng VIP'
  AND NOT EXISTS (SELECT 1 FROM showtimes s WHERE s.movie_id = m.id AND s.room_id = r.id);
INSERT INTO showtimes (movie_id, room_id, start_time, price)
SELECT m.id, r.id, DATEADD('DAY', 9, DATEADD('HOUR', 19, CURRENT_DATE)), 87000
FROM movies m, rooms r
WHERE m.title = 'Khoảng Lặng Sau Mưa' AND r.name = 'Phòng 1'
  AND NOT EXISTS (SELECT 1 FROM showtimes s WHERE s.movie_id = m.id AND s.room_id = r.id);
