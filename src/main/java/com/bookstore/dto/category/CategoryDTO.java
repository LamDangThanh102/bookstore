package com.bookstore.dto.category;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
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
public class CategoryDTO {

    private Long id;

    @NotBlank(message = "Tên danh mục không được để trống!")
    @Size(max = 100, message = "Tên danh mục tối đa 100 ký tự!")
    private String name;

    @NotBlank(message = "Slug không được để trống!")
    @Size(max = 150, message = "Slug tối đa 150 ký tự!")
    private String slug;

    private String image;
    private String icon;

    @Builder.Default
    private Integer displayOrder = 0;

    @Builder.Default
    private Boolean isActive = true;

    private Long parentId;
    private String parentName;
    private String description;

    @Builder.Default
    private List<CategoryDTO> children = new java.util.ArrayList<>();
}