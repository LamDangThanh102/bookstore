package com.bookstore.dto.cart;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartItemDTO {
    private Long id; // ID của bản ghi CartItem trong DB
    private Long productId;
    private String productName;
    private String productSlug;
    private String thumbnail;
    
    private Long variantId;
    private String variantName;
    
    private Long price;
    private Integer quantity;
    private Long subtotal;
}