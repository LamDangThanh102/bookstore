package com.bookstore.dto.product;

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
public class ProductVariantDTO {

    private Long id;

    @NotBlank(message = "Tên variant không được để trống!")
    private String name;

    private String sku;

    @NotNull(message = "Giá không được để trống!")
    @Min(value = 0, message = "Giá không được âm!")
    private Long price;

    private Long originalPrice;

    @Builder.Default
    private Integer stock = 0;

    private String attributes;

    @Builder.Default
    private Boolean isDefault = false;

    @Builder.Default
    private Integer displayOrder = 0;
}