package com.bookstore.dto.coupon;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.format.annotation.DateTimeFormat;

import com.bookstore.entity.Coupon;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CouponDTO {

    private Long id;

    @NotBlank(message = "Mã coupon không được để trống!")
    @Size(max = 50, message = "Mã coupon tối đa 50 ký tự!")
    private String code;

    @NotBlank(message = "Tên coupon không được để trống!")
    private String name;

    @NotNull(message = "Vui lòng chọn loại giảm giá!")
    private Coupon.DiscountType discountType;

    @NotNull(message = "Giá trị giảm không được để trống!")
    @DecimalMin(value = "0", message = "Giá trị giảm không được âm!")
    private BigDecimal discountValue;

    private Long maxDiscountAmount;

    @Builder.Default
    @NotNull(message = "Giá trị đơn hàng tối thiểu không được để trống")
    @Min(value = 0, message = "Đơn tối thiểu không hợp lệ")
    private Long minOrderAmount = 0L;

    private Integer usageLimit;

    @Builder.Default
    private Integer usageCount = 0;

    @NotNull(message = "Vui lòng chọn ngày bắt đầu")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime startDate;

    @NotNull(message = "Vui lòng chọn ngày kết thúc")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime endDate;

    @Builder.Default
    private Boolean isActive = true;
    
    public boolean isValid() {
        LocalDateTime now = LocalDateTime.now();
        return Boolean.TRUE.equals(isActive)
                && now.isAfter(startDate)
                && now.isBefore(endDate)
                && (usageLimit == null || usageCount < usageLimit);
    }
}