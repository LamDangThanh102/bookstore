package com.bookstore.controller.advice;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.bookstore.service.SettingService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@ControllerAdvice
@RequiredArgsConstructor
public class GlobalControllerAdvice {
//
//    private final CartService cartService;
//
//    @ModelAttribute("cartQuantity")
//    public int getCartQuantity(Authentication auth) {
//        if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
//            return cartService.getCartCount(auth.getName());
//        }
//        return 0;
//    }
	
	private final SettingService settingService;
	
	@ModelAttribute("requestUri")
    public String currentUri(HttpServletRequest request) {
        return request.getRequestURI();
    }
	
	@ModelAttribute
    public void addGlobal(Model model){
        model.addAttribute("shopName",settingService.get("store_name"));

    }
}