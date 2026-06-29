package com.bookstore.dto.product;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
 
import java.time.LocalDate;
 
@Data
public class AuthorDTO {
    private Long id;
 
    @NotBlank(message = "Tên tác giả không được để trống")
    private String name;
 
    private String penName;
    private String slug;
    private String biography;
    private String avatarUrl;
    private LocalDate birthDate;
    private LocalDate deathDate;
    private String nationality;
    private String websiteUrl;
    private Boolean isActive = true;
    private int productCount;
}
