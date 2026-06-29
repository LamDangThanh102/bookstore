package com.bookstore.dto.marketing;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FlashSaleDTO {
    private Long id;

    @NotBlank(message = "Tên chương trình không được để trống")
    private String name;

    private String banner;

    @NotNull(message = "Ngày bắt đầu không được để trống")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime startsAt;

    @NotNull(message = "Ngày kết thúc không được để trống")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime endsAt;

    private String status; // DRAFT, ACTIVE, ENDED

    @Builder.Default
    private Boolean isActive = true;

    // Chứa danh sách các sản phẩm tham gia sale
    @Builder.Default
    private List<FlashSaleItemDTO> items = new ArrayList<>();
}