package com.bookstore.dto.product;

import com.bookstore.entity.Product;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductDTO {

    private Long id;

    @NotBlank(message = "Tên sản phẩm không được để trống")
    private String name;

    @NotBlank(message = "Đường dẫn (Slug) không được để trống")
    private String slug;

    @NotNull(message = "Vui lòng chọn danh mục")
    private Long categoryId;
    private String categoryName; // Để hiển thị

    private Long brandId; // Nhà xuất bản / Thương hiệu
    private String brandName;

    private String description;

    @NotNull(message = "Vui lòng nhập giá bán")
    private Long price;
    private Long originalPrice;

    private String thumbnail;

    // --- Thông tin chi tiết Sách ---
    private String isbn;
    private String publisher;
    private String coverType;
    private String dimensions;
    private Integer pageCount;
    private Integer weightGram;
    private String translator;
    private String language;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate publishedAt;

    private Boolean isFeatured;
    private Product.Status status;
    private Product.ProductType productType;

    @Builder.Default
    private List<Long> authorIds = new ArrayList<>();
    
    @Builder.Default
    private List<String> authorNames = new ArrayList<>();

    @Builder.Default
    private List<ProductVariantDTO> variants = new ArrayList<>();

    @Builder.Default
    private List<String> extraImages = new ArrayList<>();

    private Integer stockQuantity;
    private Integer soldCount; 
    private Double averageRating;
    private Integer reviewCount; 

    public int getDiscountPercent() {
        if (originalPrice == null || price == null || originalPrice <= price) {
            return 0;
        }
        return (int) Math.round((originalPrice - price) * 100.0 / originalPrice);
    }
}