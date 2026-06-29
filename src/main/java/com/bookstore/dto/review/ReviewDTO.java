package com.bookstore.dto.review;

import java.time.LocalDateTime;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class ReviewDTO {

private Long id;
    
    private Long productId;
    private String productName;
    private String productImage;
    
    private Long userId;
    private String userName;
    private Long orderId;

    @NotNull(message = "Vui lòng chọn số sao đánh giá")
    @Min(1)
    @Max(5)
    private Integer rating;

    @NotBlank(message = "Nội dung đánh giá không được để trống")
    private String comment;

    private Boolean isApproved;
    private LocalDateTime createdAt;
}