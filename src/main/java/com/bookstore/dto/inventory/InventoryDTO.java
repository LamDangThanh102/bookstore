package com.bookstore.dto.inventory;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryDTO {
    private Long id;

    // Thông tin Kho
    private Long warehouseId;
    private String warehouseName;

    // Thông tin Sản phẩm gốc
    private Long productId;
    private String productName;
    private String productThumbnail;
    private String productSku;

    // Thông tin Biến thể (Nếu có)
    private Long variantId;
    private String variantName;
    private String variantSku;

    // Số liệu tồn kho
    private Integer quantityAvailable; // Số lượng có thể bán
    private Integer quantityReserved;  // Số lượng đang chờ giao (Khách đã đặt)
    private Integer reorderPoint;      // Điểm cảnh báo sắp hết hàng
}