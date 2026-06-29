package com.bookstore.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.bookstore.dto.RegisterDTO;
import com.bookstore.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class AuthController {
	private final UserService userService;

	@GetMapping("/login")
	public String loginPage(@RequestParam(required = false) String error, @RequestParam(required = false) String logout,
			Model model) {
		if (error != null) {
			model.addAttribute("error", "Email hoặc mật khẩu không đúng!");
		}

		if (logout != null) {
			model.addAttribute("success", "Đăng xuất thành công!");
		}
		return "auth/login";
	}

	@GetMapping("/register")
	public String registerPage(Model model) {
		model.addAttribute("registerDTO", new RegisterDTO());
		return "auth/register";
	}

	@PostMapping("/register")
	public String register(@Valid @ModelAttribute("registerDTO") RegisterDTO dto, BindingResult result,
			RedirectAttributes redirectAttributes) {
		if (result.hasErrors()) {
			return "auth/register";
		}

		if (userService.existsByEmail(dto.getEmail())) {
			result.rejectValue("email", "error.email", "Email đã được sử dụng!");
			return "auth/register";
		}

		if (!dto.getPassword().equals(dto.getConfirmPassword())) {
			result.rejectValue("confirmPassword", "error.confirmPassword", "Mật khẩu xác nhận không khớp!");
			return "auth/register";
		}

		userService.register(dto);

		redirectAttributes.addFlashAttribute("success", "Đăng ký thành công! Vui lòng đăng nhập.");
		return "redirect:/login";
	}

    // ==========================================
    // QUÊN MẬT KHẨU
    // ==========================================
    @GetMapping("/forgot-password")
    public String forgotPasswordPage(Model model) {
        return "auth/forgot-password";
    }

    @PostMapping("/forgot-password")
    public String processForgotPassword(@RequestParam("email") String email, RedirectAttributes redirectAttributes) {
        // TODO: Tại đây bạn có thể gọi Service để tạo Token ngẫu nhiên và gửi Email cho khách.
        // Để bảo mật, hệ thống không nên thông báo lỗi "Email không tồn tại" để tránh kẻ gian quét dò email khách hàng.
        // Luôn trả về thông báo thành công chung chung.
        
        redirectAttributes.addFlashAttribute("success", "Nếu email " + email + " có tồn tại trong hệ thống, chúng tôi đã gửi hướng dẫn khôi phục mật khẩu. Vui lòng kiểm tra hộp thư của bạn.");
        return "redirect:/forgot-password";
    }
}