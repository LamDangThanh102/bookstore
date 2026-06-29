package com.bookstore.controller.admin;

import com.bookstore.entity.User;
import com.bookstore.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/profile")
public class ProfileController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Hiển thị trang hồ sơ cá nhân
    @GetMapping
    public String profile(Model model) {
        return "admin/profile";
    }

    @PostMapping("/update-info")
    public String updateInfo(@AuthenticationPrincipal User currentUser, 
                             @RequestParam String name, 
                             RedirectAttributes rt) {
        try {
            User user = userRepository.findById(currentUser.getId()).orElseThrow();
            user.setName(name);
            userRepository.save(user);
            currentUser.setName(name); 
            rt.addFlashAttribute("success", "Cập nhật thông tin thành công! Tên mới sẽ hiển thị ở lần đăng nhập tiếp theo.");
        } catch (Exception e) {
            rt.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/profile";
    }

    @PostMapping("/change-password")
    public String changePassword(@AuthenticationPrincipal User currentUser,
                                 @RequestParam String currentPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 RedirectAttributes rt) {
        try {
            User user = userRepository.findById(currentUser.getId()).orElseThrow();

            if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
                throw new RuntimeException("Mật khẩu hiện tại không chính xác!");
            }

            if (!newPassword.equals(confirmPassword)) {
                throw new RuntimeException("Mật khẩu xác nhận không khớp!");
            }

            user.setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(user);
            rt.addFlashAttribute("success", "Đổi mật khẩu thành công!");
        } catch (Exception e) {
            rt.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/profile";
    }
}