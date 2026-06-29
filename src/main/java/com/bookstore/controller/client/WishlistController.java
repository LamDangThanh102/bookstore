package com.bookstore.controller.client;

import com.bookstore.entity.User;
import com.bookstore.service.WishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Controller
@RequestMapping("/wishlist")
@RequiredArgsConstructor
public class WishlistController {

    private final WishlistService wishlistService;

    // Helper lấy User an toàn
    private User getUser(Authentication auth) {
        if (auth != null && auth.isAuthenticated() && !auth.getPrincipal().equals("anonymousUser")) {
            return (User) auth.getPrincipal();
        }
        return null;
    }

    // ==========================================
    // 1. TRANG GIAO DIỆN DANH SÁCH YÊU THÍCH
    // ==========================================
    @GetMapping
    public String viewWishlist(Authentication auth, Model model) {
        User user = getUser(auth);
        
        // Yêu cầu đăng nhập nếu chưa có
        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("wishlistItems", wishlistService.getUserWishlist(user));
        model.addAttribute("title", "Sản phẩm yêu thích");
        return "client/wishlist";
    }

    // ==========================================
    // 2. API AJAX: THÊM / BỎ YÊU THÍCH (TOGGLE)
    // ==========================================
    @PostMapping("/add")
    @ResponseBody
    public ResponseEntity<?> toggleWishlist(Authentication auth, @RequestParam Long productId) {
        User user = getUser(auth);
        
        // Trả về HTTP 401 để script JS chuyển hướng sang /login
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "redirect", true));
        }

        try {
            String message = wishlistService.toggleWishlist(user, productId);
            return ResponseEntity.ok(Map.of("success", true, "message", message));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // ==========================================
    // 3. API AJAX: XÓA SẢN PHẨM KHỎI YÊU THÍCH
    // ==========================================
    @PostMapping("/remove-ajax")
    @ResponseBody
    public ResponseEntity<?> removeWishlistAjax(Authentication auth, @RequestParam Long productId) {
        User user = getUser(auth);
        if (user == null) return ResponseEntity.status(401).build();

        try {
            wishlistService.removeProductFromWishlist(user, productId);
            return ResponseEntity.ok(Map.of("success", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}