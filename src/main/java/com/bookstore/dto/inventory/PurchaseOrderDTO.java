package com.bookstore.dto.inventory;

import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PurchaseOrderDTO {
    private Long id;
    
    private Long supplierId;
    private String supplierName;
    
    private Long warehouseId;
    private String warehouseName;
    
    private Long totalAmount;
    private String note;
    private String status;
    private LocalDateTime createdAt;
    
    @Builder.Default
    private List<PurchaseOrderItemDTO> items = new ArrayList<>();

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class PurchaseOrderItemDTO {
        private Long id;
        private Long productId;
        private String productName;
        private String productThumbnail;
        private Integer quantity;
        private Long unitPrice;
        private Long subtotal;
    }
}