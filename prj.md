yêu cầu 
1. xóa bong bóng validtion thay vào đó là message ở dưới ô input
2. sữa các lỗi giao diện sau cho t
![img.png](img.png)
thanh này nó bị co lại kìa dịch ra đều
![img_1.png](img_1.png)
đang nằm lệnh nhau, chưa cân đối thẳng hàng 
![img_3.png](img_3.png)
đang nằm lệnh nhau, chưa cân đối thẳng hàng 
![img_4.png](img_4.png)
đang nằm lệnh nhau, chưa cân đối thẳng hàng 

<!doctype html>
<html lang="vi" xmlns:th="http://www.thymeleaf.org">
<head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>Quản lý phim</title><style>
    :root{--bg:#eef3f8;--surface:#fff;--surface2:#f8fafc;--ink:#142033;--muted:#667085;--line:#d6deea;--brand:#00796b;--brand2:#005b52;--accent:#d97706;--danger:#b42318;--ok:#067647;--shadow:0 18px 45px rgba(20,32,51,.09)}
    *{box-sizing:border-box}body{margin:0;font-family:Inter,system-ui,-apple-system,BlinkMacSystemFont,"Segoe UI",sans-serif;color:var(--ink);background:radial-gradient(circle at top left,#d9f2ed 0,#eef3f8 34%,#f8fafc 100%);line-height:1.5}a{color:inherit;text-decoration:none}.topbar{position:sticky;top:0;z-index:5;background:rgba(11,18,32,.96);backdrop-filter:blur(10px);color:#fff;padding:14px 30px;display:flex;align-items:center;justify-content:space-between;gap:18px;box-shadow:0 8px 22px rgba(15,23,42,.18)}.brand{font-weight:900;font-size:21px;letter-spacing:0}.nav{display:flex;gap:10px;align-items:center;flex-wrap:wrap}.nav a,.link-button{color:#e7eef9;font-size:14px;border:1px solid rgba(255,255,255,.12);border-radius:999px;padding:7px 11px;background:rgba(255,255,255,.04)}.link-button{cursor:pointer;font:inherit}.nav a:hover,.link-button:hover{background:rgba(255,255,255,.12)}.wrap{width:min(1180px,calc(100% - 32px));margin:28px auto 52px}.hero{min-height:330px;background:linear-gradient(90deg,rgba(4,12,24,.82),rgba(4,12,24,.42)),url("https://images.unsplash.com/photo-1517604931442-7e0c8ed2963c?auto=format&fit=crop&w=1800&q=80") center/cover;color:#fff;display:grid;align-content:end;padding:48px 30px;box-shadow:inset 0 -80px 90px rgba(0,0,0,.25)}.hero h1{margin:0;font-size:clamp(36px,6vw,68px);letter-spacing:0}.hero p{max-width:720px;line-height:1.65;color:#e8eef7;font-size:17px}.grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(255px,1fr));gap:18px}.card,.panel{background:rgba(255,255,255,.94);border:1px solid var(--line);border-radius:8px;padding:19px;box-shadow:var(--shadow)}.movie-card{transition:transform .18s,box-shadow .18s}.movie-card:hover{transform:translateY(-3px);box-shadow:0 22px 55px rgba(20,32,51,.14)}.movie-card img{width:100%;aspect-ratio:16/10;object-fit:cover;border-radius:7px;background:#dbe2ee}.muted{color:var(--muted)}.pill{display:inline-flex;align-items:center;padding:5px 10px;border-radius:999px;background:#dff4ef;color:var(--brand2);font-size:12px;font-weight:800}.btn{border:0;border-radius:7px;background:linear-gradient(180deg,var(--brand),var(--brand2));color:#fff;padding:10px 15px;font-weight:800;cursor:pointer;display:inline-flex;align-items:center;justify-content:center;min-height:40px;box-shadow:0 9px 18px rgba(0,121,107,.20)}.btn:hover{filter:brightness(.96)}.btn.secondary{background:#e8edf5;color:var(--ink);box-shadow:none}.btn.danger{background:var(--danger)}.btn.warn{background:var(--accent)}button:disabled{opacity:.55;cursor:not-allowed}input,select,textarea{width:100%;padding:11px 12px;border:1px solid var(--line);border-radius:7px;font:inherit;background:#fff;outline:none}input:focus,select:focus,textarea:focus{border-color:var(--brand);box-shadow:0 0 0 3px rgba(0,121,107,.13)}label{font-size:13px;font-weight:800;color:#344054;display:grid;gap:6px}form.stack,.stack{display:grid;gap:14px}.row{display:flex;gap:12px;align-items:end;flex-wrap:wrap}.row>*{flex:1 1 190px}table{width:100%;border-collapse:separate;border-spacing:0;background:#fff;border:1px solid var(--line);border-radius:8px;overflow:hidden;box-shadow:var(--shadow)}th,td{padding:13px;border-bottom:1px solid var(--line);text-align:left;vertical-align:top}tr:last-child td{border-bottom:0}th{background:#eaf0f7;font-size:13px;color:#344054}tbody tr:hover{background:#f8fbfd}.alert{padding:12px 14px;border-radius:7px;margin-bottom:16px;border:1px solid;font-weight:700}.alert.error{color:#7a271a;background:#fff1f0;border-color:#fecdca}.alert.success{color:#05603a;background:#ecfdf3;border-color:#abefc6}.seat-grid{display:grid;grid-template-columns:repeat(auto-fill,minmax(58px,1fr));gap:10px;max-width:680px}.seat{cursor:pointer}.seat input{display:none}.seat span{display:grid;place-items:center;height:44px;border:1px solid var(--line);border-radius:7px;background:#fff;font-weight:900;box-shadow:0 5px 12px rgba(20,32,51,.06)}.seat input:checked+span{background:var(--brand);color:#fff;border-color:var(--brand)}.seat.booked{cursor:not-allowed}.seat.booked span{background:#d0d5dd;color:#667085;text-decoration:line-through;box-shadow:none}.stats{display:grid;grid-template-columns:repeat(auto-fit,minmax(190px,1fr));gap:16px}.stat strong{font-size:30px;display:block}.auth-box{max-width:480px;margin:52px auto}.auth-box .panel{padding:26px}h1,h2,h3{letter-spacing:0}h1{margin-top:0}@media(max-width:760px){.topbar{align-items:flex-start;flex-direction:column;padding:14px 18px}.wrap{width:min(100% - 20px,1180px);margin-top:18px}.hero{min-height:280px;padding:34px 20px}.table-scroll{overflow:auto}th,td{padding:10px;font-size:14px}.nav a,.link-button{padding:6px 9px}.card,.panel{padding:15px}}
</style></head>
<body><div class="topbar"><a class="brand" href="/admin">Quản trị Smart Cinema</a><div class="nav"><a href="/admin">Bảng điều khiển</a><a href="/admin/showtimes">Suất chiếu</a></div></div>
<main class="wrap">
    <div th:if="${error}" class="alert error" th:text="${error}"></div><div th:if="${success}" class="alert success" th:text="${success}"></div>
    <section class="panel"><h1>Thêm phim</h1>
        <form class="stack" method="post" action="/admin/movies">
            <div class="row"><label>Tên phim<input name="title" required minlength="2" maxlength="160"></label><label>Thể loại<select name="genreId" required><option th:each="g : ${genres}" th:value="${g.id()}" th:text="${g.name()}"></option></select></label><label>Thời lượng phút<input name="durationMinutes" type="number" min="30" max="300" required></label></div>
            <label>Poster URL<input name="posterUrl" type="url"></label><label>Mô tả<textarea name="description" rows="3" maxlength="1200"></textarea></label><label><input type="checkbox" name="active" value="true" checked> Đang chiếu</label>
            <button class="btn">Lưu phim</button>
        </form>
    </section>
    <h2>Danh sách phim</h2>
    <table><thead><tr><th>Phim</th><th>Thể loại</th><th>Thời lượng</th><th>Trạng thái</th><th>Sửa nhanh</th><th></th></tr></thead><tbody>
    <tr th:each="m : ${movies}">
        <form method="post" action="/admin/movies">
            <td><input type="hidden" name="id" th:value="${m.id()}"><input name="title" th:value="${m.title()}" required minlength="2" maxlength="160"></td>
            <td><select name="genreId"><option th:each="g : ${genres}" th:value="${g.id()}" th:text="${g.name()}" th:selected="${g.id() == m.genreId()}"></option></select></td>
            <td><input name="durationMinutes" type="number" min="30" max="300" th:value="${m.durationMinutes()}"></td>
            <td><label><input type="checkbox" name="active" value="true" th:checked="${m.active()}"> Đang chiếu</label></td>
            <td><input name="posterUrl" type="url" th:value="${m.posterUrl()}"><textarea name="description" maxlength="1200" th:text="${m.description()}"></textarea></td>
            <td><button class="btn">Lưu</button></td>
        </form>
        <td><form th:action="@{/admin/movies/{id}/delete(id=${m.id()})}" method="post"><button class="btn danger" onclick="return confirm('Bạn chắc chắn muốn xóa phim này?')">Xóa</button></form></td>
    </tr></tbody></table>
</main></body></html>


<!doctype html>
<html lang="vi" xmlns:th="http://www.thymeleaf.org">
<head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>Suất chiếu</title><style>
:root{--bg:#eef3f8;--surface:#fff;--surface2:#f8fafc;--ink:#142033;--muted:#667085;--line:#d6deea;--brand:#00796b;--brand2:#005b52;--accent:#d97706;--danger:#b42318;--ok:#067647;--shadow:0 18px 45px rgba(20,32,51,.09)}
*{box-sizing:border-box}body{margin:0;font-family:Inter,system-ui,-apple-system,BlinkMacSystemFont,"Segoe UI",sans-serif;color:var(--ink);background:radial-gradient(circle at top left,#d9f2ed 0,#eef3f8 34%,#f8fafc 100%);line-height:1.5}a{color:inherit;text-decoration:none}.topbar{position:sticky;top:0;z-index:5;background:rgba(11,18,32,.96);backdrop-filter:blur(10px);color:#fff;padding:14px 30px;display:flex;align-items:center;justify-content:space-between;gap:18px;box-shadow:0 8px 22px rgba(15,23,42,.18)}.brand{font-weight:900;font-size:21px;letter-spacing:0}.nav{display:flex;gap:10px;align-items:center;flex-wrap:wrap}.nav a,.link-button{color:#e7eef9;font-size:14px;border:1px solid rgba(255,255,255,.12);border-radius:999px;padding:7px 11px;background:rgba(255,255,255,.04)}.link-button{cursor:pointer;font:inherit}.nav a:hover,.link-button:hover{background:rgba(255,255,255,.12)}.wrap{width:min(1180px,calc(100% - 32px));margin:28px auto 52px}.hero{min-height:330px;background:linear-gradient(90deg,rgba(4,12,24,.82),rgba(4,12,24,.42)),url("https://images.unsplash.com/photo-1517604931442-7e0c8ed2963c?auto=format&fit=crop&w=1800&q=80") center/cover;color:#fff;display:grid;align-content:end;padding:48px 30px;box-shadow:inset 0 -80px 90px rgba(0,0,0,.25)}.hero h1{margin:0;font-size:clamp(36px,6vw,68px);letter-spacing:0}.hero p{max-width:720px;line-height:1.65;color:#e8eef7;font-size:17px}.grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(255px,1fr));gap:18px}.card,.panel{background:rgba(255,255,255,.94);border:1px solid var(--line);border-radius:8px;padding:19px;box-shadow:var(--shadow)}.movie-card{transition:transform .18s,box-shadow .18s}.movie-card:hover{transform:translateY(-3px);box-shadow:0 22px 55px rgba(20,32,51,.14)}.movie-card img{width:100%;aspect-ratio:16/10;object-fit:cover;border-radius:7px;background:#dbe2ee}.muted{color:var(--muted)}.pill{display:inline-flex;align-items:center;padding:5px 10px;border-radius:999px;background:#dff4ef;color:var(--brand2);font-size:12px;font-weight:800}.btn{border:0;border-radius:7px;background:linear-gradient(180deg,var(--brand),var(--brand2));color:#fff;padding:10px 15px;font-weight:800;cursor:pointer;display:inline-flex;align-items:center;justify-content:center;min-height:40px;box-shadow:0 9px 18px rgba(0,121,107,.20)}.btn:hover{filter:brightness(.96)}.btn.secondary{background:#e8edf5;color:var(--ink);box-shadow:none}.btn.danger{background:var(--danger)}.btn.warn{background:var(--accent)}button:disabled{opacity:.55;cursor:not-allowed}input,select,textarea{width:100%;padding:11px 12px;border:1px solid var(--line);border-radius:7px;font:inherit;background:#fff;outline:none}input:focus,select:focus,textarea:focus{border-color:var(--brand);box-shadow:0 0 0 3px rgba(0,121,107,.13)}label{font-size:13px;font-weight:800;color:#344054;display:grid;gap:6px}form.stack,.stack{display:grid;gap:14px}.row{display:flex;gap:12px;align-items:end;flex-wrap:wrap}.row>*{flex:1 1 190px}table{width:100%;border-collapse:separate;border-spacing:0;background:#fff;border:1px solid var(--line);border-radius:8px;overflow:hidden;box-shadow:var(--shadow)}th,td{padding:13px;border-bottom:1px solid var(--line);text-align:left;vertical-align:top}tr:last-child td{border-bottom:0}th{background:#eaf0f7;font-size:13px;color:#344054}tbody tr:hover{background:#f8fbfd}.alert{padding:12px 14px;border-radius:7px;margin-bottom:16px;border:1px solid;font-weight:700}.alert.error{color:#7a271a;background:#fff1f0;border-color:#fecdca}.alert.success{color:#05603a;background:#ecfdf3;border-color:#abefc6}.seat-grid{display:grid;grid-template-columns:repeat(auto-fill,minmax(58px,1fr));gap:10px;max-width:680px}.seat{cursor:pointer}.seat input{display:none}.seat span{display:grid;place-items:center;height:44px;border:1px solid var(--line);border-radius:7px;background:#fff;font-weight:900;box-shadow:0 5px 12px rgba(20,32,51,.06)}.seat input:checked+span{background:var(--brand);color:#fff;border-color:var(--brand)}.seat.booked{cursor:not-allowed}.seat.booked span{background:#d0d5dd;color:#667085;text-decoration:line-through;box-shadow:none}.stats{display:grid;grid-template-columns:repeat(auto-fit,minmax(190px,1fr));gap:16px}.stat strong{font-size:30px;display:block}.auth-box{max-width:480px;margin:52px auto}.auth-box .panel{padding:26px}h1,h2,h3{letter-spacing:0}h1{margin-top:0}@media(max-width:760px){.topbar{align-items:flex-start;flex-direction:column;padding:14px 18px}.wrap{width:min(100% - 20px,1180px);margin-top:18px}.hero{min-height:280px;padding:34px 20px}.table-scroll{overflow:auto}th,td{padding:10px;font-size:14px}.nav a,.link-button{padding:6px 9px}.card,.panel{padding:15px}}
</style></head>
<body><div class="topbar"><a class="brand" href="/admin">Quản trị Smart Cinema</a><div class="nav"><a href="/admin">Bảng điều khiển</a><a href="/admin/movies">Phim</a></div></div>
<main class="wrap">
    <div th:if="${error}" class="alert error" th:text="${error}"></div><div th:if="${success}" class="alert success" th:text="${success}"></div>
    <section class="panel"><h1>Tạo suất chiếu</h1>
        <form class="row" method="post" action="/admin/showtimes">
            <label>Phim<select name="movieId" required><option th:each="m : ${movies}" th:value="${m.id()}" th:text="${m.title()}"></option></select></label>
            <label>Phòng<select name="roomId" required><option th:each="r : ${rooms}" th:value="${r.id()}" th:text="${r.name()}"></option></select></label>
            <label>Bắt đầu<input name="startTime" type="datetime-local" required></label>
            <label>Giá vé<input name="price" type="number" min="1000" step="1000" value="90000" required></label>
            <button class="btn">Tạo</button>
        </form>
    </section>
    <h2>Danh sách suất chiếu</h2>
    <table><thead><tr><th>Phim</th><th>Phòng</th><th>Bắt đầu</th><th>Giá</th><th>Ghế</th><th></th></tr></thead><tbody>
    <tr th:each="s : ${showtimes}">
        <td th:text="${s.movieTitle()}"></td><td th:text="${s.roomName()}"></td><td th:text="${#temporals.format(s.startTime(), 'dd/MM/yyyy HH:mm')}"></td>
        <td th:text="${#numbers.formatDecimal(s.price(), 0, 'COMMA', 0, 'POINT')} + ' VND'"></td><td th:text="${s.bookedSeats()} + '/' + ${s.totalSeats()}"></td>
        <td><form th:action="@{/admin/showtimes/{id}/delete(id=${s.id()})}" method="post"><button class="btn danger" onclick="return confirm('Bạn chắc chắn muốn xóa suất chiếu này?')">Xóa</button></form></td>
    </tr></tbody></table>
</main></body></html>



<!doctype html>
<html lang="vi" xmlns:th="http://www.thymeleaf.org">
<head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>Đăng ký - Smart Cinema</title><style>
    :root{--bg:#eef3f8;--surface:#fff;--surface2:#f8fafc;--ink:#142033;--muted:#667085;--line:#d6deea;--brand:#00796b;--brand2:#005b52;--accent:#d97706;--danger:#b42318;--ok:#067647;--shadow:0 18px 45px rgba(20,32,51,.09)}
    *{box-sizing:border-box}body{margin:0;font-family:Inter,system-ui,-apple-system,BlinkMacSystemFont,"Segoe UI",sans-serif;color:var(--ink);background:radial-gradient(circle at top left,#d9f2ed 0,#eef3f8 34%,#f8fafc 100%);line-height:1.5}a{color:inherit;text-decoration:none}.topbar{position:sticky;top:0;z-index:5;background:rgba(11,18,32,.96);backdrop-filter:blur(10px);color:#fff;padding:14px 30px;display:flex;align-items:center;justify-content:space-between;gap:18px;box-shadow:0 8px 22px rgba(15,23,42,.18)}.brand{font-weight:900;font-size:21px;letter-spacing:0}.nav{display:flex;gap:10px;align-items:center;flex-wrap:wrap}.nav a,.link-button{color:#e7eef9;font-size:14px;border:1px solid rgba(255,255,255,.12);border-radius:999px;padding:7px 11px;background:rgba(255,255,255,.04)}.link-button{cursor:pointer;font:inherit}.nav a:hover,.link-button:hover{background:rgba(255,255,255,.12)}.wrap{width:min(1180px,calc(100% - 32px));margin:28px auto 52px}.panel{background:rgba(255,255,255,.94);border:1px solid var(--line);border-radius:8px;padding:26px;box-shadow:var(--shadow)}.btn{border:0;border-radius:7px;background:linear-gradient(180deg,var(--brand),var(--brand2));color:#fff;padding:10px 15px;font-weight:800;cursor:pointer;display:inline-flex;align-items:center;justify-content:center;min-height:40px;box-shadow:0 9px 18px rgba(0,121,107,.20);width:100%}.btn:hover{filter:brightness(.96)}input{width:100%;padding:11px 12px;border:1px solid var(--line);border-radius:7px;font:inherit;background:#fff;outline:none}input:focus{border-color:var(--brand);box-shadow:0 0 0 3px rgba(0,121,107,.13)}label{font-size:13px;font-weight:800;color:#344054;display:grid;gap:6px}.stack{display:grid;gap:14px}.auth-box{max-width:480px;margin:52px auto}.error-msg{color:var(--danger);font-size:12px;font-weight:bold;margin-top:2px}.alert.success{padding:12px 14px;border-radius:7px;margin-bottom:16px;border:1px solid #abefc6;background:#ecfdf3;color:#05603a;font-weight:700}.footer-link{text-align:center;margin-top:16px;font-size:14px;color:var(--muted)}.footer-link a{color:var(--brand);font-weight:700}
</style></head>
<body>
<div class="topbar"><a class="brand" href="/">Smart Cinema</a><div class="nav"><a href="/login">Đăng nhập</a></div></div>
<main class="wrap auth-box">
    <!-- Hiển thị thông báo thành công nếu có -->
    <div th:if="${success}" class="alert success" th:text="${success}"></div>

    <section class="panel">
        <h1 style="margin-top:0">Tạo tài khoản mới</h1>
        <p class="muted" style="margin-bottom:24px">Vui lòng điền đầy đủ thông tin để bắt đầu đặt vé.</p>

        <form class="stack" method="post" th:action="@{/register}" th:object="${registerRequest}" novalidate>
            <label>Tên đăng nhập
                <input th:field="*{username}" placeholder="Từ 4-50 ký tự">
                <div class="error-msg" th:if="${#fields.hasErrors('username')}" th:text="${#fields.errors('username')[0]}"></div>
            </label>

            <label>Mật khẩu
                <input type="password" th:field="*{password}" placeholder="Tối thiểu 6 ký tự">
                <div class="error-msg" th:if="${#fields.hasErrors('password')}" th:text="${#fields.errors('password')[0]}"></div>
            </label>

            <label>Họ tên
                <input th:field="*{fullName}" placeholder="Nhập tên của bạn">
                <div class="error-msg" th:if="${#fields.hasErrors('fullName')}" th:text="${#fields.errors('fullName')[0]}"></div>
            </label>

            <label>Email
                <input type="email" th:field="*{email}" placeholder="email@vi-du.com">
                <div class="error-msg" th:if="${#fields.hasErrors('email')}" th:text="${#fields.errors('email')[0]}"></div>
            </label>

            <label>Số điện thoại
                <input th:field="*{phone}" placeholder="Ví dụ: 0912345678">
                <div class="error-msg" th:if="${#fields.hasErrors('phone')}" th:text="${#fields.errors('phone')[0]}"></div>
            </label>

            <button class="btn">Đăng ký ngay</button>
        </form>

        <div class="footer-link">
            Đã có tài khoản? <a href="/login">Đăng nhập ngay</a>
        </div>
    </section>
</main>
</body>
</html>



<!doctype html>
<html lang="vi" xmlns:th="http://www.thymeleaf.org">
<head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>Đăng nhập - Smart Cinema</title><style>
    :root{--bg:#eef3f8;--surface:#fff;--surface2:#f8fafc;--ink:#142033;--muted:#667085;--line:#d6deea;--brand:#00796b;--brand2:#005b52;--accent:#d97706;--danger:#b42318;--ok:#067647;--shadow:0 18px 45px rgba(20,32,51,.09)}
    *{box-sizing:border-box}body{margin:0;font-family:Inter,system-ui,-apple-system,BlinkMacSystemFont,"Segoe UI",sans-serif;color:var(--ink);background:radial-gradient(circle at top left,#d9f2ed 0,#eef3f8 34%,#f8fafc 100%);line-height:1.5}a{color:inherit;text-decoration:none}.topbar{position:sticky;top:0;z-index:5;background:rgba(11,18,32,.96);backdrop-filter:blur(10px);color:#fff;padding:14px 30px;display:flex;align-items:center;justify-content:space-between;gap:18px;box-shadow:0 8px 22px rgba(15,23,42,.18)}.brand{font-weight:900;font-size:21px;letter-spacing:0}.nav{display:flex;gap:10px;align-items:center;flex-wrap:wrap}.nav a,.link-button{color:#e7eef9;font-size:14px;border:1px solid rgba(255,255,255,.12);border-radius:999px;padding:7px 11px;background:rgba(255,255,255,.04)}.link-button{cursor:pointer;font:inherit}.nav a:hover,.link-button:hover{background:rgba(255,255,255,.12)}.wrap{width:min(1180px,calc(100% - 32px));margin:28px auto 52px}.panel{background:rgba(255,255,255,.94);border:1px solid var(--line);border-radius:8px;padding:26px;box-shadow:var(--shadow)}.btn{border:0;border-radius:7px;background:linear-gradient(180deg,var(--brand),var(--brand2));color:#fff;padding:10px 15px;font-weight:800;cursor:pointer;display:inline-flex;align-items:center;justify-content:center;min-height:40px;box-shadow:0 9px 18px rgba(0,121,107,.20);width:100%}.btn:hover{filter:brightness(.96)}input{width:100%;padding:11px 12px;border:1px solid var(--line);border-radius:7px;font:inherit;background:#fff;outline:none}input:focus{border-color:var(--brand);box-shadow:0 0 0 3px rgba(0,121,107,.13)}label{font-size:13px;font-weight:800;color:#344054;display:grid;gap:6px}.stack{display:grid;gap:14px}.auth-box{max-width:480px;margin:52px auto}.error-msg{color:var(--danger);font-size:12px;font-weight:bold;margin-top:2px}.alert.error{padding:12px 14px;border-radius:7px;margin-bottom:16px;border:1px solid #fecdca;background:#fff1f0;color:#7a271a;font-weight:700}.alert.success{padding:12px 14px;border-radius:7px;margin-bottom:16px;border:1px solid #abefc6;background:#ecfdf3;color:#05603a;font-weight:700}.footer-link{text-align:center;margin-top:16px;font-size:14px;color:var(--muted)}.footer-link a{color:var(--brand);font-weight:700}
</style></head>
<body><div class="topbar"><a class="brand" href="/">Smart Cinema</a><div class="nav"><a href="/register">Đăng ký</a></div></div>
<main class="wrap auth-box">
    <div th:if="${error}" class="alert error" th:text="${error}"></div>
    <div th:if="${success}" class="alert success" th:text="${success}"></div>
    <section class="panel">
        <h1 style="margin-top:0">Đăng nhập</h1>
        <!-- novalidate: Xóa bong bóng mặc định -->
        <form class="stack" method="post" th:action="@{/login}" th:object="${loginRequest}" novalidate>
            <label>Tên đăng nhập
                <input th:field="*{username}" placeholder="Nhập tên đăng nhập" autofocus>
                <div class="error-msg" th:if="${#fields.hasErrors('username')}" th:text="${#fields.errors('username')[0]}"></div>
            </label>
            <label>Mật khẩu
                <input type="password" th:field="*{password}" placeholder="Nhập mật khẩu">
                <div class="error-msg" th:if="${#fields.hasErrors('password')}" th:text="${#fields.errors('password')[0]}"></div>
            </label>
            <button class="btn">Đăng nhập ngay</button>
        </form>
        <div class="footer-link">
            Chưa có tài khoản? <a href="/register">Đăng ký ngay</a>
        </div>
        <p class="muted" style="margin-top:24px; font-size:12px">Tài khoản mẫu: admin / staff / customer (123456)</p>
    </section>
</main></body></html>
