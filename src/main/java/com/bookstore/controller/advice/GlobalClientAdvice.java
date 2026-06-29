package com.bookstore.controller.advice;

import com.bookstore.entity.User;
import com.bookstore.service.CartService;
import com.bookstore.service.SettingService;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice(basePackages = "com.bookstore.controller.client")
@RequiredArgsConstructor
public class GlobalClientAdvice {

    private final CartService cartService;
    private final SettingService settingService;

    @ModelAttribute("currentUser")
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated() 
            && !authentication.getPrincipal().equals("anonymousUser")) {
            return (User) authentication.getPrincipal();
        }
        return null;
    }

    @ModelAttribute("cartCount")
    public int getCartCount() {
        User user = getCurrentUser();
        if (user != null) {
            return cartService.getCart(user).getTotalQuantity();
        }
        return 0;
    }

    @ModelAttribute("shopName")
    public String getShopName() {
        return settingService.get("store_name"); 
    }
}