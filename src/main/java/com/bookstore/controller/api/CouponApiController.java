package com.bookstore.controller.api;

import com.bookstore.entity.Coupon;
import com.bookstore.repository.CouponRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/coupons")
@RequiredArgsConstructor
public class CouponApiController {

    private final CouponRepository couponRepository;

    @PostMapping("/check")
    public ResponseEntity<?> checkCoupon(@RequestParam String code, @RequestParam Long orderValue) {
        Optional<Coupon> couponOpt = couponRepository.findByCode(code.toUpperCase());
        
        if (couponOpt.isEmpty()) {
            return ResponseEntity.ok(Map.of("success", false, "message", "Mã giảm giá không tồn tại!"));
        }
        
        Coupon coupon = couponOpt.get();
        LocalDateTime now = LocalDateTime.now();
        
        // Đã sửa lại thành getStartDate() và getEndDate()
        if (coupon.getStartDate() != null && now.isBefore(coupon.getStartDate())) {
            return ResponseEntity.ok(Map.of("success", false, "message", "Mã giảm giá chưa đến thời gian sử dụng!"));
        }
        if (coupon.getEndDate() != null && now.isAfter(coupon.getEndDate())) {
            return ResponseEntity.ok(Map.of("success", false, "message", "Mã giảm giá đã hết hạn!"));
        }
        
        // Kiểm tra điều kiện đơn hàng tối thiểu
        if (orderValue < coupon.getMinOrderAmount()) {
            return ResponseEntity.ok(Map.of("success", false, "message", "Đơn hàng chưa đạt giá trị tối thiểu " + String.format("%,d", coupon.getMinOrderAmount()) + "đ!"));
        }

        // Tính toán số tiền được giảm
        long discountAmount = 0;
        if ("FIXED".equals(coupon.getDiscountType().name())) {
            // Do discountValue của bạn là BigDecimal, ta cần chuyển sang long
            discountAmount = coupon.getDiscountValue().longValue();
        } else if ("PERCENT".equals(coupon.getDiscountType().name())) {
            discountAmount = (long) (orderValue * (coupon.getDiscountValue().doubleValue() / 100.0));
            // Cập nhật kiểm tra giới hạn giảm giá tối đa (nếu có)
            if (coupon.getMaxDiscountAmount() != null && discountAmount > coupon.getMaxDiscountAmount()) {
                discountAmount = coupon.getMaxDiscountAmount();
            }
        }

        return ResponseEntity.ok(Map.of(
                "success", true, 
                "discountAmount", discountAmount
        ));
    }
}