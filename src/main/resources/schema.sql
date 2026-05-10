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
UPDATE showtimes SET start_time = DATEADD('DAY', 3, DATEADD('HOUR', 19, CURRENT_DATE))
WHERE movie_id = (SELECT id FROM movies WHERE title = 'Tín Hiệu Nửa Đêm') AND room_id = (SELECT id FROM rooms WHERE name = 'Phòng 1');
UPDATE showtimes SET start_time = DATEADD('DAY', 4, DATEADD('HOUR', 20, CURRENT_DATE))
WHERE movie_id = (SELECT id FROM movies WHERE title = 'Mùa Hè Sài Gòn') AND room_id = (SELECT id FROM rooms WHERE name = 'Phòng 2');
