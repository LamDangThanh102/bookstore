package com.bookstore.controller.api;

import com.bookstore.dto.review.ReviewDTO;
import com.bookstore.entity.User;
import com.bookstore.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewApiController {

    private final ReviewService reviewService;

    @PostMapping("/add")
    public ResponseEntity<?> addReview(Authentication auth, 
                                       @RequestParam Long productId, 
                                       @RequestParam Integer rating, 
                                       @RequestParam String comment) {
        
        // 1. Kiểm tra đăng nhập
        if (auth == null || !auth.isAuthenticated() || auth.getPrincipal().equals("anonymousUser")) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "Vui lòng đăng nhập để đánh giá!"));
        }

        try {
            User user = (User) auth.getPrincipal();
            
            // 2. Tạo DTO để truyền xuống Service
            ReviewDTO dto = new ReviewDTO();
            dto.setRating(rating);
            dto.setComment(comment);
            
            // 3. Gọi Service lưu DB (Lưu ý: ReviewService của bạn yêu cầu truyền userEmail)
            reviewService.addReview(productId, user.getEmail(), dto);
            
            return ResponseEntity.ok(Map.of("success", true, "message", "Đánh giá của bạn đã được gửi thành công!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}