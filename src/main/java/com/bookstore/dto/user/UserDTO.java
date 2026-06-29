package com.bookstore.dto.user;

import com.bookstore.entity.User;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDTO {

    private Long id;

    @NotBlank(message = "Họ tên không được để trống!")
    @Size(max = 100, message = "Họ tên tối đa 100 ký tự!")
    private String name;

    @NotBlank(message = "Email không được để trống!")
    @Email(message = "Email không hợp lệ!")
    private String email;

    private String password;
    
    private long  orderCount;
    private long  totalSpent;
    private int   reviewCount;

    @Builder.Default
    private User.Role role = User.Role.CUSTOMER;
    
    @Builder.Default
    private Boolean isActive = true;

    private LocalDateTime emailVerifiedAt;
    private LocalDateTime createdAt;
}