package com.bookstore.controller.client;

import com.bookstore.dto.cart.CartDTO;
import com.bookstore.entity.User;
import com.bookstore.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

@Controller
@RequiredArgsConstructor
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;

    /**
     * HÀM HELPER: Lấy User an toàn
     * Tránh lỗi ClassCastException khi Khách vãng lai (anonymousUser) tương tác
     */
    private User getUser(Authentication auth) {
        if (auth != null && auth.isAuthenticated() && !auth.getPrincipal().equals("anonymousUser")) {
            return (User) auth.getPrincipal();
        }
        return null;
    }

    // ==========================================
    // 1. CÁC HÀM RENDER GIAO DIỆN VÀ FORM SUBMIT
    // ==========================================

    @GetMapping
    public String viewCart(Authentication auth, Model model) {
        // Hỗ trợ cả Khách vãng lai và Thành viên
        User user = getUser(auth);
        CartDTO cart = cartService.getCart(user);
        
        model.addAttribute("cart", cart);
        model.addAttribute("title", "Giỏ hàng của bạn");
        return "client/cart";
    }

    @PostMapping("/remove")
    public String removeItem(Authentication auth, 
                             @RequestParam Long cartItemId, 
                             RedirectAttributes rt) {
        cartService.removeItem(getUser(auth), cartItemId);
        rt.addFlashAttribute("success", "Đã xóa sản phẩm khỏi giỏ hàng.");
        return "redirect:/cart";
    }

    @PostMapping("/clear")
    public String clearCart(Authentication auth, RedirectAttributes rt) {
        cartService.clearCart(getUser(auth));
        rt.addFlashAttribute("success", "Đã dọn dẹp toàn bộ giỏ hàng.");
        return "redirect:/cart";
    }

    // ==========================================
    // 2. CÁC HÀM API (AJAX) - TRẢ VỀ JSON
    // ==========================================

    @PostMapping("/add")
    @ResponseBody
    public ResponseEntity<?> addToCart(Authentication auth,
                                       @RequestBody Map<String, Object> payload) {
        try {
            User user = getUser(auth); // Phân giải user an toàn
            Long productId = Long.valueOf(payload.get("productId").toString());
            Integer quantity = Integer.valueOf(payload.get("quantity").toString());
            
            // Gọi Service: Nếu user = null -> Lưu vào Session, Nếu có User -> Lưu DB
            cartService.addItem(user, productId, quantity);
            
            // Trả về số lượng mới để update Badge trên Header
            int newCartCount = cartService.getCart(user).getTotalQuantity();
            return ResponseEntity.ok(Map.of("success", true, "cartCount", newCartCount));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/update")
    @ResponseBody
    public ResponseEntity<?> updateCart(Authentication auth,
                                        @RequestParam Long cartItemId,
                                        @RequestParam Integer quantity) {
        try {
            cartService.updateItemQty(getUser(auth), cartItemId, quantity);
            return ResponseEntity.ok(Map.of("success", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    /**
     * Endpoint mới giúp xóa 1 item bằng AJAX,
     * trả về JSON thay vì redirect để giao diện không bị giật lag
     */
    @PostMapping("/remove-ajax")
    @ResponseBody
    public ResponseEntity<?> removeCartItemAjax(Authentication auth, 
                                                @RequestParam Long cartItemId) {
        try {
            cartService.removeItem(getUser(auth), cartItemId);
            return ResponseEntity.ok(Map.of("success", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}