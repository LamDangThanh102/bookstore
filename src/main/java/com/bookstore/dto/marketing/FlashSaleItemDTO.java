package com.bookstore.dto.marketing;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FlashSaleItemDTO {
    private Long id;
    private Long productId;
    
    // Các trường hiển thị UI
    private String productName;
    private String productThumbnail;
    private Long originalPrice; 
    
    private Long salePrice;
    private Integer discountPercent;
    private Integer quantityLimit; // Giới hạn bán trong giờ Flash Sale
    private Integer quantitySold;  // Số lượng đã bán được
}