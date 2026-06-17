# Bài tập 2 - Bảo mật API: Tùy chỉnh SecurityFilterChain cho REST API và CSRF

## Phần 1 - Phân tích logic

### 1. Sự khác biệt giữa CSRF cho ứng dụng web truyền thống và REST API

| Tiêu chí | Web truyền thống (session-based) | REST API (stateless/token-based) |
|---|---|---|
| Quản lý phiên | Dùng session + cookie (JSESSIONID) | Không dùng session, dùng token (JWT,...) |
| Cơ chế xác thực | Cookie tự động gửi kèm mỗi request | Token gửi thủ công qua header `Authorization` |
| Nguy cơ CSRF | **Cao** — trình duyệt tự động gửi cookie nên attacker có thể lợi dụng | **Thấp** — token không tự động gửi, attacker không thể lợi dụng |
| Cần CSRF protection | **Có** — bắt buộc để chống tấn công giả mạo request | **Không bắt buộc** — token-based đã tự bảo vệ |

**Giải thích:** CSRF khai thác việc trình duyệt **tự động gửi cookie** kèm request. Với REST API stateless, client phải **chủ động đính kèm token** vào header nên attacker không thể giả mạo request từ trang web khác.

### 2. Tại sao không nên vô hiệu hóa CSRF một cách mù quáng

Nếu vô hiệu hóa CSRF cho **ứng dụng web truyền thống** (session-based), attacker có thể:

- Tạo một trang web độc hại chứa form ẩn trỏ đến ứng dụng của nạn nhân.
- Khi người dùng đã đăng nhập truy cập trang độc hại, trình duyệt **tự động gửi cookie session** kèm request.
- Server nhận request hợp lệ (có cookie) và thực thi hành động mà **người dùng không hề hay biết** (chuyển tiền, đổi mật khẩu,...).

**Kết luận:** Chỉ nên vô hiệu hóa CSRF khi hệ thống **không dùng cookie để xác thực** (tức là dùng token-based authentication).

---

## Phần 2 - Thực thi

Cấu hình `SecurityFilterChain` đã được tùy chỉnh trong `SecurityConfig.java`:

```java
http
    .csrf(csrf -> csrf.disable())
    .formLogin(form -> form.disable())
    .authorizeHttpRequests(authorize -> authorize
        .requestMatchers("/api/auth/register", "/api/auth/login").permitAll()
        .requestMatchers("/api/**").authenticated()
        .anyRequest().permitAll()
    )
    .httpBasic(Customizer.withDefaults());
```

- **CSRF disabled:** API stateless dùng token, không dùng cookie session nên an toàn khi tắt CSRF.
- **Form login disabled:** Client di động không dùng trang đăng nhập HTML.
- **Phân quyền:** `/api/auth/*` public, các `/api/**` khác yêu cầu xác thực.
