# HUONG DAN CHAY DU AN SMART CINEMA BOOKING SYSTEM

## 1. Gioi thieu du an

Du an la ung dung Java Web monolithic cho he thong dat ve rap chieu phim. Ung dung duoc xay dung bang Spring Boot, Spring MVC, Thymeleaf, JDBC va co co so du lieu quan he H2 file database de co the chay ngay tren may local.

Ten du an: Smart Cinema Booking System  
Kien truc: Monolithic 3 lop  
Mo hinh code: Controller - Service - Repository  
Database mac dinh: H2 file database  
Port mac dinh: `8081`

## 2. Yeu cau moi truong

Can cai san:

- Java JDK 17 tro len
- Windows PowerShell hoac terminal tuong duong
- Trinh duyet web
- Internet lan dau de Gradle tai dependency neu may chua co cache

Du an da co san Gradle Wrapper, khong bat buoc cai Gradle rieng.

## 3. Cach chay du an

Mo PowerShell tai thu muc du an:

```powershell
cd C:\Users\pc\Downloads\Prj_Cinema
```

Chay test de kiem tra project build duoc:

```powershell
.\gradlew.bat test
```

Chay ung dung:

```powershell
.\gradlew.bat bootRun
```

Sau khi thay log bao Tomcat started on port 8081, mo trinh duyet:

```text
http://localhost:8081
```

Neu port 8081 dang bi chiem, chay bang port khac, vi du 8081:

```powershell
.\gradlew.bat bootRun --args="--server.port=8081"
```

Sau do mo:

```text
http://localhost:8081
```

## 4. Tai khoan mau

Tat ca tai khoan mau co mat khau:

```text
123456
```

Danh sach tai khoan:

| Username | Role | Chuc nang |
| --- | --- | --- |
| `admin` | ADMIN | Quan ly phim, quan ly suat chieu, dashboard doanh thu |
| `staff` | STAFF | Tra cuu ma don, xac nhan/in ve tai quay |
| `customer` | CUSTOMER | Xem phim, dat ve, xem lich su, huy ve |

Nguoi dung moi dang ky tai `/register` se co role `CUSTOMER`.

## 5. Cac URL chinh

| URL | Mo ta |
| --- | --- |
| `/` | Trang chu, danh sach phim va suat chieu |
| `/login` | Dang nhap |
| `/register` | Dang ky tai khoan khach hang |
| `/profile` | Xem/cap nhat ho so ca nhan |
| `/history` | Lich su dat ve cua customer |
| `/staff` | Trang tra cuu ma don cua nhan vien |
| `/admin` | Dashboard admin |
| `/admin/movies` | Quan ly phim |
| `/admin/showtimes` | Quan ly suat chieu |
| `/h2-console` | Console database H2 |

## 6. Cau hinh database

Database dang dung H2 file, du lieu nam trong thu muc:

```text
data/
```

Cau hinh nam tai:

```text
src/main/resources/application.properties
```

Thong tin ket noi H2 console:

```text
JDBC URL: jdbc:h2:file:./data/cinema;MODE=MySQL;DATABASE_TO_LOWER=TRUE;AUTO_SERVER=TRUE
User Name: root
Password: 270606
```

Schema va seed data nam tai:

```text
src/main/resources/schema.sql
```

File nay tu dong tao bang va them du lieu mau khi ung dung start.

## 7. Reset du lieu ve ban dau

Dung server dang chay bang `Ctrl + C`, sau do xoa thu muc database:

```powershell
Remove-Item .\data -Recurse -Force
```

Chay lai:

```powershell
.\gradlew.bat bootRun
```

Ung dung se tao lai database va du lieu mau tu `schema.sql`.

## 8. Luong demo chuc nang theo SRS

### 8.1. Dang ky, dang nhap va phan quyen

1. Mo `/register`.
2. Tao tai khoan khach hang moi.
3. Dang nhap tai `/login`.
4. Tai khoan customer chi vao duoc trang dat ve va lich su, khong vao duoc `/admin`.
5. Tai khoan staff vao duoc `/staff`, khong vao duoc trang cau hinh admin.
6. Tai khoan admin vao duoc `/admin`, `/admin/movies`, `/admin/showtimes`.

Mat khau duoc bam bang BCrypt truoc khi luu database.

### 8.2. Admin quan ly phim

1. Dang nhap bang `admin / 123456`.
2. Vao `/admin/movies`.
3. Them phim moi: ten phim, the loai, thoi luong, poster, mo ta.
4. Sua nhanh phim trong bang danh sach.
5. Xoa phim neu phim chua co suat chieu lien quan.

### 8.3. Admin quan ly suat chieu

1. Vao `/admin/showtimes`.
2. Chon phim, phong, gio bat dau, gia ve.
3. Bam tao suat chieu.
4. He thong kiem tra xung dot phong:
   - Mot phong khong duoc co 2 phim trung thoi gian.
   - Sau khi phim ket thuc can them 15 phut don phong.

Vi du: phim dai 120 phut bat dau 08:00 thi suat moi cung phong chi hop le tu 10:15 tro di.

### 8.4. Customer dat ve

1. Dang nhap bang `customer / 123456`.
2. O trang chu, chon mot suat chieu.
3. Chon ghe con trong.
4. Bam xac nhan thanh toan.
5. He thong tao booking va tickets trong cung transaction.
6. Neu mot ghe da bi nguoi khac dat truoc, toan bo giao dich bi huy, khong luu rac du lieu.

### 8.5. Customer xem lich su

1. Vao `/history`.
2. He thong hien hoa don day du gom:
   - Ma don
   - Ten phim
   - Phong chieu
   - Gio chieu
   - Danh sach ghe
   - Tong tien
   - Trang thai

Du lieu duoc lay bang JOIN giua bookings, tickets, seats, showtimes, movies, rooms va users.

### 8.6. Customer huy ve

1. Vao `/history`.
2. Bam `Huy ve` voi hoa don dang `PAID`.
3. Neu con truoc gio chieu toi thieu 24 gio, he thong cho huy.
4. Booking chuyen sang `CANCELLED`.
5. Tickets chuyen sang `CANCELLED`.
6. Ghe duoc giai phong va co the dat lai o luong chon ghe.

### 8.7. Staff tra cuu ma don

1. Dang nhap bang `staff / 123456`.
2. Vao `/staff`.
3. Nhap ma don dang `CB...` lay tu lich su customer.
4. He thong hien thong tin ve de xac nhan thanh toan hoac in ve.

### 8.8. Admin xem bao cao

1. Dang nhap bang `admin / 123456`.
2. Vao `/admin`.
3. Dashboard hien:
   - Tong doanh thu
   - So ve da ban
   - Doanh thu theo thang
   - Top phim co doanh thu cao

Bao cao duoc tinh bang SQL `JOIN`, `GROUP BY`, `SUM`, khong tinh tong bang vong lap Java.

## 9. Cau truc thu muc quan trong

```text
src/main/java/com/example/prj_cinema
â”œâ”€â”€ controller    Xu ly request/response
â”œâ”€â”€ service       Xu ly nghiep vu va transaction
â”œâ”€â”€ repository    Truy van database bang JDBC
â”œâ”€â”€ domain        Lop/record bieu dien du lieu noi bo
â”œâ”€â”€ dto           Doi tuong truyen du lieu cho view/form
â””â”€â”€ web           Tien ich session/phan quyen

src/main/resources
â”œâ”€â”€ templates     Giao dien Thymeleaf
â”œâ”€â”€ static/css    CSS giao dien
â”œâ”€â”€ schema.sql    Tao bang va seed data
â””â”€â”€ application.properties
```

## 10. Cac yeu cau SRS da dap ung

| Ma | Noi dung | Trang thai |
| --- | --- | --- |
| CORE-01 | Dang ky, dang nhap, hash mat khau | Da lam |
| CORE-02 | Kiem soat truy cap theo role | Da lam |
| CORE-03 | Ho so ca nhan | Da lam |
| CORE-04 | CRUD phim cho admin | Da lam |
| CORE-05 | Quan ly suat chieu, chong trung phong | Da lam |
| CORE-06 | Dat ve va transaction booking/tickets | Da lam |
| CORE-07 | Lich su hoa don day du bang JOIN | Da lam |
| CORE-08 | An suat chieu qua gio, hien sold out | Da lam |
| CORE-09 | Huy ve va giai phong ghe | Da lam |
| Extension | Dashboard doanh thu, top phim | Da lam |

## 11. Ghi chu khi cham bai

- Day la ung dung monolithic, tat ca giao dien, nghiep vu va database access nam trong cung project.
- Controller khong truy van database truc tiep.
- Nghiep vu dat ve va huy ve nam trong service va co `@Transactional`.
- Password trong database khong luu plain text.
- Giao dien dung Thymeleaf server-side rendering.
- Du lieu phong, ghe, the loai duoc seed san trong database.

## 12. Lenh thuong dung

Build/test:

```powershell
.\gradlew.bat test
```

Chay app:

```powershell
.\gradlew.bat bootRun
```

Chay app port khac:

```powershell
.\gradlew.bat bootRun --args="--server.port=8081"
```

Reset database:

```powershell
Remove-Item .\data -Recurse -Force
```

Mo app:

```text
http://localhost:8081
```

