package com.example.demo.controller;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class ThemeController {

    // API 1: Thay đổi giao diện (Light / Dark)
    @PostMapping("/change-theme")
    public String changeTheme(@RequestParam("theme") String theme,
                              HttpServletResponse response) {

        // Tạo cookie lưu theme
        Cookie cookie = new Cookie("theme", theme);

        // Thời gian sống: 30 ngày
        cookie.setMaxAge(30 * 24 * 60 * 60);

        // Chống XSS (không cho JS truy cập)
        cookie.setHttpOnly(true);

        // Chỉ gửi qua HTTPS (nếu deploy production)
        cookie.setSecure(true);

        // Path áp dụng toàn website
        cookie.setPath("/");

        // Thêm cookie vào response
        response.addCookie(cookie);

        return "redirect:/";
    }

    // API 2: Trang chủ đọc cấu hình theme
    @GetMapping("/")
    public String home(
            @CookieValue(value = "theme", defaultValue = "light") String theme,
            Model model) {

        // Đưa theme vào view
        model.addAttribute("theme", theme);

        return "home-page";
    }
}