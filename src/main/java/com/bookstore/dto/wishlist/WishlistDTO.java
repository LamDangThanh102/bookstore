package com.bookstore.dto.wishlist;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WishlistDTO {
    private Long id; // ID của bản ghi wishlist
    private Long productId;
    private String productName;
    private String productSlug;
    private String thumbnail;
    private Long price;
    private String categoryName;
    private BigDecimal averageRating; // Đã đổi từ Double sang BigDecimal
    private LocalDateTime addedAt;
}