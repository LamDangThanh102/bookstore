package com.bookstore.controller.client;

import com.bookstore.dto.order.OrderDTO;
import com.bookstore.dto.user.AddressDTO;
import com.bookstore.entity.Address;
import com.bookstore.entity.Order;
import com.bookstore.entity.User;
import com.bookstore.repository.AddressRepository;
import com.bookstore.repository.OrderRepository;
import com.bookstore.repository.UserRepository;
import com.bookstore.service.AddressService;
import com.bookstore.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/profile")
@RequiredArgsConstructor
public class UserProfileController {

    private final UserRepository userRepository;
    private final AddressRepository addressRepository;
    private final OrderRepository orderRepository;
    private final OrderService orderService;
    private final AddressService addressService;
    private final PasswordEncoder passwordEncoder; // Thêm công cụ mã hóa mật khẩu

    private User getUser(Authentication auth) {
        if (auth != null && auth.isAuthenticated() && !auth.getPrincipal().equals("anonymousUser")) {
            return (User) auth.getPrincipal();
        }
        return null;
    }

    @GetMapping
    public String showProfile(Authentication auth, Model model) {
        User user = getUser(auth);
        if (user == null) return "redirect:/login";

        User currentUserInfo = userRepository.findById(user.getId()).orElseThrow();
        List<Address> addresses = addressRepository.findByUser(user);
        
        List<Order> orders = orderRepository.findByUserOrderByCreatedAtDesc(user);
        List<OrderDTO> orderDTOs = orders.stream().map(orderService::toDTO).collect(Collectors.toList());

        model.addAttribute("userInfo", currentUserInfo);
        model.addAttribute("addresses", addresses);
        model.addAttribute("orders", orderDTOs);
        model.addAttribute("title", "Tài khoản của tôi");

        return "client/profile";
    }

    // ===============================================
    // CÁC API AJAX CHO TAB PROFILE
    // ===============================================

    // 1. Cập nhật tên người dùng
    @PostMapping("/update-info")
    @ResponseBody
    public ResponseEntity<?> updateInfo(Authentication auth, @RequestParam String name) {
        try {
            if (name == null || name.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Tên không được để trống!"));
            }
            User user = userRepository.findById(getUser(auth).getId()).orElseThrow();
            user.setName(name.trim());
            userRepository.save(user);
            return ResponseEntity.ok(Map.of("success", true, "message", "Cập nhật thông tin thành công!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // 2. Đổi mật khẩu bảo mật
    @PostMapping("/change-password")
    @ResponseBody
    public ResponseEntity<?> changePassword(Authentication auth, 
                                            @RequestParam String oldPassword, 
                                            @RequestParam String newPassword, 
                                            @RequestParam String confirmPassword) {
        try {
            User user = userRepository.findById(getUser(auth).getId()).orElseThrow();
            
            // Kiểm tra mật khẩu cũ có khớp với Hash trong DB không
            if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Mật khẩu hiện tại không chính xác!"));
            }
            
            // Kiểm tra mật khẩu xác nhận
            if (!newPassword.equals(confirmPassword)) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Mật khẩu mới và xác nhận không khớp!"));
            }
            
            // Kiểm tra độ dài an toàn
            if (newPassword.length() < 6) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Mật khẩu mới phải dài ít nhất 6 ký tự!"));
            }

            // Mã hóa mật khẩu mới và lưu
            user.setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(user);
            
            return ResponseEntity.ok(Map.of("success", true, "message", "Đổi mật khẩu thành công!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // 3. Thêm hoặc Sửa địa chỉ
    @PostMapping("/address/save")
    @ResponseBody
    public ResponseEntity<?> saveAddress(Authentication auth, @ModelAttribute AddressDTO dto) {
        try {
            addressService.saveAddress(getUser(auth), dto);
            return ResponseEntity.ok(Map.of("success", true, "message", "Lưu địa chỉ thành công!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // 4. Xóa địa chỉ
    @PostMapping("/address/delete")
    @ResponseBody
    public ResponseEntity<?> deleteAddress(Authentication auth, @RequestParam Long id) {
        try {
            addressService.deleteAddress(getUser(auth), id);
            return ResponseEntity.ok(Map.of("success", true, "message", "Đã xóa địa chỉ!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // 5. Đặt làm mặc định
    @PostMapping("/address/set-default")
    @ResponseBody
    public ResponseEntity<?> setDefaultAddress(Authentication auth, @RequestParam Long id) {
        try {
            addressService.setDefaultAddress(getUser(auth), id);
            return ResponseEntity.ok(Map.of("success", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}