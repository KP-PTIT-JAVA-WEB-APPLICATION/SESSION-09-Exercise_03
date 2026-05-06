# Ghi nhớ “Chế độ Ban đêm” (Dark Mode)

## Phần 1 – Phân tích & Thiết kế giải pháp

### 1. Nên dùng Cookie hay Session?

**Chọn: Cookie**

#### Vì sao dùng Cookie?

* Yêu cầu: lưu tối thiểu **30 ngày**
* Cookie:

  * Lưu trực tiếp trên **trình duyệt client**
  * Có thể set thời gian sống (`maxAge`)
  * Tồn tại kể cả khi **tắt trình duyệt / tắt máy**

---

#### Vì sao KHÔNG dùng Session?

* Session lưu ở server
* Sẽ bị xóa khi:

  * User tắt trình duyệt (thường vậy)
  * Session timeout

Không đáp ứng yêu cầu “hôm sau mở lại vẫn Dark Mode”

---

### 2. Rủi ro bảo mật (XSS)

Hacker có thể inject:

```html
<script>
  console.log(document.cookie);
</script>
```

Nếu cookie không bảo vệ:

* Có thể bị **đọc**
* Có thể bị **sửa**

---

### Cách chống XSS

#### Bật flag `HttpOnly`

```text
HttpOnly = true
```

Ngăn JavaScript truy cập:

```js
document.cookie // không đọc được cookie này
```

---

#### (Khuyến nghị thêm)

* `Secure = true` → chỉ gửi qua HTTPS
* `SameSite = Strict/Lax` → chống CSRF

---

### Kết luận thiết kế

| Thành phần     | Giải pháp         |
| -------------- | ----------------- |
| Lưu trữ        | Cookie            |
| Thời gian sống | 30 ngày           |
| Chống XSS      | HttpOnly          |
| Tăng bảo mật   | Secure + SameSite |

---

## Phần 2 – Triển khai

---

### API 1: Thay đổi giao diện

```java
@PostMapping("/change-theme")
public String changeTheme(@RequestParam("theme") String theme,
                          HttpServletResponse response) {

    // Tạo cookie
    Cookie cookie = new Cookie("theme", theme);

    // Set thời gian sống: 30 ngày (30 * 24 * 60 * 60)
    cookie.setMaxAge(30 * 24 * 60 * 60);

    // Chống XSS
    cookie.setHttpOnly(true);

    // (Khuyến nghị) chỉ gửi qua HTTPS
    cookie.setSecure(true);

    // Thêm vào response
    response.addCookie(cookie);

    return "redirect:/";
}
```

---

### API 2: Trang chủ đọc cấu hình

```java
@GetMapping("/")
public String home(
        @CookieValue(value = "theme", defaultValue = "light") String theme,
        Model model) {

    // Đưa vào view
    model.addAttribute("theme", theme);

    return "home-page";
}
```

---

## Giải thích nhanh

* `@CookieValue` → tự đọc cookie từ request
* `defaultValue = "light"` → nếu chưa có cookie → dùng mặc định
* `HttpOnly` → JS không đọc được → chống XSS

---

## Tổng kết

* Cookie phù hợp cho dữ liệu cần lưu lâu ở client
* Session không phù hợp cho yêu cầu dài hạn
* Luôn bật `HttpOnly` để tránh bị đánh cắp qua JavaScript

---

## Một câu chốt

> Dữ liệu lưu ở client thì phải nghĩ đến bảo mật ngay từ đầu

---
