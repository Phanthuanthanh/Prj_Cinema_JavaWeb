<!doctype html>
<html lang="vi" xmlns:th="http://www.thymeleaf.org">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Hồ sơ</title>
    <style>
        :root{--bg:#eef3f8;--surface:#fff;--surface2:#f8fafc;--ink:#142033;--muted:#667085;--line:#d6deea;--brand:#00796b;--brand2:#005b52;--accent:#d97706;--danger:#b42318;--ok:#067647;--shadow:0 18px 45px rgba(20,32,51,.09)}
        *{box-sizing:border-box}
        body{margin:0;font-family:Inter,system-ui,-apple-system,BlinkMacSystemFont,"Segoe UI",sans-serif;color:var(--ink);background:radial-gradient(circle at top left,#d9f2ed 0,#eef3f8 34%,#f8fafc 100%);line-height:1.5}
        a{color:inherit;text-decoration:none}
        .topbar{position:sticky;top:0;z-index:5;background:rgba(11,18,32,.96);backdrop-filter:blur(10px);color:#fff;padding:14px 30px;display:flex;align-items:center;justify-content:space-between;gap:18px;box-shadow:0 8px 22px rgba(15,23,42,.18)}
        .brand{font-weight:900;font-size:21px}
        .nav{display:flex;gap:10px;align-items:center;flex-wrap:wrap}
        .nav a,.link-button{color:#e7eef9;font-size:14px;border:1px solid rgba(255,255,255,.12);border-radius:999px;padding:7px 11px;background:rgba(255,255,255,.04)}
        .nav a.active{background:var(--brand);border-color:var(--brand);color:#fff}
        .wrap{width:min(1180px,calc(100% - 32px));margin:28px auto 52px}
        .panel{background:rgba(255,255,255,.94);border:1px solid var(--line);border-radius:8px;padding:19px;box-shadow:var(--shadow)}

        /* Form grid: keeps inputs the same width and aligned */
        .row{display:grid;grid-template-columns:repeat(auto-fit,minmax(220px,1fr));gap:12px;align-items:start}
        label{display:block;font-size:13px;font-weight:800;color:#344054;margin:0}
        input,select,textarea{width:100%;padding:11px 12px;border:1px solid var(--line);border-radius:7px;font:inherit;background:#fff;outline:none;min-height:40px}
        input:focus,select:focus,textarea:focus{border-color:var(--brand);box-shadow:0 0 0 3px rgba(0,121,107,.13)}
        .error-msg{color:var(--danger);font-size:12px;font-weight:700;margin-top:6px;display:block}
        .btn{border:0;border-radius:7px;background:linear-gradient(180deg,var(--brand),var(--brand2));color:#fff;padding:10px 15px;font-weight:800;cursor:pointer;display:inline-flex;align-items:center;justify-content:center;min-height:40px;box-shadow:0 9px 18px rgba(0,121,107,.20)}
        .row .btn{grid-column:1 / -1;justify-self:start;min-width:240px;width:100%}
        .btn.danger{background:var(--danger)}

        table{width:100%;border-collapse:separate;border-spacing:0;background:#fff;border:1px solid var(--line);border-radius:8px;overflow:hidden;box-shadow:var(--shadow)}
        th,td{padding:13px;border-bottom:1px solid var(--line);text-align:left;vertical-align:top}
        th{background:#eaf0f7;font-size:13px;color:#344054}
        tbody tr:hover{background:#f8fbfd}
        .pagination{display:flex;gap:8px;justify-content:center;margin:24px 0;flex-wrap:wrap}.pagination a,.pagination span{padding:8px 12px;border:1px solid var(--line);border-radius:6px;background:#fff;color:var(--ink);text-align:center;min-width:40px;font-weight:600}.pagination a:hover{background:#dff4ef;border-color:var(--brand);color:var(--brand)}.pagination .active{background:var(--brand);color:#fff;border-color:var(--brand)}.pagination .disabled{opacity:.5;cursor:not-allowed;background:#f0f0f0}

        @media(max-width:760px){.topbar{align-items:flex-start;flex-direction:column;padding:14px 18px}.wrap{width:min(100% - 20px,1180px);margin-top:18px}.panel{padding:15px}}
    </style>
</head>
<body>
<div class="topbar">
    <a class="brand" href="/admin">Quản trị Smart Cinema</a>
    <div class="nav">
        <!-- "Trang chủ" link removed as requested -->
        <a href="/admin">Báo cáo thống kê</a>
        <a href="/admin/movies">Phim</a>
        <a href="/admin/showtimes">Suất chiếu</a>
        <a href="/profile" class="active">Hồ sơ</a>
        <form action="/logout" method="post">
            <button class="link-button">Đăng xuất</button>
        </form>
    </div>
</div>
<main class="wrap">
    <div th:if="${success}" class="alert success" th:text="${success}"></div>
    <section class="panel">
        <h1>Thông tin hồ sơ</h1>
        <form class="row" method="post" th:action="@{/profile}" th:object="${profileForm}" novalidate>
            <label>Tên
                <input th:field="*{name}" type="text" required>
                <span class="error-msg" th:if="${#fields.hasErrors('name')}" th:errors="*{name}"></span>
            </label>
            <label>Email
                <input th:field="*{email}" type="email" required>
                <span class="error-msg" th:if="${#fields.hasErrors('email')}" th:errors="*{email}"></span>
            </label>
            <label>Mật khẩu mới (để trống nếu không đổi)
                <input th:field="*{newPassword}" type="password">
                <span class="error-msg" th:if="${#fields.hasErrors('newPassword')}" th:errors="*{newPassword}"></span>
            </label>
            <label>Xác nhận mật khẩu mới
                <input th:field="*{confirmPassword}" type="password">
                <span class="error-msg" th:if="${#fields.hasErrors('confirmPassword')}" th:errors="*{confirmPassword}"></span>
            </label>
            <button class="btn">Cập nhật</button>
        </form>
    </section>
</main>
</body>
</html>