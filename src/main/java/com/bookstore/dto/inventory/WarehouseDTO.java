package com.bookstore.dto.inventory;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WarehouseDTO {
    
    private Long id;

    @NotBlank(message = "Mã kho không được để trống")
    private String code;

    @NotBlank(message = "Tên kho không được để trống")
    private String name;

    private String address;
    
    private String phone;

    @Builder.Default
    private Boolean isActive = true;

    // Số lượng mã sản phẩm đang lưu trữ tại kho này (Hiển thị UI)
    private int totalProducts; 
}